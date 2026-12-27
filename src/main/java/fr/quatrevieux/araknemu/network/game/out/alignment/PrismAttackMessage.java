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

import fr.quatrevieux.araknemu.data.value.Geolocation;

/**
 * Alert about the attack of a prism, sent to the players of its alignment
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Conquest.as#L179
 */
public final class PrismAttackMessage {
    private final char type;
    private final int mapId;
    private final Geolocation geolocation;

    private PrismAttackMessage(char type, int mapId, Geolocation geolocation) {
        this.type = type;
        this.mapId = mapId;
        this.geolocation = geolocation;
    }

    @Override
    public String toString() {
        return "C" + type + mapId + "|" + geolocation.x() + "|" + geolocation.y();
    }

    /**
     * The prism is attacked
     *
     * @param mapId The map of the prism
     * @param geolocation The coordinates of the map
     */
    public static PrismAttackMessage attacked(int mapId, Geolocation geolocation) {
        return new PrismAttackMessage('A', mapId, geolocation);
    }

    /**
     * The prism has survived the attack
     *
     * @param mapId The map of the prism
     * @param geolocation The coordinates of the map
     */
    public static PrismAttackMessage survived(int mapId, Geolocation geolocation) {
        return new PrismAttackMessage('S', mapId, geolocation);
    }

    /**
     * The prism is destroyed
     *
     * @param mapId The map of the prism
     * @param geolocation The coordinates of the map
     */
    public static PrismAttackMessage died(int mapId, Geolocation geolocation) {
        return new PrismAttackMessage('D', mapId, geolocation);
    }
}
