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
import fr.quatrevieux.araknemu.game.mountpark.ParkMountSummary;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * Mount parks owned by the guild, displayed on the "Enclos" tab of the guild panel
 *
 * Format: gIF[max parks]|[map id];[mount capacity];[item capacity];[mounts]|...
 * The mounts are a list of "model id,name,owner name" separated by ","
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L276
 */
public final class GuildMountParks {
    private final int maxParks;
    private final Collection<GameMountPark> parks;
    private final Function<GameMountPark, List<ParkMountSummary>> mounts;

    /**
     * @param maxParks The maximum number of parks of the guild
     * @param parks The parks owned by the guild
     * @param mounts Get the mounts displayed for a park
     */
    public GuildMountParks(int maxParks, Collection<GameMountPark> parks, Function<GameMountPark, List<ParkMountSummary>> mounts) {
        this.maxParks = maxParks;
        this.parks = parks;
        this.mounts = mounts;
    }

    public GuildMountParks(int maxParks, Collection<GameMountPark> parks) {
        this(maxParks, parks, park -> Collections.emptyList());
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

            boolean first = true;

            for (ParkMountSummary mount : mounts.apply(park)) {
                if (!first) {
                    sb.append(',');
                }

                first = false;
                sb.append(mount.modelId()).append(',').append(mount.name()).append(',').append(mount.ownerName());
            }
        }

        return sb.toString();
    }
}
