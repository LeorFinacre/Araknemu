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

package fr.quatrevieux.araknemu.game.handler.exchange.marketplace;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.marketplace.MarketplaceBuyDialog;
import fr.quatrevieux.araknemu.network.game.in.exchange.marketplace.MarketplaceSearchRequest;

/**
 * Search an item template on the marketplace
 */
public final class SearchMarketplaceItem extends AbstractExploringPacketHandler<MarketplaceSearchRequest> {
    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, MarketplaceSearchRequest packet) {
        exploration.interactions().get(MarketplaceBuyDialog.class).search(packet.type(), packet.templateId());
    }

    @Override
    public Class<MarketplaceSearchRequest> packet() {
        return MarketplaceSearchRequest.class;
    }
}
