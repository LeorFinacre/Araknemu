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

package fr.quatrevieux.araknemu.game.player.spouse;

import fr.quatrevieux.araknemu.data.living.entity.player.Player;

/**
 * The spouse of a player
 */
public final class PlayerSpouse {
    private final Player entity;

    public PlayerSpouse(Player entity) {
        this.entity = entity;
    }

    /**
     * The spouse character id, or 0 if the player is not married
     */
    public int id() {
        return entity.spouseId();
    }

    /**
     * Check if the player is married
     */
    public boolean married() {
        return entity.spouseId() > 0;
    }

    /**
     * Marry the player to the given character
     *
     * @param spouseId The spouse character id
     */
    public void marry(int spouseId) {
        entity.setSpouseId(spouseId);
    }

    /**
     * Break the marriage
     */
    public void divorce() {
        entity.setSpouseId(0);
    }
}
