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

package fr.quatrevieux.araknemu.network.game.out.party;

import fr.quatrevieux.araknemu.game.party.PartyMemberLocator;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.data.value.Geolocation;

import java.util.Collection;
import java.util.StringJoiner;

/**
 * Highlight the position of the party members on the world map
 *
 * Format: IH[x];[y];[map id];2;[player id];[player name]|...
 * The type 2 is the party highlight type
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Infos.as#L46
 */
public final class PartyMembersLocation {
    public static final int HIGHLIGHT_TYPE = 2;

    private final Collection<GamePlayer> members;
    private final PartyMemberLocator locator;

    public PartyMembersLocation(Collection<GamePlayer> members, PartyMemberLocator locator) {
        this.members = members;
        this.locator = locator;
    }

    @Override
    public String toString() {
        final StringJoiner joiner = new StringJoiner("|", "IH", "");

        for (GamePlayer member : members) {
            final Geolocation geolocation = locator.geolocation(member);

            joiner.add(
                geolocation.x() + ";"
                + geolocation.y() + ";"
                + member.position().map() + ";"
                + HIGHLIGHT_TYPE + ";"
                + member.id() + ";"
                + member.name()
            );
        }

        return joiner.toString();
    }
}
