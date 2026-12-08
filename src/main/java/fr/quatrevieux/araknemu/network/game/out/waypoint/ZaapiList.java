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

package fr.quatrevieux.araknemu.network.game.out.waypoint;

import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Open the zaapi dialog with the list of the zaapis of the city
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Subway.as
 */
public final class ZaapiList {
    private final int currentMapId;
    private final Map<Integer, Long> destinations;

    /**
     * @param currentMapId The current map
     * @param destinations The cost in kamas of each destination, indexed by the destination map id
     */
    public ZaapiList(int currentMapId, Map<Integer, Long> destinations) {
        this.currentMapId = currentMapId;
        this.destinations = destinations;
    }

    @Override
    public String toString() {
        final String list = destinations.entrySet().stream()
            .map(entry -> entry.getKey() + ";" + entry.getValue())
            .collect(Collectors.joining("|"))
        ;

        return "Wc" + currentMapId + (StringUtils.isEmpty(list) ? "" : "|" + list);
    }
}
