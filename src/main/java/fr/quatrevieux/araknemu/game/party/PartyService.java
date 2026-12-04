/*
 * This file is part of Araknemu.
 *
 * Araknemu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Araknemu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Araknemu.  If not, see <https://www.gnu.org/licenses/>.
 *
 * Copyright (c) 2017-2026 Leor Finacre
 */

package fr.quatrevieux.araknemu.game.party;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.listener.party.LeavePartyOnDisconnect;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyJoined;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyLeaderChanged;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyLeft;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyMemberJoined;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyMemberLeft;
import fr.quatrevieux.araknemu.game.party.event.PartyJoined;
import fr.quatrevieux.araknemu.game.party.event.PartyLeaderChanged;
import fr.quatrevieux.araknemu.game.party.event.PartyLeft;
import fr.quatrevieux.araknemu.game.party.event.PartyMemberJoined;
import fr.quatrevieux.araknemu.game.party.event.PartyMemberLeft;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for handle parties
 * Parties are only kept in memory, and a player leaves its party on disconnection
 */
public final class PartyService implements EventsSubscriber {
    private final GameConfiguration.PartyConfiguration configuration;
    private final Map<Integer, Party> partiesByPlayer = new ConcurrentHashMap<>();

    public PartyService(GameConfiguration.PartyConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new InitializePartyListeners(),
        };
    }

    /**
     * Get the party of the given player
     *
     * @param player The player
     *
     * @return The party, or null if the player is not in a party
     */
    public @Nullable Party get(GamePlayer player) {
        return partiesByPlayer.get(player.id());
    }

    /**
     * Check if the player is in a party
     */
    public boolean inParty(GamePlayer player) {
        return partiesByPlayer.containsKey(player.id());
    }

    /**
     * Add the invited player into the party of the inviter
     * If the inviter has no party, a new one is created, with the inviter as leader
     *
     * @param inviter The player who sends the invitation
     * @param target The invited player
     *
     * @return The joined party
     *
     * @throws PartyException When the target is already in a party, or if the party is full
     */
    public synchronized Party join(GamePlayer inviter, GamePlayer target) {
        if (inviter.id() == target.id()) {
            throw new PartyException(PartyException.Reason.SAME_PLAYER);
        }

        if (inParty(target)) {
            throw new PartyException(PartyException.Reason.ALREADY_IN_PARTY);
        }

        final Party existingParty = get(inviter);

        if (existingParty == null) {
            final Party party = new Party(inviter, configuration.maxMembers());

            party.add(target);
            partiesByPlayer.put(inviter.id(), party);
            partiesByPlayer.put(target.id(), party);

            inviter.dispatch(new PartyJoined(party));
            target.dispatch(new PartyJoined(party));

            return party;
        }

        if (existingParty.full()) {
            throw new PartyException(PartyException.Reason.FULL);
        }

        existingParty.dispatch(new PartyMemberJoined(existingParty, target));
        existingParty.add(target);
        partiesByPlayer.put(target.id(), existingParty);
        target.dispatch(new PartyJoined(existingParty));

        return existingParty;
    }

    /**
     * The player leaves its party
     * Does nothing if the player is not in a party
     *
     * @param player The player who leaves the party
     */
    public synchronized void leave(GamePlayer player) {
        final Party party = get(player);

        if (party != null) {
            remove(party, player, null);
        }
    }

    /**
     * Kick a member from the party
     *
     * @param leader The party leader who performs the kick
     * @param memberId The player id of the member to kick
     *
     * @throws PartyException When the leader is not the leader of a party, or the member is not in this party
     */
    public synchronized void kick(GamePlayer leader, int memberId) {
        final Party party = get(leader);

        if (party == null) {
            throw new PartyException(PartyException.Reason.NOT_IN_PARTY);
        }

        if (!party.isLeader(leader)) {
            throw new PartyException(PartyException.Reason.NOT_LEADER);
        }

        if (leader.id() == memberId) {
            throw new PartyException(PartyException.Reason.SAME_PLAYER);
        }

        final GamePlayer member = party.member(memberId);

        if (member == null) {
            throw new PartyException(PartyException.Reason.NOT_IN_PARTY);
        }

        remove(party, member, leader);
    }

    /**
     * Remove the member from the party
     * The party is dissolved if only one member remains, and a new leader is designated if the leader leaves
     */
    private void remove(Party party, GamePlayer member, @Nullable GamePlayer kickedBy) {
        final boolean wasLeader = party.isLeader(member);

        party.remove(member);
        partiesByPlayer.remove(member.id());
        member.dispatch(new PartyLeft(party, kickedBy));

        if (party.size() < 2) {
            dissolve(party);
            return;
        }

        party.dispatch(new PartyMemberLeft(party, member));

        if (wasLeader) {
            party.setLeader(party.members().get(0));
            party.dispatch(new PartyLeaderChanged(party));
        }
    }

    /**
     * Remove all remaining members from the party
     */
    private void dissolve(Party party) {
        for (GamePlayer remaining : party.members()) {
            party.remove(remaining);
            partiesByPlayer.remove(remaining.id());
            remaining.dispatch(new PartyLeft(party, null));
        }
    }

    /**
     * Register party listeners on the loaded player
     */
    private final class InitializePartyListeners implements Listener<PlayerLoaded> {
        @Override
        public void on(PlayerLoaded event) {
            final GamePlayer player = event.player();

            player.dispatcher().add(new LeavePartyOnDisconnect(PartyService.this, player));
            player.dispatcher().add(new SendPartyJoined(player));
            player.dispatcher().add(new SendPartyMemberJoined(player));
            player.dispatcher().add(new SendPartyLeft(player));
            player.dispatcher().add(new SendPartyMemberLeft(player));
            player.dispatcher().add(new SendPartyLeaderChanged(player));
        }

        @Override
        public Class<PlayerLoaded> event() {
            return PlayerLoaded.class;
        }
    }
}
