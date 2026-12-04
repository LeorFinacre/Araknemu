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

package fr.quatrevieux.araknemu.game.exploration.waypoint;

import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.data.world.entity.environment.Waypoint;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * A zaap or a zaapi, with the location of its map
 */
public final class GameWaypoint {
    /**
     * Cost of each map traveled with a zaap
     */
    public static final int ZAAP_COST_PER_MAP = 10;

    private final Waypoint entity;
    private final Geolocation geolocation;
    private final int areaId;

    public GameWaypoint(Waypoint entity, Geolocation geolocation, int areaId) {
        this.entity = entity;
        this.geolocation = geolocation;
        this.areaId = areaId;
    }

    /**
     * The map of the waypoint, used as identifier
     */
    public @NonNegative int mapId() {
        return entity.mapId();
    }

    /**
     * The cell where players arrive when traveling to this waypoint
     */
    public @NonNegative int cell() {
        return entity.cellId();
    }

    public Waypoint.Type type() {
        return entity.type();
    }

    /**
     * The coordinates of the waypoint map
     */
    public Geolocation geolocation() {
        return geolocation;
    }

    /**
     * The area of the waypoint map
     * For a zaapi, this is the city
     */
    public int areaId() {
        return areaId;
    }

    /**
     * Compute the cost in kamas to travel with a zaap from the given location to this waypoint
     * The cost is 10 kamas per map, minus one map. So traveling to the current, or to a neighbor map is free.
     *
     * @param from The location of the start zaap
     */
    public @NonNegative long zaapCostFrom(Geolocation from) {
        final int distance = Math.abs(geolocation.x() - from.x()) + Math.abs(geolocation.y() - from.y());

        return (long) ZAAP_COST_PER_MAP * Math.max(0, distance - 1);
    }
}
