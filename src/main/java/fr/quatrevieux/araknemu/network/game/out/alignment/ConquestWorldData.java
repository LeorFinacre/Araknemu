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

package fr.quatrevieux.araknemu.network.game.out.alignment;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.Collection;

/**
 * Conquest state of the world, displayed on the "World" tab of the conquest panel
 *
 * The client calls "areas" the conquerable subareas.
 * The client identifies a conquest village by its area (not the subarea of its prism room) : the name of the area is displayed.
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Conquest.as#L100
 *
 * @param owned Number of subareas owned by the alignment of the player
 * @param possible Maximum number of subareas the alignment of the player can own
 * @param zones All the conquerable subareas. Their count is the total of the capturable subareas.
 * @param ownedVillages Number of conquest villages owned by the alignment of the player
 * @param villages All the conquest villages. Their count is the total of the villages.
 */
public record ConquestWorldData(@NonNegative int owned, @NonNegative int possible, Collection<Zone> zones, @NonNegative int ownedVillages, Collection<Village> villages) {
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("CW");

        sb.append(owned).append('|').append(zones.size()).append('|').append(possible).append('|');

        boolean first = true;

        for (Zone zone : zones) {
            if (!first) {
                sb.append(';');
            }

            first = false;
            zone.append(sb);
        }

        sb.append('|').append(ownedVillages).append('|').append(villages.size()).append('|');

        first = true;

        for (Village village : villages) {
            if (!first) {
                sb.append(';');
            }

            first = false;
            village.append(sb);
        }

        return sb.toString();
    }

    /**
     * A conquerable subarea
     *
     * @param subAreaId The subarea id
     * @param alignment The current alignment of the subarea
     * @param fighting Is the prism of the subarea under attack ?
     * @param prismMap The map of the prism of the subarea, or 0 if there is no prism
     * @param attackable Can the subarea be attacked ?
     */
    public record Zone(int subAreaId, Alignment alignment, boolean fighting, @NonNegative int prismMap, boolean attackable) {
        private void append(StringBuilder sb) {
            sb
                .append(subAreaId).append(',')
                .append(alignment.id()).append(',')
                .append(fighting ? '1' : '0').append(',')
                .append(prismMap).append(',')
                .append(attackable ? '1' : '0')
            ;
        }
    }

    /**
     * A conquest village
     *
     * @param areaId The area of the village, i.e. the area of its prism room (e.g. 14 for the Village des Brigandins)
     * @param alignment The alignment of the owner of the village
     * @param doorOpen Is the gate of the village open ?
     * @param prismRoomOpen Is the prism room of the village open ?
     */
    public record Village(int areaId, Alignment alignment, boolean doorOpen, boolean prismRoomOpen) {
        private void append(StringBuilder sb) {
            sb
                .append(areaId).append(',')
                .append(alignment.id()).append(',')
                .append(doorOpen ? '1' : '0').append(',')
                .append(prismRoomOpen ? '1' : '0')
            ;
        }
    }
}
