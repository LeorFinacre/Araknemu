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

import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.alignment.order.AlignmentFeat;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.OptionalLong;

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
 * - PW : the free pods of the player, like "PW>499"
 * - PT : hours since an item has been received (effect 805), like "PT>2052,24"
 * - Pf : the player is a ghost, "Pf=1" for a ghost and "Pf=0" for a living player
 * - Pe : the player has equipped an item of the template, like "Pe=150"
 * - Th : the hour of the server time (0 to 23), like "Th=21" from 21:00 to 21:59, or "Th>21" from 22:00 to 23:59
 * - Fr : the number of friends of the player contacts list, like "Fr>0" (Incarnam quest 189)
 */
public final class PlayerConditions {
    private PlayerConditions() {
    }

    /**
     * Register the conditions into the parser
     */
    public static ConditionParser register(ConditionParser parser) {
        return register(parser, Clock.systemDefaultZone());
    }

    /**
     * Register the conditions into the parser
     *
     * @param clock The clock of the server time, for the condition on the hour
     */
    public static ConditionParser register(ConditionParser parser, Clock clock) {
        return parser
            .register("Th", (operator, value) -> {
                final long hour = Long.parseLong(value);

                return player -> ConditionParser.compare(operator, LocalTime.now(clock).getHour(), hour);
            })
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
            .register("PT", PlayerConditions::receivedSince)
            .register("Pf", (operator, value) -> {
                final boolean ghost = Integer.parseInt(value.trim()) != 0;

                // Check the operator
                ConditionParser.is(operator, true);

                return player -> ConditionParser.is(operator, player.properties().energy().ghost() == ghost);
            })
            .register("Pe", (operator, value) -> {
                final int itemId = Integer.parseInt(value.trim());

                // Check the operator
                ConditionParser.is(operator, true);

                return player -> ConditionParser.is(operator, equipped(player, itemId));
            })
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
            .register("PJ", PlayerConditions::job)
            .register("Ph", (operator, value) -> {
                final boolean hunting = Integer.parseInt(value.trim()) != 0;

                // Check the operator
                ConditionParser.is(operator, true);

                return player -> ConditionParser.is(operator, huntingWeapon(player) == hunting);
            })
            .register("SP", (operator, value) -> {
                final int spellId = Integer.parseInt(value);

                return player -> ConditionParser.is(operator, player.properties().spells().has(spellId));
            })
            .register("Fr", (operator, value) -> {
                final int friends = Integer.parseInt(value.trim());

                return player -> ConditionParser.compare(operator, player.contacts().count(ContactType.FRIEND), friends);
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

    /**
     * Condition on the time since an item has been received (effect "Recu le", 805) : "PT>item,hours" or "PT<item,hours"
     * Like "PT>2052,24" for a permission received more than 24 hours ago
     *
     * The age of the most recent dated item of the template is compared, in minutes
     * The condition is always false if the player has no dated item of this template
     */
    private static PlayerCondition receivedSince(char operator, String value) {
        final String[] parts = value.split(",", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid PT condition : expected item and hours, like \"PT>2052,24\"");
        }

        final int itemId = Integer.parseInt(parts[0].trim());
        final long minutes = Long.parseLong(parts[1].trim()) * 60;

        return player -> {
            final OptionalLong age = receivedAge(player, itemId, LocalDateTime.now());

            return age.isPresent() && ConditionParser.compare(operator, age.getAsLong(), minutes);
        };
    }

    /**
     * Condition on a job : "PJ=job" (the job is known) or "PJ=job,level" (the job is known with at least this level),
     * like the conditions of the client ("Chasseur (niv. 10)")
     */
    private static PlayerCondition job(char operator, String value) {
        final String[] parts = value.split(",", 2);
        final Job job = Job.byId(Integer.parseInt(parts[0].trim()));

        if (job == null) {
            throw new IllegalArgumentException("Invalid job " + value);
        }

        final int level = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 0;

        return player -> {
            final GameJob learned = player.jobs().get(job);

            return ConditionParser.is(operator, learned != null && learned.level() >= level);
        };
    }

    /**
     * Check if the equipped weapon is a hunting weapon (effect "Arme de chasse"), required to get the meats of the monsters
     */
    public static boolean huntingWeapon(GamePlayer player) {
        return player.inventory().bySlot(WeaponSlot.SLOT_ID)
            .map(entry -> entry.item().specials().stream().anyMatch(effect -> effect.effect() == Effect.HUNTER_WEAPON))
            .orElse(false)
        ;
    }

    /**
     * Check if the player has equipped an item of the given template
     */
    public static boolean equipped(GamePlayer player, int itemId) {
        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == itemId && !entry.isDefaultPosition()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Get the age, in minutes, of the most recent dated item of the given template
     */
    static OptionalLong receivedAge(GamePlayer player, int itemId, LocalDateTime now) {
        OptionalLong age = OptionalLong.empty();

        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() != itemId) {
                continue;
            }

            for (SpecialEffect effect : entry.item().specials()) {
                if (effect.effect() != Effect.RECEIVED_DATE) {
                    continue;
                }

                final int[] arguments = effect.arguments();
                final LocalDateTime received;

                try {
                    received = LocalDateTime.of(arguments[0], arguments[1] / 100 + 1, arguments[1] % 100, arguments[2] / 100, arguments[2] % 100);
                } catch (DateTimeException e) {
                    continue;
                }

                final long minutes = Duration.between(received, now).toMinutes();

                if (!age.isPresent() || minutes < age.getAsLong()) {
                    age = OptionalLong.of(minutes);
                }
            }
        }

        return age;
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
