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

package fr.quatrevieux.araknemu.game.guild;

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Tax collector characteristics which can be boosted using guild boost points
 */
public enum GuildBoost {
    PROSPECTING('p', 1, 1, 100, 500),
    WISDOM('x', 1, 1, 100, 400),
    PODS('o', 1, 20, 1000, 5000),
    TAX_COLLECTORS('k', 10, 1, 1, 50);

    private final char code;
    private final @Positive int cost;
    private final @Positive int gain;
    private final @Positive int initial;
    private final @Positive int max;

    GuildBoost(char code, @Positive int cost, @Positive int gain, @Positive int initial, @Positive int max) {
        this.code = code;
        this.cost = cost;
        this.gain = gain;
        this.initial = initial;
        this.max = max;
    }

    /**
     * The boost code, used by the protocol
     */
    public char code() {
        return code;
    }

    /**
     * Number of boost points required for one boost
     */
    public @Positive int cost() {
        return cost;
    }

    /**
     * The characteristic gain for one boost
     */
    public @Positive int gain() {
        return gain;
    }

    /**
     * The value of the characteristic on a new guild : the characteristic cannot be lower
     */
    public @Positive int initial() {
        return initial;
    }

    /**
     * The maximum value of the characteristic
     */
    public @Positive int max() {
        return max;
    }

    /**
     * Get the current value of the characteristic
     */
    @NonNegative int get(Guild guild) {
        switch (this) {
            case PROSPECTING:
                return guild.taxCollectorProspecting();
            case WISDOM:
                return guild.taxCollectorWisdom();
            case PODS:
                return guild.taxCollectorPods();
            default:
                return guild.maxTaxCollectors();
        }
    }

    /**
     * Change the characteristic value
     */
    void set(Guild guild, @NonNegative int value) {
        switch (this) {
            case PROSPECTING:
                guild.setTaxCollectorProspecting(value);
                break;
            case WISDOM:
                guild.setTaxCollectorWisdom(value);
                break;
            case PODS:
                guild.setTaxCollectorPods(value);
                break;
            default:
                guild.setMaxTaxCollectors(value);
        }
    }

    /**
     * Get a boost by its protocol code
     *
     * @param code The boost code
     *
     * @return The boost, or null if the code is invalid
     */
    public static @Nullable GuildBoost byCode(char code) {
        for (GuildBoost boost : values()) {
            if (boost.code == code) {
                return boost;
            }
        }

        return null;
    }
}
