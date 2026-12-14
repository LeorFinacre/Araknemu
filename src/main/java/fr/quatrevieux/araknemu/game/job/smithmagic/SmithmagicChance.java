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

import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.EnumMap;
import java.util.Map;

/**
 * Compute the chances of the results of a rune applied on an item
 *
 * The chances depends on :
 * - the state of the line : the value after the rune, compared to the jet of the item template
 * - the state of the item : the current weight of the item, compared to the weight range of the item template
 * - the weight of the rune
 *
 * Three cases are handled :
 * - normal : the line exists on the template, and the value stays under the maximum of the jet
 * - overmax : the value exceeds the maximum of the jet. The total weight of the line cannot exceed 100.
 * - exotic : the line does not exist on the template. The total weight of the exotic lines cannot exceed 100.
 *
 * Port of the StarLoco formulas
 */
public final class SmithmagicChance {
    /**
     * Maximal weight of an overmax or exotic line
     */
    public static final int MAX_WEIGHT = 100;

    private static final int LEVEL_FACTOR = 5;

    private final @NonNegative int critical;
    private final @NonNegative int neutral;
    private final @NonNegative int failure;

    public SmithmagicChance(@NonNegative int critical, @NonNegative int neutral, @NonNegative int failure) {
        this.critical = critical;
        this.neutral = neutral;
        this.failure = failure;
    }

    /**
     * Chance, in percent, of a critical success : the rune is applied without loss
     */
    public @NonNegative int critical() {
        return critical;
    }

    /**
     * Chance, in percent, of a neutral success : the rune is applied, but the item loses some other characteristics
     */
    public @NonNegative int neutral() {
        return neutral;
    }

    /**
     * Chance, in percent, of a failure : the rune is not applied, and the item loses some characteristics
     */
    public @NonNegative int failure() {
        return failure;
    }

    @Override
    public String toString() {
        return "SmithmagicChance{critical=" + critical + ", neutral=" + neutral + ", failure=" + failure + '}';
    }

    /**
     * Compute the chances of applying a rune on an item
     *
     * @param template The item template
     * @param item The current effects of the item
     * @param rune The applied rune
     */
    public static SmithmagicChance compute(ItemTemplate template, SmithmagicEffects item, Rune rune) {
        final Map<SmithmagicCharacteristic, Jet> jets = jets(template);
        final Jet jet = jets.get(rune.characteristic());

        final double pointWeight = rune.characteristic().weight();
        final double runeWeight = rune.weight();
        final int actual = item.value(rune.characteristic());
        final int maxJet = jet != null ? jet.max() : 1;
        final double lineWeight = actual * pointWeight;
        final boolean overmax = lineWeight + runeWeight > maxJet * pointWeight;

        if (overmax && lineWeight + runeWeight > MAX_WEIGHT) {
            return new SmithmagicChance(0, 0, 100);
        }

        // Bonus applied on the small runes, when the line is near its maximum
        final double ratio = maxJet != 0 ? actual * 100.0 / maxJet : 0;
        final double smallRuneState = runeWeight <= 3 ? smallRuneState(ratio, pointWeight) : 0;

        if (jet == null) {
            return exotic(runeWeight, lineWeight, exoticWeight(jets, item), smallRuneState > 0 && pointWeight == 1);
        }

        final double itemState = itemState(jets, item);

        if (overmax) {
            return overmax(smallRuneState, itemState);
        }

        return normal(jet, actual + rune.bonus(), smallRuneState, itemState);
    }

    /**
     * The line exists on the item template, and its value stays under the maximum of the jet
     *
     * @param jet The jet of the line on the template
     * @param value The value of the line after the rune
     * @param smallRuneState The state bonus of the small runes, or 0
     * @param itemState The state of the item
     */
    private static SmithmagicChance normal(Jet jet, int value, double smallRuneState, double itemState) {
        double lineState = jet.max() - jet.min() <= 0 ? 0 : (value - jet.min()) * 100.0 / (jet.max() - jet.min());

        lineState = Math.max(lineState, 60);

        if (smallRuneState > 0) {
            lineState = smallRuneState;
        }

        final double successLine = lineState >= 52 ? 47 * lineState / 100 : lineState / 4;
        final double successItem = itemState >= 50 ? 50 * itemState / 100 : itemState;
        final SmithmagicChance chance = distribute(successLine + successItem);

        if (chance.critical < 15) {
            return new SmithmagicChance(15, 50, 35);
        }

        return chance;
    }

