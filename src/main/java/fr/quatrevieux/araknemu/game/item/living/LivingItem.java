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

package fr.quatrevieux.araknemu.game.item.living;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * State of a living item (Obvijevan), alone or associated to a host item
 *
 * The state is stored into the effects of the item, as third parameter (read by the client) :
 * - {@link Effect#LIVING_ITEM_TEMPLATE} : the template of the living item, only on the host item
 * - {@link Effect#LIVING_ITEM_MOOD} : 0 lean, 1 satisfied, 2 fat
 * - {@link Effect#LIVING_ITEM_SKIN} : the chosen skin, from 1 to the level
 * - {@link Effect#LIVING_ITEM_TYPE} : the item type of the hosts and of the food
 * - {@link Effect#LIVING_ITEM_EXPERIENCE} : the experience, which gives the level (from 1 to 20)
 * - {@link Effect#PET_LAST_MEAL_DATE} : the date of the last meal
 *
 * This class is immutable : the modifications return a new instance
 */
public final class LivingItem {
    /**
     * The item type of the living items
     */
    public static final int ITEM_TYPE = 113;

    public static final int MOOD_LEAN = 0;
    public static final int MOOD_SATISFIED = 1;
    public static final int MOOD_FAT = 2;

    /**
     * Minimal delay between two meals : a meal given before makes the living item fat
     */
    public static final Duration MEAL_INTERVAL = Duration.ofHours(12);

    /**
     * The living item becomes lean after this delay without meal
     */
    public static final Duration STARVATION_DELAY = Duration.ofDays(3);

    /**
     * Minimal experience of each level, the same as the client (Item.LEVEL_STEP)
     */
    private static final int[] LEVEL_STEPS = {0, 10, 21, 33, 46, 60, 75, 91, 108, 126, 145, 165, 186, 208, 231, 255, 280, 306, 333, 361};

    /**
     * The item type liked by each living item template, when the template does not give it
     */
    private static final Map<Integer, Integer> TYPES_BY_TEMPLATE = new HashMap<>();

    private static final Set<Effect> EFFECTS = EnumSet.of(
        Effect.LIVING_ITEM_TEMPLATE,
        Effect.LIVING_ITEM_MOOD,
        Effect.LIVING_ITEM_SKIN,
        Effect.LIVING_ITEM_TYPE,
        Effect.LIVING_ITEM_EXPERIENCE,
        Effect.PET_LAST_MEAL_DATE
    );

    static {
        TYPES_BY_TEMPLATE.put(9233, 17); // Cape Obvijevan
        TYPES_BY_TEMPLATE.put(9234, 16); // Chapeau Obvijevan
        TYPES_BY_TEMPLATE.put(9255, 1); // Amulette Obvijevan
        TYPES_BY_TEMPLATE.put(9256, 9); // Anneau Obvijevan
    }

    private final int template;
    private final @NonNegative int mood;
    private final @Positive int skin;
    private final int type;
    private final @NonNegative int experience;
    private final @Nullable LocalDateTime lastMeal;

    private LivingItem(int template, @NonNegative int mood, @Positive int skin, int type, @NonNegative int experience, @Nullable LocalDateTime lastMeal) {
        this.template = template;
        this.mood = mood;
        this.skin = skin;
        this.type = type;
        this.experience = experience;
        this.lastMeal = lastMeal;
    }

    /**
     * The template of the living item
     * Zero if the living item is not associated (the template is the item itself)
     */
    public int template() {
        return template;
    }

    /**
     * The stored mood
     *
     * @see #moodAt(LocalDateTime) For the mood at the current time
     */
    public @NonNegative int mood() {
        return mood;
    }

    public @Positive int skin() {
        return skin;
    }

    /**
     * The item type of the hosts and of the food
     */
    public int type() {
        return type;
    }

    public @NonNegative int experience() {
        return experience;
    }

    public @Nullable LocalDateTime lastMeal() {
        return lastMeal;
    }

    /**
     * The level, from 1 to 20, given by the experience
     */
    public @Positive int level() {
        int level = 1;

        while (level < LEVEL_STEPS.length && experience >= LEVEL_STEPS[level]) {
            ++level;
        }

        return level;
    }

    /**
     * Compute the mood at the given time :
     * the living item becomes lean after 3 days without meal, and is no longer fat 12 hours after its last meal
     */
    public @NonNegative int moodAt(LocalDateTime now) {
        final LocalDateTime lastMeal = this.lastMeal;

        if (lastMeal == null) {
            return mood;
        }

        final Duration fasting = Duration.between(lastMeal, now);

        if (fasting.compareTo(STARVATION_DELAY) >= 0) {
            return MOOD_LEAN;
        }

        if (mood == MOOD_FAT && fasting.compareTo(MEAL_INTERVAL) >= 0) {
            return MOOD_SATISFIED;
        }

        return mood;
    }

    /**
     * Check if the living item accepts a meal : a fat living item refuses to eat for 12 hours after its last meal
     */
    public boolean acceptsMealAt(LocalDateTime now) {
        return moodAt(now) != MOOD_FAT || !ateRecently(now);
    }

    /**
     * Give a meal to the living item
     * A meal given less than 12 hours after the previous one makes the living item fat
     *
     * @param foodLevel The level of the eaten item : the gained experience is the half of it (at least 1)
     * @param now The time of the meal
     */
    public LivingItem feed(int foodLevel, LocalDateTime now) {
        final int newExperience = nonNegative(Math.min(LEVEL_STEPS[LEVEL_STEPS.length - 1], experience + Math.max(1, foodLevel / 2)));

        return new LivingItem(template, ateRecently(now) ? MOOD_FAT : MOOD_SATISFIED, skin, type, newExperience, now);
    }

    /**
     * Change the skin
     *
     * @throws IllegalArgumentException When the skin is not unlocked by the level
     */
    public LivingItem withSkin(int skin) {
        if (skin < 1 || skin > level()) {
            throw new IllegalArgumentException("The skin " + skin + " is not available");
        }

        return new LivingItem(template, mood, skin, type, experience, lastMeal);
    }

    /**
     * Update the stored mood to the mood at the given time
     */
    public LivingItem withMoodAt(LocalDateTime now) {
        return new LivingItem(template, moodAt(now), skin, type, experience, lastMeal);
    }

    /**
     * Associate the living item to a host
     *
     * @param template The template of the living item
     */
    public LivingItem associated(int template) {
        return new LivingItem(template, mood, skin, type, experience, lastMeal);
    }

    /**
     * Get the effects storing the state
     * The template effect is only added on an associated living item
     */
    public List<ItemTemplateEffectEntry> effects() {
        final List<ItemTemplateEffectEntry> effects = new ArrayList<>();

        if (template > 0) {
            effects.add(new ItemTemplateEffectEntry(Effect.LIVING_ITEM_TEMPLATE, 0, 0, template, ""));
        }

        effects.add(new ItemTemplateEffectEntry(Effect.LIVING_ITEM_MOOD, 0, 0, mood, ""));
        effects.add(new ItemTemplateEffectEntry(Effect.LIVING_ITEM_SKIN, 0, 0, skin, ""));
        effects.add(new ItemTemplateEffectEntry(Effect.LIVING_ITEM_TYPE, 0, 0, Math.max(type, 0), ""));
        effects.add(new ItemTemplateEffectEntry(Effect.LIVING_ITEM_EXPERIENCE, 0, 0, experience, ""));

        final LocalDateTime lastMeal = this.lastMeal;

        if (lastMeal != null) {
            effects.add(new ItemTemplateEffectEntry(
                Effect.PET_LAST_MEAL_DATE,
                nonNegative(lastMeal.getYear()),
                nonNegative((lastMeal.getMonthValue() - 1) * 100 + lastMeal.getDayOfMonth()),
                nonNegative(lastMeal.getHour() * 100 + lastMeal.getMinute()),
                ""
            ));
        }

        return effects;
    }

    /**
     * Get the effects of an item, with the effects of the living item replaced by the given ones
     *
     * @param itemEffects The effects of the item
     * @param living The new living item, or null to remove the living item
     */
    public static List<ItemTemplateEffectEntry> replace(List<ItemTemplateEffectEntry> itemEffects, @Nullable LivingItem living) {
        final List<ItemTemplateEffectEntry> effects = itemEffects.stream()
            .filter(effect -> !EFFECTS.contains(effect.effect()))
            .collect(Collectors.toList())
        ;

        if (living != null) {
            effects.addAll(living.effects());
        }

        return effects;
    }

    /**
     * Parse the living item from the effects of an item
     * The living item is present if the item is an Obvijevan, or if an Obvijevan is associated to it
     *
     * @param templateId The template of the item
     * @param itemType The type of the item
     * @param effects The effects of the item
     */
    public static Optional<LivingItem> parse(int templateId, int itemType, List<ItemTemplateEffectEntry> effects) {
        final Map<Effect, ItemTemplateEffectEntry> byEffect = new EnumMap<>(Effect.class);

        for (ItemTemplateEffectEntry effect : effects) {
            if (EFFECTS.contains(effect.effect())) {
                byEffect.put(effect.effect(), effect);
            }
        }

        final int template = special(byEffect, Effect.LIVING_ITEM_TEMPLATE, 0);

        if (itemType != ITEM_TYPE && template == 0) {
            return Optional.empty();
        }

        // The type is fixed by the template of the living item : the data of the templates may be wrong
        final int type = TYPES_BY_TEMPLATE.getOrDefault(template > 0 ? template : templateId, special(byEffect, Effect.LIVING_ITEM_TYPE, 0));
        final ItemTemplateEffectEntry lastMeal = byEffect.get(Effect.PET_LAST_MEAL_DATE);

        return Optional.of(new LivingItem(
            template,
            Math.min(special(byEffect, Effect.LIVING_ITEM_MOOD, MOOD_SATISFIED), MOOD_FAT),
            Math.max(special(byEffect, Effect.LIVING_ITEM_SKIN, 1), 1),
            type,
            special(byEffect, Effect.LIVING_ITEM_EXPERIENCE, 0),
            lastMeal == null ? null : parseDate(lastMeal)
        ));
    }

    /**
     * Get the template of the living item which likes the given item type
     */
    public static Optional<Integer> templateByType(int itemType) {
        return TYPES_BY_TEMPLATE.entrySet().stream()
            .filter(entry -> entry.getValue() == itemType)
            .map(Map.Entry::getKey)
            .findFirst()
        ;
    }

    /**
     * The effects storing the state of a living item
     */
    public static Set<Effect> livingEffects() {
        return Collections.unmodifiableSet(EFFECTS);
    }

    private boolean ateRecently(LocalDateTime now) {
        final LocalDateTime lastMeal = this.lastMeal;

        return lastMeal != null && Duration.between(lastMeal, now).compareTo(MEAL_INTERVAL) < 0;
    }

    private static @NonNegative int special(Map<Effect, ItemTemplateEffectEntry> effects, Effect effect, @NonNegative int defaultValue) {
        final ItemTemplateEffectEntry entry = effects.get(effect);

        return entry == null ? defaultValue : entry.special();
    }

    private static @NonNegative int nonNegative(int value) {
        return Math.max(value, 0);
    }

    private static @Nullable LocalDateTime parseDate(ItemTemplateEffectEntry effect) {
        try {
            return LocalDateTime.of(effect.min(), effect.max() / 100 + 1, effect.max() % 100, effect.special() / 100, effect.special() % 100);
        } catch (DateTimeException e) {
            return null;
        }
    }
}
