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

package fr.quatrevieux.araknemu.game.conquest.prison;

import fr.quatrevieux.araknemu.game.condition.ConditionParser;

import java.util.function.Supplier;

/**
 * Register the player conditions on the prison
 */
public final class PrisonConditions {
    private PrisonConditions() {
    }

    /**
     * Register the conditions into the parser
     *
     * "Pi=1" : the player is in prison, "Pi=0" : the player is free.
     * Used by the jailer dialogs and by the exits of the prisons.
     *
     * @param parser The parser to fill
     * @param service The prison service. A supplier is used because the service is created after the parser.
     */
    public static ConditionParser register(ConditionParser parser, Supplier<PrisonService> service) {
        return parser.register("Pi", (operator, value) -> {
            final boolean prisoner = Integer.parseInt(value.trim()) != 0;

            // Check the operator
            ConditionParser.is(operator, true);

            return player -> ConditionParser.is(operator, service.get().isPrisoner(player) == prisoner);
        });
    }
}
