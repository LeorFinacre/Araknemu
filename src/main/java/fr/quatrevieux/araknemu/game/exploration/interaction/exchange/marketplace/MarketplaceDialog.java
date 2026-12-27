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

package fr.quatrevieux.araknemu.game.exploration.interaction.exchange.marketplace;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeInteraction;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;
import fr.quatrevieux.araknemu.game.marketplace.GameMarketplace;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceException;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.MarketplaceMessage;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Dialog with a marketplace : selling or buying
 */
public interface MarketplaceDialog extends ExchangeInteraction {
    /**
     * The marketplace
     */
    public GameMarketplace marketplace();

    /**
     * Send the average unit price of the item template
     */
    public void averagePrice(int templateId);

    /**
     * Format the marketplace parameters for the exchange creation packet
     * Format : [lot sizes];[item types];[tax];[max level];[max items];[npc id];[sell duration]
     *
     * @param marketplace The marketplace
     * @param npc The npc of the marketplace
     * @param tax The tax rate of the player, in percent
     *
     * @see GameMarketplace#taxRate(fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer)
     */
    public static String parameters(GameMarketplace marketplace, GameNpc npc, double tax) {
        final Marketplace entity = marketplace.entity();
        final StringBuilder types = new StringBuilder();

        for (int type : entity.itemTypes()) {
            if (types.length() > 0) {
                types.append(',');
            }

            types.append(type);
        }

        final String formattedTax = tax == Math.rint(tax) ? Long.toString((long) tax) : Double.toString(tax);

        return GameMarketplace.lotSizes() + ";"
            + types + ";"
            + formattedTax + ";"
            + entity.maxLevel() + ";"
            + entity.maxItems() + ";"
            + npc.id() + ";"
            + entity.sellDuration()
        ;
    }

    /**
     * Get the error to send for the failure reason
     *
     * @return The error, or null if the action is silently ignored
     */
    public static @Nullable Error error(MarketplaceException.Reason reason) {
        switch (reason) {
            case BAD_ITEM:
                return MarketplaceMessage.badItem();

            case TOO_MANY_ITEMS:
                return MarketplaceMessage.tooManyItems();

            case CANNOT_PAY_TAX:
                return MarketplaceMessage.cannotPayTax();

            case NOT_ENOUGH_KAMAS:
                return MarketplaceMessage.notEnoughKamas();

            case UNAVAILABLE:
                return MarketplaceMessage.itemUnavailable();

            default:
                return null;
        }
    }
}
