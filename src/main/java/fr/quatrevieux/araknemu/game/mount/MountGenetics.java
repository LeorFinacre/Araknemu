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

package fr.quatrevieux.araknemu.game.mount;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Genetics of the mounts : model, ancestors and capacities of the babies (StarLoco rules)
 */
public final class MountGenetics {
    /**
     * The capacity "reproductive" : more babies
     */
    public static final int REPRODUCTIVE_CAPACITY = 3;

    /**
     * Number of existing capacities
     */
    public static final int CAPACITIES_COUNT = 8;

    /**
     * The "Prune" model is considered as "Rousse" for the crossings
     */
    private static final int PRUNE_MODEL = 75;
    private static final int ANCESTORS_COUNT = 14;
    private static final int ROUSSE_MODEL = 10;

    /**
     * The wild models (captured mounts) are considered as their domestic model for the reproduction
     * "Amande Sauvage" gives "Amande", "Rousse Sauvage" gives "Rousse", and "Dorée Sauvage" gives "Dorée"
     */
    private static final Map<Integer, Integer> WILD_MODELS = Map.of(1, 20, 6, ROUSSE_MODEL, 74, 18);

    private static final Map<Long, Integer> CROSSINGS = new HashMap<>();
    private static final Map<Integer, Integer> GENERATIONS = new HashMap<>();

    static {
        cross(10, 18, 46);
        cross(10, 20, 38);
        cross(18, 20, 33);
        cross(33, 38, 17);
        cross(33, 46, 3);
        cross(10, 17, 62);
        cross(3, 10, 12);
        cross(17, 20, 36);
        cross(3, 20, 34);
        cross(17, 18, 44);
        cross(3, 18, 42);
        cross(3, 17, 51);
        cross(38, 51, 19);
        cross(46, 51, 22);
        cross(10, 19, 71);
        cross(10, 22, 70);
        cross(19, 20, 41);
        cross(20, 22, 40);
        cross(18, 19, 49);
        cross(18, 22, 48);
        cross(17, 19, 65);
        cross(17, 22, 64);
        cross(3, 19, 54);
        cross(3, 22, 53);
        cross(19, 22, 76);
        cross(53, 76, 15);
        cross(65, 76, 16);
        cross(10, 16, 11);
        cross(10, 15, 69);
        cross(16, 20, 37);
        cross(15, 20, 39);
        cross(16, 18, 45);
        cross(15, 18, 47);
        cross(16, 17, 61);
        cross(15, 17, 63);
        cross(3, 16, 9);
        cross(3, 15, 52);
        cross(16, 19, 68);
        cross(15, 19, 73);
        cross(16, 22, 67);
        cross(15, 22, 72);
        cross(15, 16, 66);
        cross(66, 68, 21);
        cross(66, 72, 23);
        cross(10, 21, 57);
        cross(20, 21, 35);
        cross(18, 21, 43);
        cross(3, 21, 50);
        cross(17, 21, 55);
        cross(16, 21, 56);
        cross(15, 21, 58);
        cross(21, 22, 59);
        cross(19, 21, 60);
        cross(20, 23, 77);
        cross(18, 23, 78);
        cross(3, 23, 79);
        cross(21, 23, 80);
        cross(17, 23, 82);
        cross(16, 23, 83);
        cross(10, 23, 84);
        cross(15, 23, 85);
        cross(22, 23, 86);
        cross(19, 23, 87);

        generation(1, 10, 18, 20);
        generation(2, 33, 38, 46);
        generation(3, 3, 17);
        generation(4, 12, 34, 36, 42, 44, 51, 62);
        generation(5, 19, 22);
        generation(6, 40, 41, 48, 49, 53, 54, 64, 65, 70, 71, 76);
        generation(7, 15, 16);
        generation(8, 9, 11, 37, 39, 45, 47, 52, 61, 63, 66, 67, 68, 69, 72, 73);
        generation(9, 21, 23);
        generation(10, 35, 43, 50, 55, 56, 57, 58, 59, 60, 77, 78, 79, 80, 82, 83, 84, 85, 86);
    }

    private final RandomUtil random;

    public MountGenetics(RandomUtil random) {
        this.random = random;
    }

    /**
     * Get the generation of the mount model, from 1 to 10
     */
    public static int generation(int modelId) {
        return GENERATIONS.getOrDefault(modelId, 1);
    }

    /**
     * Get the gestation duration of a mother, in hours
     */
    public static int gestationHours(int modelId) {
        return (36 + 12 * generation(modelId)) / 2;
    }

    /**
     * Compute the model of a baby
     * Each parent gives its model, or the model of one of its ancestors, then the two models are crossed
     */
    public int model(Mount mother, Mount father) {
        final int first = normalize(inherited(mother));
        final int second = normalize(inherited(father));
        final int min = Math.min(first, second);
        final int max = Math.max(first, second);

        if (min == max) {
            return min;
        }

        final Integer crossed = CROSSINGS.get(key(min, max));

        if (crossed == null) {
            final WeightedChoice choice = new WeightedChoice();

            ancestors(father, choice);
            ancestors(mother, choice);

            return choice.isEmpty() ? min : normalize(choice.get());
        }

        return random.of(Arrays.asList(min, max, crossed));
    }

