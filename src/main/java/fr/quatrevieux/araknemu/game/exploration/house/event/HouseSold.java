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

package fr.quatrevieux.araknemu.game.exploration.house.event;

import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;

/**
 * A house has been bought from its previous owner
 */
public final class HouseSold {
    private final GameHouse house;
    private final int sellerAccountId;

    public HouseSold(GameHouse house, int sellerAccountId) {
        this.house = house;
        this.sellerAccountId = sellerAccountId;
    }

    /**
     * The sold house. The owner is already the buyer.
     */
    public GameHouse house() {
        return house;
    }

    /**
     * The account of the previous owner
     */
    public int sellerAccountId() {
        return sellerAccountId;
    }
}
