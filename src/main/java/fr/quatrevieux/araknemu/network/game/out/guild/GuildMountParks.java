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

package fr.quatrevieux.araknemu.network.game.out.guild;

import fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark;

import java.util.Collection;

/**
 * Mount parks owned by the guild, displayed on the "Enclos" tab of the guild panel
 *
 * Format: gIF[max parks]|[map id];[mount capacity];[item capacity];[mounts]|...
 * The mounts are a list of "id,name,owner" separated by ",". Mounts are not implemented, so the list is always empty.
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L276
 */
public final class GuildMountParks {
    private final int maxParks;
    private final Collection<GameMountPark> parks;

    public GuildMountParks(int maxParks, Collection<GameMountPark> parks) {
        this.maxParks = maxParks;
        this.parks = parks;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("gIF").append(maxParks);

        for (GameMountPark park : parks) {
            sb.append('|')
                .append(park.mapId()).append(';')
                .append(park.mountCapacity()).append(';')
                .append(park.itemCapacity()).append(';')
            ;
        }

        return sb.toString();
    }
}
