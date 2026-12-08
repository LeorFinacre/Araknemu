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

package fr.quatrevieux.araknemu.game.player.pet;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.world.entity.item.PetTemplate;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Foods of a pet, and the characteristic given by each food
 */
public final class PetDiet {
    private final Map<Integer, Effect> foods = new HashMap<>();
    private final Map<Effect, Map<Integer, Integer>> souls = new EnumMap<>(Effect.class);

    /**
     * Parse the foods of the pet template
     *
     * @see PetTemplate#foods() for the format
     */
    public PetDiet(PetTemplate template) {
        for (String part : template.foods().split(";")) {
            final int separator = part.indexOf('|');

            if (separator <= 0) {
                continue;
            }

            try {
                final Effect effect = Effect.byId(Integer.parseInt(part.substring(0, separator).trim(), 16));

                for (String food : part.substring(separator + 1).replace('|', '#').split("#")) {
                    parseFood(template.foodType(), effect, food.trim());
                }
            } catch (NumberFormatException | NoSuchElementException e) {
                // Ignore invalid foods
            }
        }
    }

    /**
     * Get the characteristic given by the food
     *
     * @param foodId The item template id, or the item type id, according to the food type of the pet
     *
     * @return The characteristic effect, or null if the pet do not eat this food
     */
    public @Nullable Effect characteristic(int foodId) {
        return foods.get(foodId);
    }

    /**
     * Souls eaten by the pet, by characteristic
     * The value is the number of monsters to kill, indexed by the monster id
     */
    public Map<Effect, Map<Integer, Integer>> souls() {
        return Collections.unmodifiableMap(souls);
    }

    private void parseFood(PetTemplate.FoodType type, Effect effect, String food) {
        if (food.isEmpty()) {
            return;
        }

        if (type != PetTemplate.FoodType.SOULS) {
            foods.put(Integer.parseInt(food), effect);
            return;
        }

        final String[] monster = food.split(",", 2);
        final int count = monster.length > 1 ? Integer.parseInt(monster[1]) : 1;

        if (count > 0) {
            souls.computeIfAbsent(effect, key -> new LinkedHashMap<>()).put(Integer.parseInt(monster[0]), count);
        }
    }
}
