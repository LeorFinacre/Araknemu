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

package fr.quatrevieux.araknemu.game.conquest;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;

import java.util.function.Supplier;

/**
 * Register the player conditions on the conquest
 */
public final class ConquestConditions {
    private ConquestConditions() {
    }

    /**
     * Register the conditions into the parser
     *
     * "Am=1" : the Bontarians are the minority alignment, i.e. their world balance is lower than the one of the Brakmarians.
     * "Am=2" : the Brakmarians are the minority alignment.
     * When the balances are equal (i.e. without counted player), there is no minority alignment.
     * Used by Morrie Gane, who changes the alignment of the player for free if he joins the minority alignment.
     *
     * @param parser The parser to fill
     * @param service The conquest service. A supplier is used because the service is created after the parser.
     */
    public static ConditionParser register(ConditionParser parser, Supplier<ConquestService> service) {
        return parser.register("Am", (operator, value) -> {
            final int id = Integer.parseInt(value.trim());
            final Alignment alignment = id == Alignment.BONTARIAN.id() ? Alignment.BONTARIAN : id == Alignment.BRAKMARIAN.id() ? Alignment.BRAKMARIAN : Alignment.NONE;

            if (!ConquestService.canConquer(alignment)) {
                throw new IllegalArgumentException("Invalid conquering alignment " + value);
            }

            // Check the operator
            ConditionParser.is(operator, true);

            return player -> ConditionParser.is(operator, minority(service.get(), alignment));
        });
    }

    /**
     * Check if the alignment is the minority one
     */
    public static boolean minority(ConquestService service, Alignment alignment) {
        final Alignment other = alignment == Alignment.BONTARIAN ? Alignment.BRAKMARIAN : Alignment.BONTARIAN;

        return service.worldBalance(alignment) < service.worldBalance(other);
    }
}
