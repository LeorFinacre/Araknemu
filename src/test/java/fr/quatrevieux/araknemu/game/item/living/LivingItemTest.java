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
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LivingItemTest {
    private final LocalDateTime now = LocalDateTime.of(2026, 12, 28, 18, 30);

    @Test
    void parseNotLiving() {
        assertFalse(LivingItem.parse(2411, 16, Collections.singletonList(new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 5, 0, 0, ""))).isPresent());
    }

    @Test
    void parseObvijevanTemplate() {
        // The data of the templates : values in the first parameter, wrong type
        LivingItem living = LivingItem.parse(9234, LivingItem.ITEM_TYPE, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_MOOD, 1, 0, 0, "0d0+1"),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_SKIN, 1, 0, 0, "0d0+1"),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_TYPE, 10, 0, 0, "0d0+10"),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_EXPERIENCE, 1, 0, 0, "0d0+1")
        )).get();

        assertEquals(0, living.template());
        assertEquals(16, living.type());
        assertEquals(1, living.skin());
        assertEquals(0, living.experience());
        assertEquals(1, living.level());
        assertNull(living.lastMeal());
    }

    @Test
    void parseAssociated() {
        LivingItem living = LivingItem.parse(2411, 16, associatedEffects()).get();

        assertEquals(9234, living.template());
        assertEquals(LivingItem.MOOD_FAT, living.mood());
        assertEquals(3, living.skin());
        assertEquals(16, living.type());
        assertEquals(40, living.experience());
        assertEquals(4, living.level());
        assertEquals(LocalDateTime.of(2026, 12, 28, 10, 15), living.lastMeal());
    }

    @Test
    void effectsAndReplace() {
        LivingItem living = LivingItem.parse(2411, 16, associatedEffects()).get();

        assertEquals(format(associatedEffects().subList(1, 7)), format(living.effects()));
        assertEquals(format(associatedEffects().subList(0, 1)), format(LivingItem.replace(associatedEffects(), null)));
        assertEquals(format(associatedEffects()), format(LivingItem.replace(associatedEffects(), living)));
    }

    @Test
    void levels() {
        assertEquals(1, withExperience(0).level());
        assertEquals(1, withExperience(9).level());
        assertEquals(2, withExperience(10).level());
        assertEquals(20, withExperience(361).level());
    }

    @Test
    void moodAt() {
        LivingItem living = LivingItem.parse(2411, 16, associatedEffects()).get(); // Fat, ate at 10:15

        assertEquals(LivingItem.MOOD_FAT, living.moodAt(now));
        assertEquals(LivingItem.MOOD_SATISFIED, living.moodAt(LocalDateTime.of(2026, 12, 28, 22, 15)));
        assertEquals(LivingItem.MOOD_LEAN, living.moodAt(LocalDateTime.of(2026, 12, 31, 10, 15)));
        assertEquals(LivingItem.MOOD_SATISFIED, living.withMoodAt(LocalDateTime.of(2026, 12, 29, 10, 15)).mood());
    }

    @Test
    void feed() {
        LivingItem living = withExperience(10);

        LivingItem fed = living.feed(50, now);

        assertEquals(35, fed.experience());
        assertEquals(LivingItem.MOOD_SATISFIED, fed.mood());
        assertEquals(now, fed.lastMeal());

        // Second meal in less than 12 hours : fat
        LivingItem fat = fed.feed(1, now.plusHours(2));

        assertEquals(36, fat.experience());
        assertEquals(LivingItem.MOOD_FAT, fat.mood());
        assertFalse(fat.acceptsMealAt(now.plusHours(3)));
        assertTrue(fat.acceptsMealAt(now.plusHours(15)));
        assertTrue(fed.acceptsMealAt(now.plusHours(1)));

        // The experience is capped
        assertEquals(361, withExperience(355).feed(200, now).experience());
    }

    @Test
    void withSkin() {
        LivingItem living = withExperience(21);

        assertEquals(3, living.withSkin(3).skin());
        assertThrows(IllegalArgumentException.class, () -> living.withSkin(4));
        assertThrows(IllegalArgumentException.class, () -> living.withSkin(0));
    }

    @Test
    void templateByType() {
        assertEquals(9233, LivingItem.templateByType(17).get());
        assertEquals(9234, LivingItem.templateByType(16).get());
        assertEquals(9255, LivingItem.templateByType(1).get());
        assertEquals(9256, LivingItem.templateByType(9).get());
        assertFalse(LivingItem.templateByType(10).isPresent());
    }

    private String format(List<ItemTemplateEffectEntry> effects) {
        StringBuilder sb = new StringBuilder();

        for (ItemTemplateEffectEntry effect : effects) {
            sb.append(effect.effect()).append(':').append(effect.min()).append(':').append(effect.max()).append(':').append(effect.special()).append(';');
        }

        return sb.toString();
    }

    private LivingItem withExperience(int experience) {
        return LivingItem.parse(9234, LivingItem.ITEM_TYPE, Collections.singletonList(
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_EXPERIENCE, 0, 0, experience, "")
        )).get();
    }

    private List<ItemTemplateEffectEntry> associatedEffects() {
        return Arrays.asList(
            new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 5, 0, 0, ""),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_TEMPLATE, 0, 0, 9234, ""),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_MOOD, 0, 0, 2, ""),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_SKIN, 0, 0, 3, ""),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_TYPE, 0, 0, 16, ""),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_EXPERIENCE, 0, 0, 40, ""),
            new ItemTemplateEffectEntry(Effect.PET_LAST_MEAL_DATE, 2026, 1128, 1015, "")
        );
    }
}
