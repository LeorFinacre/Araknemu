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

package fr.quatrevieux.araknemu.network.game.out.basic;

/**
 * Information about a connected player
 * Format: BWK[account pseudo]|[state]|[character name]|[area id or -1]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Basics.as#L164
 */
public final class WhoIsResponse {
    /**
     * The player is connected on the game
     */
    public static final int STATE_IN_GAME = 1;

    private final String pseudo;
    private final String name;
    private final int areaId;

    /**
     * @param pseudo The account pseudo
     * @param name The character name
     * @param areaId The area id of the current map, or -1 if unknown
     */
    public WhoIsResponse(String pseudo, String name, int areaId) {
        this.pseudo = pseudo;
        this.name = name;
        this.areaId = areaId;
    }

    @Override
    public String toString() {
        return "BWK" + pseudo + "|" + STATE_IN_GAME + "|" + name + "|" + areaId;
    }
}
