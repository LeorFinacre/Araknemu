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

package fr.quatrevieux.araknemu.game.exploration.interaction.house;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.network.game.out.house.HousePurchaseResult;
import fr.quatrevieux.araknemu.network.game.out.house.HouseSaleClosed;
import fr.quatrevieux.araknemu.network.game.out.house.HouseSalePriceChanged;
import fr.quatrevieux.araknemu.network.game.out.house.OpenHouseSale;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.PropertyError;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Dialog for buying a house, or changing its sale price
 * The client displays the purchase or the sale form depending on the house ownership
 */
public final class HouseSaleDialog implements Interaction {
    private final ExplorationPlayer player;
    private final GameHouse house;
    private final HouseService service;

    public HouseSaleDialog(ExplorationPlayer player, GameHouse house, HouseService service) {
        this.player = player;
        this.house = house;
        this.service = service;
    }

    @Override
    public HouseSaleDialog start() {
        player.send(new OpenHouseSale(house.id(), house.price()));

        return this;
    }

    @Override
    public void stop() {
        player.send(new HouseSaleClosed());
    }

    /**
     * Get the house of the dialog
     */
    public GameHouse house() {
        return house;
    }

    /**
     * Buy the house, and close the dialog
     *
     * @param price The price accepted by the player
     */
    public void buy(long price) {
        switch (service.buy(house, player.player(), price)) {
            case SUCCESS:
                player.send(HousePurchaseResult.success(house.id(), price > 0 ? price : 0));
                break;

            case HOUSE_LIMIT_REACHED:
                player.send(PropertyError.cantOwnMoreHouses(HouseService.MAX_HOUSES_PER_ACCOUNT));
                break;

            case WRONG_PRICE:
                player.send(HousePurchaseResult.wrongPrice(house.price()));
                break;

            case NOT_ENOUGH_KAMAS:
                player.send(Error.notEnoughKamas());
                break;

            default:
                player.send(HousePurchaseResult.failed());
        }

        close();
    }

    /**
     * Change the sale price of the house, and close the dialog
     *
     * @param price The new sale price. 0 to remove the house from sale.
     */
    public void sell(@NonNegative long price) {
        if (service.sell(house, player.player(), price)) {
            player.send(new HouseSalePriceChanged(house.id(), price));
        }

        close();
    }

    private void close() {
        player.interactions().remove();
        stop();
    }
}
