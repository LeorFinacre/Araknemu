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

package fr.quatrevieux.araknemu.game.job.smithmagic;

import fr.quatrevieux.araknemu.data.constant.Effect;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Characteristic line which can be modified by the smithmagic
 * A line is composed of a positive effect, and optionally of the negative effect of the same characteristic
 *
 * The weight is the "power" of one point of the characteristic
 * The rune weight is the weight of the line multiplied by the rune bonus (ex: "Rune Ra Fo" : 10 points * 1 = 10)
 */
public enum SmithmagicCharacteristic {
    STRENGTH(Effect.ADD_STRENGTH, Effect.SUB_STRENGTH, 1),
    INTELLIGENCE(Effect.ADD_INTELLIGENCE, Effect.SUB_INTELLIGENCE, 1),
    AGILITY(Effect.ADD_AGILITY, Effect.SUB_AGILITY, 1),
    CHANCE(Effect.ADD_CHANCE, Effect.SUB_CHANCE, 1),
    WISDOM(Effect.ADD_WISDOM, Effect.SUB_WISDOM, 3),
    VITALITY(Effect.ADD_VITALITY, Effect.SUB_VITALITY, 0.25),
    ACTION_POINTS(Effect.ADD_ACTION_POINTS, Effect.SUB_ACTION_POINTS, 100),
    MOVEMENT_POINTS(Effect.ADD_MOVEMENT_POINTS, Effect.SUB_MOVEMENT_POINTS, 90),
    RANGE(Effect.ADD_RANGE_POINTS, Effect.SUB_RANGE_POINTS, 51),
    SUMMONS(Effect.ADD_SUMMONS, null, 30),
    CRITICAL_HIT(Effect.ADD_CRITICAL_HIT, Effect.SUB_CRITICAL_HIT, 30),
    HEAL(Effect.ADD_HEAL_POINTS, Effect.SUB_HEAL_POINTS, 20),
    DAMAGE(Effect.ADD_DAMAGE, Effect.SUB_DAMAGE, 20),
    DAMAGE_PERCENT(Effect.ADD_DAMAGE_PERCENT, null, 2),
    COUNTER_DAMAGE(Effect.ADD_COUNTER_DAMAGE, null, 30),
    TRAP_DAMAGE(Effect.ADD_TRAP_DAMAGE, null, 15),
    TRAP_PERCENT_DAMAGE(Effect.ADD_TRAP_PERCENT_DAMAGE, null, 2),
    PODS(Effect.ADD_PODS, Effect.SUB_PODS, 0.1),
    INITIATIVE(Effect.ADD_INITIATIVE, Effect.SUB_INITIATIVE, 0.1),
    PROSPECTING(Effect.ADD_DISCERNMENT, Effect.SUB_DISCERNMENT, 3),
    RESISTANCE_PERCENT_EARTH(Effect.ADD_REDUCE_DAMAGE_PERCENT_EARTH, Effect.SUB_REDUCE_DAMAGE_PERCENT_EARTH, 6),
    RESISTANCE_PERCENT_WATER(Effect.ADD_REDUCE_DAMAGE_PERCENT_WATER, Effect.SUB_REDUCE_DAMAGE_PERCENT_WATER, 6),
    RESISTANCE_PERCENT_WIND(Effect.ADD_REDUCE_DAMAGE_PERCENT_WIND, Effect.SUB_REDUCE_DAMAGE_PERCENT_WIND, 6),
    RESISTANCE_PERCENT_FIRE(Effect.ADD_REDUCE_DAMAGE_PERCENT_FIRE, Effect.SUB_REDUCE_DAMAGE_PERCENT_FIRE, 6),
    RESISTANCE_PERCENT_NEUTRAL(Effect.ADD_REDUCE_DAMAGE_PERCENT_NEUTRAL, Effect.SUB_REDUCE_DAMAGE_PERCENT_NEUTRAL, 6),
    RESISTANCE_EARTH(Effect.ADD_REDUCE_DAMAGE_EARTH, Effect.SUB_REDUCE_DAMAGE_EARTH, 2),
    RESISTANCE_WATER(Effect.ADD_REDUCE_DAMAGE_WATER, Effect.SUB_REDUCE_DAMAGE_WATER, 2),
    RESISTANCE_WIND(Effect.ADD_REDUCE_DAMAGE_WIND, Effect.SUB_REDUCE_DAMAGE_WIND, 2),
    RESISTANCE_FIRE(Effect.ADD_REDUCE_DAMAGE_FIRE, Effect.SUB_REDUCE_DAMAGE_FIRE, 2),
    RESISTANCE_NEUTRAL(Effect.ADD_REDUCE_DAMAGE_NEUTRAL, Effect.SUB_REDUCE_DAMAGE_NEUTRAL, 2),
    ;

    private static final Map<Effect, SmithmagicCharacteristic> BY_EFFECT = new EnumMap<>(Effect.class);

    static {
        for (SmithmagicCharacteristic characteristic : values()) {
            BY_EFFECT.put(characteristic.positive, characteristic);

            if (characteristic.negative != null) {
                BY_EFFECT.put(characteristic.negative, characteristic);
            }
        }
    }

    private final Effect positive;
    private final @Nullable Effect negative;
    private final double weight;

    SmithmagicCharacteristic(Effect positive, @Nullable Effect negative, double weight) {
        this.positive = positive;
        this.negative = negative;
        this.weight = weight;
    }

    /**
     * The effect used when the value of the line is positive
     */
    public Effect positive() {
        return positive;
    }

    /**
     * The effect used when the value of the line is negative
     * May be null if the characteristic cannot be negative
     */
    public @Nullable Effect negative() {
        return negative;
    }

    /**
     * The weight of one point of the characteristic
     */
    public double weight() {
        return weight;
    }

    /**
     * Get the sign of the effect on the line
     *
     * @return 1 for the positive effect, -1 for the negative one
     */
    public int sign(Effect effect) {
        return effect == positive ? 1 : -1;
    }

    /**
     * Get the characteristic line of an effect
     *
     * @return The line, or null if the effect cannot be modified by the smithmagic
     */
    public static @Nullable SmithmagicCharacteristic byEffect(Effect effect) {
        return BY_EFFECT.get(effect);
    }
}
