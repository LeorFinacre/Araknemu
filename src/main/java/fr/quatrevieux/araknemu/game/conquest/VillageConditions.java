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
import fr.quatrevieux.araknemu.game.player.GamePlayer;

import java.util.function.Supplier;

/**
 * Register the player conditions on the conquest villages
 */
public final class VillageConditions {
    private VillageConditions() {
    }

    /**
     * Register the conditions into the parser
     *
     * "Pv=81" : the player can use the advantages of the village 81, i.e. the village is owned by the alignment of the player,
     * or by no conquering alignment (neutral village, or unknown village).
     * "Pv!81" : the village is owned by another alignment.
     * Used by the dialogs of the villages (sellers, temple, dungeon entrance).
     *
     * @param parser The parser to fill
     * @param service The conquest service. A supplier is used because the service is created after the parser.
     */
    public static ConditionParser register(ConditionParser parser, Supplier<ConquestService> service) {
        return parser.register("Pv", (operator, value) -> {
            final int villageId = Integer.parseInt(value.trim());

            // Check the operator
            ConditionParser.is(operator, true);

            return player -> ConditionParser.is(operator, canUse(service.get(), villageId, player));
        });
    }

    /**
     * Check if the player can use the advantages of the village
     */
    private static boolean canUse(ConquestService service, int villageId, GamePlayer player) {
        for (Village village : service.villages()) {
            if (village.id() == villageId) {
                final Alignment owner = village.owner();

                return !ConquestService.canConquer(owner) || owner == player.properties().alignment().side();
            }
        }

        return true;
    }
}
