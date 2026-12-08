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
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mutable state of a pet, stored into the item effects
 */
public final class PetState {
    /**
     * Value of the second or third parameter of the corpulence effect, displayed as obese or lean by the client
     */
    public static final int CORPULENCE_DISPLAY = 7;

    private int life;
    private int corpulence;
    private int meals;
    private int lastMeal;
    private @Nullable LocalDateTime lastMealDate;
    private final Map<Effect, Integer> characteristics = new LinkedHashMap<>();
    private final Map<Integer, Integer> souls = new LinkedHashMap<>();

    /**
     * Parse the pet effects
     */
    public PetState(List<ItemTemplateEffectEntry> effects) {
        for (ItemTemplateEffectEntry effect : effects) {
            switch (effect.effect()) {
                case PET_LIFE:
                    life = effect.special();
                    break;

                case PET_CORPULENCE:
                    corpulence = effect.special() > 0 ? -effect.min() : effect.min();
                    break;

                case PET_LAST_MEAL:
                    meals = effect.min();
                    lastMeal = effect.special();
                    break;

                case PET_LAST_MEAL_DATE:
                    lastMealDate = parseDate(effect);
                    break;

                case PET_SOUL:
                    souls.merge(effect.min(), effect.special(), Integer::sum);
                    break;

                default:
                    characteristics.merge(effect.effect(), effect.min(), Integer::sum);
            }
        }
    }

    /**
     * Life points of the pet
     */
    public int life() {
        return life;
    }

    public void setLife(int life) {
        this.life = Math.max(life, 0);
    }

    /**
     * Corpulence of the pet: 0 when normal, positive when obese (meals given too early), negative when lean (forgotten meals)
     */
    public int corpulence() {
        return corpulence;
    }

    public void setCorpulence(int corpulence) {
        this.corpulence = corpulence;
    }

    /**
     * Number of good meals since the last characteristic gain
     */
    public int meals() {
        return meals;
    }

    public void setMeals(int meals) {
        this.meals = Math.max(meals, 0);
    }

    /**
     * The item template id of the last meal, or 0 if the pet has never eaten
     */
    public int lastMeal() {
        return lastMeal;
    }

    /**
     * Date of the last meal, or null if the pet has never eaten
     */
    public @Nullable LocalDateTime lastMealDate() {
        return lastMealDate;
    }

    /**
     * Define the last meal
     *
     * @param itemTemplateId The eaten item
     * @param date The meal date
     */
    public void setLastMeal(int itemTemplateId, LocalDateTime date) {
        this.lastMeal = itemTemplateId;
        this.lastMealDate = date;
    }

    /**
     * Change the date of the last meal, without changing the last eaten item
     */
    public void setLastMealDate(LocalDateTime date) {
        this.lastMealDate = date;
    }

    /**
     * Characteristics of the pet, with their value
     */
    public Map<Effect, Integer> characteristics() {
        return characteristics;
    }

    /**
     * Number of killed monsters, indexed by the monster id (for soul eaters)
     */
    public Map<Integer, Integer> souls() {
        return souls;
    }

    /**
     * Get the weight of the characteristics of the pet
     * Each characteristic point costs 1, excepted wisdom (3), damage percent (2), resistance percent (4), damage and heal (8)
     */
    public int weight() {
        int weight = 0;

        for (Map.Entry<Effect, Integer> characteristic : characteristics.entrySet()) {
            weight += cost(characteristic.getKey()) * characteristic.getValue();
        }

        return weight;
    }

    /**
     * Create the item effects of the pet
     */
    public List<ItemTemplateEffectEntry> toEffects() {
        final List<ItemTemplateEffectEntry> effects = new ArrayList<>();

        for (Map.Entry<Effect, Integer> characteristic : characteristics.entrySet()) {
            final int value = Math.max(characteristic.getValue(), 0);

            if (value > 0) {
                effects.add(new ItemTemplateEffectEntry(characteristic.getKey(), value, 0, 0, "0d0+" + value));
            }
        }

        effects.add(new ItemTemplateEffectEntry(Effect.PET_LIFE, 0, 0, nonNegative(life), ""));
        effects.add(new ItemTemplateEffectEntry(
            Effect.PET_CORPULENCE,
            nonNegative(Math.abs(corpulence)),
            corpulence > 0 ? CORPULENCE_DISPLAY : 0,
            corpulence < 0 ? CORPULENCE_DISPLAY : 0,
            ""
        ));

        final LocalDateTime lastMealDate = this.lastMealDate;

        if (lastMeal > 0) {
            effects.add(new ItemTemplateEffectEntry(Effect.PET_LAST_MEAL, nonNegative(meals), 0, nonNegative(lastMeal), ""));
        }

        if (lastMealDate != null) {
            effects.add(new ItemTemplateEffectEntry(
                Effect.PET_LAST_MEAL_DATE,
                nonNegative(lastMealDate.getYear()),
                nonNegative((lastMealDate.getMonthValue() - 1) * 100 + lastMealDate.getDayOfMonth()),
                nonNegative(lastMealDate.getHour() * 100 + lastMealDate.getMinute()),
                ""
            ));
        }

        for (Map.Entry<Integer, Integer> soul : souls.entrySet()) {
            effects.add(new ItemTemplateEffectEntry(Effect.PET_SOUL, nonNegative(soul.getKey()), 0, nonNegative(soul.getValue()), ""));
        }

        return effects;
    }

    /**
     * Get the weight of one point of the characteristic
     */
    public static int cost(Effect characteristic) {
        switch (characteristic) {
            case ADD_DAMAGE:
            case ADD_HEAL_POINTS:
                return 8;

            case ADD_REDUCE_DAMAGE_PERCENT_NEUTRAL:
            case ADD_REDUCE_DAMAGE_PERCENT_EARTH:
            case ADD_REDUCE_DAMAGE_PERCENT_FIRE:
            case ADD_REDUCE_DAMAGE_PERCENT_WATER:
            case ADD_REDUCE_DAMAGE_PERCENT_WIND:
                return 4;

            case ADD_WISDOM:
                return 3;

            case ADD_DAMAGE_PERCENT:
                return 2;

            default:
                return 1;
        }
    }

    private static @Nullable LocalDateTime parseDate(ItemTemplateEffectEntry effect) {
        try {
            return LocalDateTime.of(effect.min(), effect.max() / 100 + 1, effect.max() % 100, effect.special() / 100, effect.special() % 100);
        } catch (DateTimeException e) {
            return null;
        }
    }

    private static @NonNegative int nonNegative(int value) {
        return Math.max(value, 0);
    }
}
