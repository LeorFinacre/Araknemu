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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.interaction.house.HouseSaleDialog;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;

/**
 * Open the dialog for buying a house, or changing its sale price
 * This class handles the "buy", "sell" and "change sale price" skills of the house door
 */
public final class ManageHouseSale extends AbstractInstantSkill {
    public static final int BUY = 97;
    public static final int SELL = 98;
    public static final int CHANGE_PRICE = 108;

    private final int id;
    private final HouseService service;

    /**
     * @param id The skill id. Should be {@link ManageHouseSale#BUY}, {@link ManageHouseSale#SELL} or {@link ManageHouseSale#CHANGE_PRICE}
     * @param service The house service
     */
    public ManageHouseSale(int id, HouseService service) {
        this.id = id;
        this.service = service;
    }

    @Override
    public int id() {
        return id;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        final GameHouse house = service.byDoor(object.map().id(), object.cell().id());

        if (house == null || player.interactions().busy()) {
            return false;
        }

        // Only the owner can change the price
        if (id != BUY && !house.ownedBy(player.account().id())) {
            return false;
        }

        player.interactions().start(new HouseSaleDialog(player, house, service));

        return true;
    }
}
