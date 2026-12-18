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

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * List the item templates on sale for an item type
 *
 * Format : EHL[type]|[template id];[template id];...
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L1164
 */
public final class MarketplaceTemplates {
    private final int type;
    private final Collection<Integer> templates;

    public MarketplaceTemplates(int type, Collection<Integer> templates) {
        this.type = type;
        this.templates = templates;
    }

    @Override
    public String toString() {
        return "EHL" + type + "|" + templates.stream().map(String::valueOf).collect(Collectors.joining(";"));
    }
}
