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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.network.game.out.info;

/**
 * Pvp messages
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Infos.as#L96
 */
public final class Pvp extends AbstractInformationMessage {
    public Pvp(Entry... entries) {
        super(Type.PVP, entries);
    }

    public Pvp(int id) {
        this(new Entry(id));
    }

    /**
     * The village of the given area is attacked : sent to its owner
     * Message "PVP_86" of the client
     *
     * @param areaId The area of the village
     */
    public static Pvp villageAttacked(int areaId) {
        return new Pvp(new Entry(86, areaId));
    }

    /**
     * The prism room of the village is open to the enemies : sent to its owner
     *
     * @param areaId The area of the village
     */
    public static Pvp villageHeartOpenToEnemies(int areaId) {
        return new Pvp(new Entry(87, areaId));
    }

    /**
     * The prism room is closed after the destruction of the heart : sent to the attackers
     * Message "PVP_88" of the client
     *
     * @param areaId The area of the village
     */
    public static Pvp villageHeartClosed(int areaId) {
        return new Pvp(new Entry(88, areaId));
    }

    /**
     * The allies attack the village : sent to the attackers
     *
     * @param areaId The area of the village
     */
    public static Pvp villageAttackedByAllies(int areaId) {
        return new Pvp(new Entry(89, areaId));
    }

    /**
     * The allies have opened the prism room : sent to the attackers
     *
     * @param areaId The area of the village
     */
    public static Pvp villageHeartOpenedByAllies(int areaId) {
        return new Pvp(new Entry(90, areaId));
    }
}