    /**
     * Compute the ancestors of a baby : the parents, then the ancestors of the father and the mother, by generation
     */
    @SuppressWarnings("array.access.unsafe.high.constant") // split() always returns at least 14 elements
    public static String ancestors(Mount mother, Mount father) {
        final String[] fatherAncestors = split(father.ancestors());
        final String[] motherAncestors = split(mother.ancestors());

        return String.join(",",
            Integer.toString(father.modelId()),
            Integer.toString(mother.modelId()),
            fatherAncestors[0], fatherAncestors[1],
            motherAncestors[0], motherAncestors[1],
            fatherAncestors[2], fatherAncestors[3], fatherAncestors[4], fatherAncestors[5],
            motherAncestors[2], motherAncestors[3], motherAncestors[4], motherAncestors[5]
        );
    }

    /**
     * Compute the capacities of a baby
     * A new random capacity can appear, and a capacity of a parent can be inherited
     */
    public String capacities(Mount mother, Mount father) {
        final List<Integer> capacities = new ArrayList<>();

        if (random.rand(0, 20) == 0) {
            capacities.add(random.rand(1, CAPACITIES_COUNT));
        }

        final List<Integer> parent = capacities(random.bool() ? father : mother);

        if (!parent.isEmpty() && random.rand(0, 10) == 0) {
            final int capacity = random.of(parent);

            if (!capacities.contains(capacity)) {
                capacities.add(capacity);
            }
        }

        return capacities.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    /**
     * Compute the number of babies
     * The "reproductive" capacity of a parent gives more babies, and twice more if both parents have it
     */
    public @NonNegative int babies(Mount mother, Mount father) {
        final boolean motherReproductive = capacities(mother).contains(REPRODUCTIVE_CAPACITY);
        final boolean reproductive = motherReproductive || capacities(father).contains(REPRODUCTIVE_CAPACITY);
        final int value = random.rand(0, 16);
        int babies = reproductive ? 2 : 1;

        if (value >= 5 && value <= 10) {
            babies = reproductive ? 3 : 2;
        } else if (value < 1) {
            babies = reproductive ? 4 : 3;
        }

        if (motherReproductive && capacities(father).contains(REPRODUCTIVE_CAPACITY)) {
            babies *= 2;
        }

        return babies;
    }

    /**
     * Parse the capacities of a mount
     */
    public static List<Integer> capacities(Mount mount) {
        return Arrays.stream(mount.capacities().split(","))
            .filter(capacity -> !capacity.isEmpty())
            .map(Integer::parseInt)
            .collect(Collectors.toList())
        ;
    }

    /**
     * Choose the model given by a parent : its model or the model of one of its ancestors
     */
    private int inherited(Mount parent) {
        final WeightedChoice choice = new WeightedChoice();

        ancestors(parent, choice);
        choice.add(choice.isEmpty() ? 100 : 33, parent.modelId());

        return choice.get();
    }

    /**
     * Add the ancestors to the choice : the parents have more weight than the grand parents
     */
    private static void ancestors(Mount mount, WeightedChoice choice) {
        final String[] ancestors = split(mount.ancestors());

        for (int i = 0; i < ancestors.length; ++i) {
            if (ancestors[i].isEmpty() || "?".equals(ancestors[i])) {
                continue;
            }

            final int weight;

            if (i < 2) {
                weight = 25;
            } else if (i < 6) {
                weight = 10;
            } else {
                weight = 1;
            }

            choice.add(weight, Integer.parseInt(ancestors[i]));
        }
    }

    /**
     * Split the ancestors, with at least 14 elements
     */
    private static String[] split(String ancestors) {
        final String[] parts = ancestors.split(",", -1);

        if (parts.length >= ANCESTORS_COUNT) {
            return parts;
        }

        final String[] padded = new String[ANCESTORS_COUNT];

        Arrays.fill(padded, "");
        System.arraycopy(parts, 0, padded, 0, parts.length);

        return padded;
    }

    private static int normalize(int modelId) {
        if (modelId == PRUNE_MODEL) {
            return ROUSSE_MODEL;
        }

        return WILD_MODELS.getOrDefault(modelId, modelId);
    }

    private static long key(int min, int max) {
        return ((long) min << 32) | max;
    }

    private static void cross(int min, int max, int model) {
        CROSSINGS.put(key(min, max), model);
    }

    private static void generation(int generation, int... models) {
        for (int model : models) {
            GENERATIONS.put(model, generation);
        }
    }

    /**
     * Random choice, with a weight for each value
     */
    private final class WeightedChoice {
        private final List<Integer> values = new ArrayList<>();
        private final List<Integer> weights = new ArrayList<>();
        private int total = 0;

        public void add(int weight, int value) {
            values.add(value);
            weights.add(weight);
            total += weight;
        }

        public boolean isEmpty() {
            return values.isEmpty();
        }

        public int get() {
            int value = random.rand(0, Asserter.castNonNegative(total - 1));

            for (int i = 0; i < values.size(); ++i) {
                value -= weights.get(i);

                if (value < 0) {
                    return values.get(i);
                }
            }

            return values.get(values.size() - 1);
        }
    }
}
