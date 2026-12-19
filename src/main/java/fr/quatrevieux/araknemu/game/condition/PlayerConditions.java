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

import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.alignment.order.AlignmentFeat;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;

/**
 * The basic conditions on a player
 *
 * - PL : the player level, like "PL>9"
 * - PG : the player race (breed) id, like "PG=1" for a Feca
 * - PK : the player kamas, like "PK>99"
 * - PO : the player has the item, like "PO=8545" or "PO=289,6" for a quantity, and "PO!8545" if the player has not the item
 * - PJ : the player knows the job, like "PJ=36"
 * - SP : the player knows the spell, like "SP=413", or "SP!413" if the player does not know the spell
 * - Ps : the player alignment id, like "Ps=1" for a Bontarian, or "Ps=0" for a neutral player
 * - PP : the player alignment grade, like "PP>2" (0 if the player is not aligned)
 * - PD : the player dishonor points, like "PD>0"
 * - PS : the player gender, "PS=0" for a male and "PS=1" for a female
 * - PZ : number of days since the last alignment change, like "PZ<14"
 */
public final class PlayerConditions {
    private PlayerConditions() {
    }

    /**
     * Register the conditions into the parser
     */
    public static ConditionParser register(ConditionParser parser) {
        return parser
            .register("PL", (operator, value) -> {
                final long level = Long.parseLong(value);

                return player -> ConditionParser.compare(operator, player.properties().experience().level(), level);
            })
            .register("PG", (operator, value) -> {
                final long race = Long.parseLong(value);

                return player -> ConditionParser.compare(operator, player.race().race().ordinal(), race);
            })
            .register("PK", (operator, value) -> {
                final long kamas = Long.parseLong(value);

                return player -> ConditionParser.compare(operator, player.inventory().kamas(), kamas);
            })
            .register("PO", PlayerConditions::item)
            .register("PW", (operator, value) -> {
                final long pods = Long.parseLong(value);

                // Free pods : maximum pods minus the inventory weight
                return player -> ConditionParser.compare(operator, player.properties().characteristics().pods() - player.inventory().weight(), pods);
            })
            .register("Ps", (operator, value) -> {
                final long side = Long.parseLong(value);

                return player -> ConditionParser.compare(operator, player.properties().alignment().side().id(), side);
            })
            .register("PP", (operator, value) -> {
                final long grade = Long.parseLong(value);

                return player -> ConditionParser.compare(operator, player.properties().alignment().grade(), grade);
            })
            .register("Pa", (operator, value) -> {
                final long level = Long.parseLong(value);

                return player -> ConditionParser.compare(operator, player.properties().alignment().level(), level);
            })
            .register("Pg", PlayerConditions::feat)
            .register("PD", (operator, value) -> {
                final long dishonor = Long.parseLong(value);

                return player -> ConditionParser.compare(operator, player.properties().alignment().dishonor(), dishonor);
            })
            .register("PS", (operator, value) -> {
                final long gender = Long.parseLong(value);

                return player -> ConditionParser.compare(operator, player.spriteInfo().gender().ordinal(), gender);
            })
            .register("PR", (operator, value) -> {
                final long married = Long.parseLong(value);

                return player -> ConditionParser.compare(operator, player.properties().spouse().married() ? 1 : 0, married);
            })
            .register("PZ", (operator, value) -> {
                final long days = Long.parseLong(value);

                return player -> ConditionParser.compare(operator, player.properties().alignment().daysSinceLastChange(), days);
            })
            .register("PJ", (operator, value) -> {
                final Job job = Job.byId(Integer.parseInt(value));

                if (job == null) {
                    throw new IllegalArgumentException("Invalid job " + value);
                }

                return player -> ConditionParser.is(operator, player.jobs().has(job));
            })
            .register("SP", (operator, value) -> {
                final int spellId = Integer.parseInt(value);

                return player -> ConditionParser.is(operator, player.properties().spells().has(spellId));
            })
        ;
    }

    /**
     * Get the quantity of an item in the player inventory (all the stacks of the item template)
     */
    public static int quantity(GamePlayer player, int itemId) {
        int quantity = 0;

        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == itemId) {
                quantity += entry.quantity();
            }
        }

        return quantity;
    }

    /**
     * Condition on an alignment feat ("don") of the player : "Pg=feat" or "Pg=feat,level"
     *
     * Without level, check if the player has the feat (operators "=" and "!", or ">" which is the same as "=")
     * With a level, compare the level of the feat of the player (0 if the player does not have the feat)
     */
    private static PlayerCondition feat(char operator, String value) {
        final String[] parts = value.split(",", 2);
        final int featId = Integer.parseInt(parts[0].trim());

        if (parts.length > 1) {
            final long level = Long.parseLong(parts[1].trim());

            // Check the operator
            ConditionParser.compare(operator, 0, level);

            return player -> ConditionParser.compare(
                operator,
                player.properties().alignment().feat(featId).map(AlignmentFeat::level).orElse(0),
                level
            );
        }

        final char hasOperator = operator == '>' ? '=' : operator;

        // Check the operator
        ConditionParser.is(hasOperator, true);

        return player -> ConditionParser.is(hasOperator, player.properties().alignment().feat(featId).isPresent());
    }

    private static PlayerCondition item(char operator, String value) {
        final String[] parts = value.split(",", 2);
        final int itemId = Integer.parseInt(parts[0].trim());
        final int quantity = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 1;

        // Check the operator
        ConditionParser.is(operator, true);

        return player -> ConditionParser.is(operator, quantity(player, itemId) >= quantity);
    }
}
