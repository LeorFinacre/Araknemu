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

import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;

/**
 * Resolve the geolocation of party members, even if they are not exploring (e.g. during a fight)
 */
public final class PartyMemberLocator {
    private final ExplorationMapService mapService;

    public PartyMemberLocator(ExplorationMapService mapService) {
        this.mapService = mapService;
    }

    /**
     * Get the geolocation of the current map of the member
     */
    public Geolocation geolocation(GamePlayer member) {
        final ExplorationMap map = member.isExploring() ? member.exploration().map() : null;

        if (map != null) {
            return map.geolocation();
        }

        return mapService.load(member.position().map()).geolocation();
    }
}
