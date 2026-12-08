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
import fr.quatrevieux.araknemu.game.listener.party.SendFollowChanged;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyJoined;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyLeaderChanged;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyLeft;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyMemberJoined;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyMemberLeft;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyMemberUpdated;
import fr.quatrevieux.araknemu.game.listener.party.SendPositionToFollowers;
import fr.quatrevieux.araknemu.game.party.event.PartyFollowChanged;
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
    private final PartyMemberLocator locator;
    private final Map<Integer, Party> partiesByPlayer = new ConcurrentHashMap<>();

    public PartyService(GameConfiguration.PartyConfiguration configuration, PartyMemberLocator locator) {
        this.configuration = configuration;
        this.locator = locator;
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
        final Party party = leaderPartyOf(leader);

        if (leader.id() == memberId) {
            throw new PartyException(PartyException.Reason.SAME_PLAYER);
        }

        remove(party, memberOf(party, memberId), leader);
    }

    /**
     * Follow a member of the party : the follower will receive the position of the followed member on each map change
     * If the player was already following another member, the previous one is replaced
     *
     * @param follower The player who wants to follow
     * @param followedId The player id of the member to follow
     *
     * @throws PartyException When the players are not in the same party, or if the player tries to follow itself
     */
    public synchronized void follow(GamePlayer follower, int followedId) {
        final Party party = partyOf(follower);
        final GamePlayer followed = memberOf(party, followedId);

        if (followed.id() == follower.id()) {
            throw new PartyException(PartyException.Reason.SAME_PLAYER);
        }

        party.follow(follower, followed);
        follower.dispatch(new PartyFollowChanged(party, followed));
    }

    /**
     * Stop following a member
     * Does nothing if the player does not follow anyone
     *
     * @param follower The follower
     *
     * @throws PartyException When the player is not in a party
     */
    public synchronized void unfollow(GamePlayer follower) {
        final Party party = partyOf(follower);

        if (party.unfollow(follower)) {
            follower.dispatch(new PartyFollowChanged(party, null));
        }
    }

    /**
     * All other members of the party will follow the given member
     *
     * @param leader The party leader who performs the action
     * @param followedId The player id of the member to follow
     *
     * @throws PartyException When the player is not the party leader, or if the followed member is not in the party
     */
    public synchronized void followAll(GamePlayer leader, int followedId) {
        final Party party = leaderPartyOf(leader);
        final GamePlayer followed = memberOf(party, followedId);

        for (GamePlayer member : party.members()) {
            if (member.id() != followed.id()) {
                party.follow(member, followed);
                member.dispatch(new PartyFollowChanged(party, followed));
            }
        }
    }

    /**
     * All members of the party which follow the given member will stop following
     *
     * @param leader The party leader who performs the action
     * @param followedId The player id of the followed member
     *
     * @throws PartyException When the player is not the party leader, or if the followed member is not in the party
     */
    public synchronized void unfollowAll(GamePlayer leader, int followedId) {
        final Party party = leaderPartyOf(leader);

        stopFollowing(party, memberOf(party, followedId));
    }

    /**
     * Remove the member from the party
     * The party is dissolved if only one member remains, and a new leader is designated if the leader leaves
     */
    private void remove(Party party, GamePlayer member, @Nullable GamePlayer kickedBy) {
        final boolean wasLeader = party.isLeader(member);

        party.unfollow(member);
        party.remove(member);
        partiesByPlayer.remove(member.id());
        member.dispatch(new PartyLeft(party, kickedBy));

        if (party.size() < 2) {
            dissolve(party);
            return;
        }

        stopFollowing(party, member);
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
            party.unfollow(remaining);
            party.remove(remaining);
            partiesByPlayer.remove(remaining.id());
            remaining.dispatch(new PartyLeft(party, null));
        }
    }

    /**
     * All followers of the given member stop following it
     */
    private void stopFollowing(Party party, GamePlayer followed) {
        for (GamePlayer follower : party.followers(followed)) {
            party.unfollow(follower);
            follower.dispatch(new PartyFollowChanged(party, null));
        }
    }

    private Party partyOf(GamePlayer player) {
        final Party party = get(player);

        if (party == null) {
            throw new PartyException(PartyException.Reason.NOT_IN_PARTY);
        }

        return party;
    }

    private Party leaderPartyOf(GamePlayer player) {
        final Party party = partyOf(player);

        if (!party.isLeader(player)) {
            throw new PartyException(PartyException.Reason.NOT_LEADER);
        }

        return party;
    }

    private GamePlayer memberOf(Party party, int playerId) {
        final GamePlayer member = party.member(playerId);

        if (member == null) {
            throw new PartyException(PartyException.Reason.NOT_IN_PARTY);
        }

        return member;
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
            player.dispatcher().add(new SendFollowChanged(player, locator));
            player.dispatcher().add(new SendPositionToFollowers(player, PartyService.this));
            player.dispatcher().register(new SendPartyMemberUpdated(player, PartyService.this));
        }

        @Override
        public Class<PlayerLoaded> event() {
            return PlayerLoaded.class;
        }
    }
}
