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

package fr.quatrevieux.araknemu.game.condition;

/**
 * Register the conditions on the position of the player
 */
public final class PositionConditions {
    private PositionConditions() {
    }

    /**
     * Register the conditions into the parser
     *
     * "Mp=8338" : the player is on the map 8338, "Mp!8338" : the player is on another map.
     * Used by the drops of the monsters which depend on the room of a dungeon (the Firefacts of the Zillas).
     * At the end of a fight, the position of the player is still the map of the fight.
     *
     * @param parser The parser to fill
     */
    public static ConditionParser register(ConditionParser parser) {
        return parser.register("Mp", (operator, value) -> {
            final int mapId = Integer.parseInt(value.trim());

            // Check the operator
            ConditionParser.is(operator, true);

            return player -> ConditionParser.is(operator, player.position().map() == mapId);
        });
    }
}
