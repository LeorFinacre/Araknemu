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
import fr.quatrevieux.araknemu.network.game.out.exchange.marketplace.MarketplaceLineMovement;
import fr.quatrevieux.araknemu.network.game.out.exchange.marketplace.MarketplaceLines;
import fr.quatrevieux.araknemu.network.game.out.exchange.marketplace.MarketplaceSearchResult;
import fr.quatrevieux.araknemu.network.game.out.exchange.marketplace.MarketplaceTemplateMovement;
import fr.quatrevieux.araknemu.network.game.out.exchange.marketplace.MarketplaceTemplates;
import fr.quatrevieux.araknemu.network.game.out.info.MarketplaceMessage;

/**
 * Browse the items on sale on a marketplace, and buy them
 */
public final class MarketplaceBuyDialog implements MarketplaceDialog {
    private final ExplorationPlayer player;
    private final GameNpc npc;
    private final GameMarketplace marketplace;
    private final MarketplaceService service;

    public MarketplaceBuyDialog(ExplorationPlayer player, GameNpc npc, GameMarketplace marketplace, MarketplaceService service) {
        this.player = player;
        this.npc = npc;
        this.marketplace = marketplace;
        this.service = service;
    }

    @Override
    public Interaction start() {
        player.send(ExchangeCreated.withData(ExchangeType.HDV_BUY, MarketplaceDialog.parameters(marketplace, npc, marketplace.taxRate(player))));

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
     * Send the item templates on sale for the given item type
     */
    public void type(int type) {
        player.send(new MarketplaceTemplates(type, marketplace.templates(type)));
    }

    /**
     * Send the lines of the given item template
     */
    public void template(int templateId) {
        player.send(new MarketplaceLines(templateId, marketplace.lines(templateId)));
    }

    /**
     * Search an item template
     * If found, the templates of the type and the lines of the template are sent
     */
    public void search(int type, int templateId) {
        if (!marketplace.has(templateId)) {
            player.send(MarketplaceSearchResult.notFound());
            return;
        }

        player.send(MarketplaceSearchResult.found());
        type(type);
        averagePrice(templateId);
        template(templateId);
    }

    /**
     * Buy the cheapest lot of a line
     *
     * @param lineId The line id
     * @param lotIndex The lot size index, starting at 1
     * @param price The price displayed to the buyer
     */
    public void buy(int lineId, int lotIndex, long price) {
        final MarketplaceListing listing;

        try {
            listing = service.buy(marketplace, player, lineId, lotIndex, price);
        } catch (MarketplaceException e) {
            final Error error = MarketplaceDialog.error(e.reason());

            if (error != null) {
                player.send(error);
            }

            return;
        }

        player.send(MarketplaceMessage.lotBought());

        final GameMarketplace.Line line = marketplace.line(lineId);

        if (line != null) {
            player.send(MarketplaceLineMovement.updated(line));
            return;
        }

        player.send(MarketplaceLineMovement.removed(lineId));

        if (!marketplace.has(listing.templateId())) {
            player.send(MarketplaceTemplateMovement.removed(listing.templateId()));
        }
    }
}
