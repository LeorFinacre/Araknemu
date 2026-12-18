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

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * List the lines of an item template, with the cheapest price of each lot size
 *
 * Format : EHl[template id]|[line id];[effects];[price 1];[price 10];[price 100]|...
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L1218
 */
public final class MarketplaceLines {
    private final int templateId;
    private final Collection<GameMarketplace.Line> lines;

    public MarketplaceLines(int templateId, Collection<GameMarketplace.Line> lines) {
        this.templateId = templateId;
        this.lines = lines;
    }

    @Override
    public String toString() {
        return "EHl" + templateId + (lines.isEmpty() ? "" : "|" + lines.stream().map(line -> format(line, ';')).collect(Collectors.joining("|")));
    }

    static String format(GameMarketplace.Line line, char separator) {
        return line.id() + String.valueOf(separator) + details(line, separator);
    }

    /**
     * Format the effects and the prices of the line
     */
    static String details(GameMarketplace.Line line, char separator) {
        final StringBuilder sb = new StringBuilder(MarketplaceSellList.EFFECTS_TRANSFORMER.serialize(line.effects()));

        for (long price : line.prices()) {
            sb.append(separator);

            if (price > 0) {
                sb.append(price);
            }
        }

        return sb.toString();
    }
}
