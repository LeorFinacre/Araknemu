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

package fr.quatrevieux.araknemu.game.exploration.interaction.mountpark;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.PropertyError;
import fr.quatrevieux.araknemu.network.game.out.mountpark.MountParkSaleClosed;
import fr.quatrevieux.araknemu.network.game.out.mountpark.OpenMountParkSale;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Dialog for buying a mount park, or changing its sale price
 * The client displays the purchase or the sale form depending on the park ownership
 */
public final class MountParkSaleDialog implements Interaction {
    private final ExplorationPlayer player;
    private final GameMountPark park;
    private final MountParkService service;

    public MountParkSaleDialog(ExplorationPlayer player, GameMountPark park, MountParkService service) {
        this.player = player;
        this.park = park;
        this.service = service;
    }

    @Override
    public MountParkSaleDialog start() {
        player.send(new OpenMountParkSale(park.price(), park.forSale() ? park.price() : park.basePrice()));

        return this;
    }

    @Override
    public void stop() {
        player.send(new MountParkSaleClosed());
    }

    /**
     * Get the park of the dialog
     */
    public GameMountPark park() {
        return park;
    }

    /**
     * Buy the park, and close the dialog
     *
     * @param price The price accepted by the player
     */
    public void buy(long price) {
        close();

        final Object error = purchaseError(service.buy(park, player.player(), price));

        if (error != null) {
            player.send(error);
        }
    }

    /**
     * Change the sale price of the park, and close the dialog
     *
     * @param price The new sale price. 0 to remove the park from sale.
     */
    public void sell(@NonNegative long price) {
        close();

        final Object error = saleError(service.sell(park, player.player(), price));

        if (error != null) {
            player.send(error);
        }
    }

    private void close() {
        player.interactions().remove();
        stop();
    }

    /**
     * Get the error packet of a purchase result
     *
     * @return The error packet, or null on success
     */
    public static @Nullable Object purchaseError(MountParkService.PurchaseResult result) {
        switch (result) {
            case PUBLIC:
                return PropertyError.cantBuyPublicMountPark();

            case NO_GUILD:
                return Error.notInGuild();

            case NOT_LEADER:
                return PropertyError.onlyGuildLeaderCanBuyMountPark();

            case NOT_FOR_SALE:
                return PropertyError.mountParkNotForSale();

            case LIMIT_REACHED:
            case GUILD_TOO_YOUNG:
                return PropertyError.cantBuyMoreMountParks();

            case NOT_ENOUGH_KAMAS:
                return Error.notEnoughKamas();

            default:
                return null;
        }
    }

    /**
     * Get the error packet of a sale result
     *
     * @return The error packet, or null on success
     */
    public static @Nullable Object saleError(MountParkService.SaleResult result) {
        switch (result) {
            case PUBLIC:
                return PropertyError.cantSellPublicMountPark();

            case NOT_OWNER:
                return PropertyError.cantSellNotOwnedMountPark();

            default:
                return null;
        }
    }
}
