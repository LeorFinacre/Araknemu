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

package fr.quatrevieux.araknemu.game.listener.party;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.party.Party;
import fr.quatrevieux.araknemu.game.party.event.PartyJoined;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.out.party.PartyCreated;
import fr.quatrevieux.araknemu.network.game.out.party.PartyLeader;
import fr.quatrevieux.araknemu.network.game.out.party.PartyMembers;

/**
 * Open the party panel with all members when the player joins a party
 */
public final class SendPartyJoined implements Listener<PartyJoined> {
    private final GamePlayer player;

    public SendPartyJoined(GamePlayer player) {
        this.player = player;
    }

    @Override
    public void on(PartyJoined event) {
        final Party party = event.party();

        player.send(new PartyCreated(party.leader().name()));
        player.send(new PartyLeader(party.leader().id()));
        player.send(PartyMembers.add(party.members()));
    }

    @Override
    public Class<PartyJoined> event() {
        return PartyJoined.class;
    }
}