    /**
     * The value of the line exceeds the maximum of the jet
     *
     * @param smallRuneState The state bonus of the small runes, or 0
     * @param itemState The state of the item
     */
    private static SmithmagicChance overmax(double smallRuneState, double itemState) {
        final double successLine = 60 * (smallRuneState > 0 ? smallRuneState : 100) / 100;
        final double successItem = itemState >= 50 ? 54 * itemState / 100 : itemState;
        final SmithmagicChance chance = distribute(successLine + successItem);

        if (chance.critical > 25) {
            return new SmithmagicChance(25, 25, 50);
        }

        if (chance.critical <= 1) {
            return new SmithmagicChance(1, 22, 77);
        }

        return chance;
    }

    /**
     * The line does not exist on the item template
     *
     * @param runeWeight The weight of the rune
     * @param lineWeight The current weight of the line
     * @param exoticWeight The weight of all the exotic lines of the item
     * @param nearMaximum The rune is a small rune, and the line is near its maximum
     */
    private static SmithmagicChance exotic(double runeWeight, double lineWeight, double exoticWeight, boolean nearMaximum) {
        if (exoticWeight >= MAX_WEIGHT + 1) {
            return new SmithmagicChance(0, 0, 100);
        }

        if (runeWeight > 50) {
            return new SmithmagicChance(1, 0, 99);
        }

        final double lineState = nearMaximum ? 150 : 100;
        final double itemState = Math.ceil(15 + lineWeight + runeWeight * 3);

        return distribute(40 * lineState / 100 + 54 * itemState / 100);
    }

    /**
     * Get the state of the item : its current weight compared to the weight range of the template, in percent
     * The state cannot be lower than 15
     */
    private static double itemState(Map<SmithmagicCharacteristic, Jet> jets, SmithmagicEffects item) {
        double minWeight = 0;
        double maxWeight = 0;
        double weight = 0;

        for (Map.Entry<SmithmagicCharacteristic, Jet> entry : jets.entrySet()) {
            minWeight += entry.getValue().min() * entry.getKey().weight();
            maxWeight += entry.getValue().max() * entry.getKey().weight();
        }

        for (Map.Entry<SmithmagicCharacteristic, Integer> line : item.lines().entrySet()) {
            weight += line.getValue() * line.getKey().weight();
        }

        final double state = maxWeight - minWeight <= 0 ? 0 : Math.ceil((weight - minWeight) * 100 / (maxWeight - minWeight));

        return Math.max(state, 15);
    }

    /**
     * Get the weight of the positive lines which do not exist on the item template
     */
    private static double exoticWeight(Map<SmithmagicCharacteristic, Jet> jets, SmithmagicEffects item) {
        double weight = 0;

        for (Map.Entry<SmithmagicCharacteristic, Integer> line : item.lines().entrySet()) {
            if (!jets.containsKey(line.getKey()) && line.getValue() > 0) {
                weight += line.getValue() * line.getKey().weight();
            }
        }

        return weight;
    }

    private static double smallRuneState(double ratio, double pointWeight) {
        if (pointWeight == 1 && ratio > 80) {
            return 300;
        }

        if (pointWeight == 3 && ratio > 85) {
            return 200;
        }

        if (pointWeight == 1 && ratio > 65) {
            return 150;
        }

        return 0;
    }

    /**
     * Compute the chances from the success factors of the line and the item
     */
    @SuppressWarnings("argument") // The chances are bounded between 0 and 100
    private static SmithmagicChance distribute(double success) {
        final int critical = (int) Math.max(Math.ceil(100 - success - LEVEL_FACTOR), 0);
        final int neutral;

        if (critical > 50) {
            neutral = 100 - critical;
        } else if (critical < 25) {
            neutral = critical + 10;
        } else {
            neutral = 50;
        }

        return new SmithmagicChance(critical, neutral, Math.max(100 - critical - neutral, 0));
    }

    /**
     * Get the jets of the template, by line
     * The jet contains the minimal and maximal signed values
     */
    static Map<SmithmagicCharacteristic, Jet> jets(ItemTemplate template) {
        final Map<SmithmagicCharacteristic, Jet> jets = new EnumMap<>(SmithmagicCharacteristic.class);

        for (ItemTemplateEffectEntry effect : template.effects()) {
            final SmithmagicCharacteristic characteristic = SmithmagicCharacteristic.byEffect(effect.effect());

            if (characteristic == null) {
                continue;
            }

            final int sign = characteristic.sign(effect.effect());
            final int min = sign * effect.min();
            final int max = sign * Math.max(effect.max(), effect.min());

            jets.put(characteristic, new Jet(Math.min(min, max), Math.max(min, max)));
        }

        return jets;
    }

    /**
     * Range of values of a characteristic line on the item template
     */
    static final class Jet {
        private final int min;
        private final int max;

        Jet(int min, int max) {
            this.min = min;
            this.max = max;
        }

        /**
         * The minimal signed value
         */
        int min() {
            return min;
        }

        /**
         * The maximal signed value
         */
        int max() {
            return max;
        }
    }
}
