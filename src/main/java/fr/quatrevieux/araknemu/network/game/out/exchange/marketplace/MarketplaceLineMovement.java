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

package fr.quatrevieux.araknemu.network.game.out.exchange.marketplace;

import fr.quatrevieux.araknemu.game.marketplace.GameMarketplace;

/**
 * A line of the marketplace has changed
 *
 * Format : EHm+[line id]|[template id]|[effects]|[price 1]|[price 10]|[price 100] or EHm-[line id]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L1239
 */
public final class MarketplaceLineMovement {
    private final String data;

    private MarketplaceLineMovement(String data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "EHm" + data;
    }

    public static MarketplaceLineMovement updated(GameMarketplace.Line line) {
        return new MarketplaceLineMovement("+" + line.id() + "|" + line.templateId() + "|" + MarketplaceLines.details(line, '|'));
    }

    public static MarketplaceLineMovement removed(int lineId) {
        return new MarketplaceLineMovement("-" + lineId);
    }
}
