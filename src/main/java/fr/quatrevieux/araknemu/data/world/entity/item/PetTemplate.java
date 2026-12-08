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

package fr.quatrevieux.araknemu.data.world.entity.item;

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Pet data, associated to a pet item template
 */
public final class PetTemplate {
    private final @NonNegative int id;
    private final @NonNegative int ghostTemplateId;
    private final FoodType foodType;
    private final @NonNegative int minMealInterval;
    private final @NonNegative int maxMealInterval;
    private final @NonNegative int capital;
    private final @NonNegative int gain;
    private final String foods;

    /**
     * @param id The pet item template id
     * @param ghostTemplateId The item template id given when the pet dies ("Fantôme de familier"), or 0 if the pet is simply lost
     * @param foodType How the pet gains its characteristics
     * @param minMealInterval Minimal time, in hours, between two meals. A meal given before makes the pet obese
     * @param maxMealInterval Maximal time, in hours, between two meals. After this time, the pet becomes lean and loses life points
     * @param capital Maximal weight of the characteristics given by the meals
     * @param gain Characteristic points given by a gain
     * @param foods The foods of the pet. Format: characteristic effect id in hexadecimal, followed by "|" and the food ids separated by "#".
     *              Each characteristic is separated by ";". For the soul eaters, the food ids are the monster ids followed by "," and the number of monsters to kill for a gain
     */
    public PetTemplate(@NonNegative int id, @NonNegative int ghostTemplateId, FoodType foodType, @NonNegative int minMealInterval, @NonNegative int maxMealInterval, @NonNegative int capital, @NonNegative int gain, String foods) {
        this.id = id;
        this.ghostTemplateId = ghostTemplateId;
        this.foodType = foodType;
        this.minMealInterval = minMealInterval;
        this.maxMealInterval = maxMealInterval;
        this.capital = capital;
        this.gain = gain;
        this.foods = foods;
    }

    /**
     * The pet item template id
     */
    public @NonNegative int id() {
        return id;
    }

    /**
     * The item template id of the ghost of the pet, given when the pet dies
     * The value 0 means that there is no ghost: the dead pet is removed
     */
    public @NonNegative int ghostTemplateId() {
        return ghostTemplateId;
    }

    /**
     * How the pet gains its characteristics
     */
    public FoodType foodType() {
        return foodType;
    }

    /**
     * Minimal time, in hours, between two meals
     */
    public @NonNegative int minMealInterval() {
        return minMealInterval;
    }

    /**
     * Maximal time, in hours, between two meals
     */
    public @NonNegative int maxMealInterval() {
        return maxMealInterval;
    }

    /**
     * Maximal weight of the characteristics given by the meals
     */
    public @NonNegative int capital() {
        return capital;
    }

    /**
     * Characteristic points given by a gain
     */
    public @NonNegative int gain() {
        return gain;
    }

    /**
     * The foods of the pet, by characteristic
     *
     * @see PetTemplate#PetTemplate(int, int, FoodType, int, int, int, int, String) for the format
     */
    public String foods() {
        return foods;
    }

    /**
     * How the pet gains its characteristics
     */
    public enum FoodType {
        /**
         * The pet is not fed: its characteristics are fixed
         */
        NONE,

        /**
         * The pet eats the souls of the monsters killed by its master
         */
        SOULS,

        /**
         * The pet eats some items (by item template id)
         */
        ITEMS,

        /**
         * The pet eats some item types (by item type id)
         */
        ITEM_TYPES;

        /**
         * Get the food type by its id (i.e. ordinal)
         *
         * @throws IllegalArgumentException When the id is invalid
         */
        public static FoodType byId(int id) {
            switch (id) {
                case 0:
                    return NONE;
                case 1:
                    return SOULS;
                case 2:
                    return ITEMS;
                case 3:
                    return ITEM_TYPES;
                default:
                    throw new IllegalArgumentException("Invalid pet food type " + id);
            }
        }
    }
}
