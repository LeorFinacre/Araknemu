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

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;
import fr.quatrevieux.araknemu.game.marketplace.GameMarketplace;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceException;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceListing;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceService;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.marketplace.MarketplaceAveragePrice;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.exchange.marketplace.MarketplaceSellList;
import fr.quatrevieux.araknemu.network.game.out.exchange.marketplace.MarketplaceSellMovement;

import java.time.Instant;

/**
 * Put items on sale on a marketplace, or take them back
 */
public final class MarketplaceSellDialog implements MarketplaceDialog {
    private final ExplorationPlayer player;
    private final GameNpc npc;
    private final GameMarketplace marketplace;
    private final MarketplaceService service;

    public MarketplaceSellDialog(ExplorationPlayer player, GameNpc npc, GameMarketplace marketplace, MarketplaceService service) {
        this.player = player;
        this.npc = npc;
        this.marketplace = marketplace;
        this.service = service;
    }

    @Override
    public Interaction start() {
        player.send(ExchangeCreated.withData(ExchangeType.HDV_SELL, MarketplaceDialog.parameters(marketplace, npc, marketplace.taxRate(player))));
        player.send(new MarketplaceSellList(marketplace.listings(player.account().id()), Instant.now(), marketplace.entity().sellDuration()));

        return this;
    }

    @Override
    public void stop() {
        leave();
    }

    @Override
    public void leave() {
        player.interactions().remove();
        player.send(ExchangeLeaved.accepted());
    }

    @Override
    public GameMarketplace marketplace() {
        return marketplace;
    }

    @Override
    public void averagePrice(int templateId) {
        player.send(new MarketplaceAveragePrice(templateId, service.averagePrice(templateId)));
    }

    /**
     * Handle an item movement
     *
     * @param id The inventory entry id to put on sale, or the listing id to take back
     * @param quantity The lot size index (starting at 1) to put on sale, or a negative value to take back the item
     * @param price The price of the lot
     */
    public void item(int id, int quantity, long price) {
        try {
            if (quantity > 0) {
                final MarketplaceListing listing = service.sell(marketplace, player, id, quantity, price);

                player.send(MarketplaceSellMovement.added(listing, Instant.now(), marketplace.entity().sellDuration()));
            } else if (quantity < 0) {
                player.send(MarketplaceSellMovement.removed(service.takeBack(marketplace, player, id)));
            }
        } catch (MarketplaceException e) {
            final Error error = MarketplaceDialog.error(e.reason());

            if (error != null) {
                player.send(error);
            }
        }
    }
}
