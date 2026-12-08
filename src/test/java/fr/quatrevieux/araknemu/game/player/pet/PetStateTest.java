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
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetStateTest {
    @Test
    void empty() {
        PetState state = new PetState(Collections.emptyList());

        assertEquals(0, state.life());
        assertEquals(0, state.corpulence());
        assertEquals(0, state.meals());
        assertEquals(0, state.lastMeal());
        assertNull(state.lastMealDate());
        assertTrue(state.characteristics().isEmpty());
        assertTrue(state.souls().isEmpty());
        assertEquals(0, state.weight());
    }

    @Test
    void parseAndSerialize() {
        PetState state = new PetState(Arrays.asList(
            new ItemTemplateEffectEntry(Effect.ADD_CHANCE, 12, 0, 0, "0d0+12"),
            new ItemTemplateEffectEntry(Effect.PET_LIFE, 0, 0, 7, ""),
            new ItemTemplateEffectEntry(Effect.PET_CORPULENCE, 2, 0, 7, ""),
            new ItemTemplateEffectEntry(Effect.PET_LAST_MEAL, 1, 0, 284, ""),
            new ItemTemplateEffectEntry(Effect.PET_LAST_MEAL_DATE, 2026, 1107, 1435, ""),
            new ItemTemplateEffectEntry(Effect.PET_SOUL, 31, 0, 5, "")
        ));

        assertEquals(7, state.life());
        assertEquals(-2, state.corpulence());
        assertEquals(1, state.meals());
        assertEquals(284, state.lastMeal());
        assertEquals(LocalDateTime.of(2026, 12, 7, 14, 35), state.lastMealDate());
        assertEquals(12, state.characteristics().get(Effect.ADD_CHANCE));
        assertEquals(5, state.souls().get(31));

        List<ItemTemplateEffectEntry> effects = state.toEffects();

        assertEquals(6, effects.size());
        assertEquals(Effect.ADD_CHANCE, effects.get(0).effect());
        assertEquals(12, effects.get(0).min());
        assertEquals("0d0+12", effects.get(0).text());
        assertEquals(7, effects.get(1).special());
        assertEquals(2, effects.get(2).min());
        assertEquals(0, effects.get(2).max());
        assertEquals(PetState.CORPULENCE_DISPLAY, effects.get(2).special());
        assertEquals(284, effects.get(3).special());
        assertEquals(2026, effects.get(4).min());
        assertEquals(1107, effects.get(4).max());
        assertEquals(1435, effects.get(4).special());
        assertEquals(31, effects.get(5).min());
        assertEquals(5, effects.get(5).special());

        PetState copy = new PetState(effects);

        assertEquals(-2, copy.corpulence());
        assertEquals(LocalDateTime.of(2026, 12, 7, 14, 35), copy.lastMealDate());
    }

    @Test
    void obeseCorpulence() {
        PetState state = new PetState(Collections.emptyList());
        state.setCorpulence(3);

        ItemTemplateEffectEntry corpulence = state.toEffects().get(1);

        assertEquals(Effect.PET_CORPULENCE, corpulence.effect());
        assertEquals(3, corpulence.min());
        assertEquals(PetState.CORPULENCE_DISPLAY, corpulence.max());
        assertEquals(0, corpulence.special());
        assertEquals(3, new PetState(state.toEffects()).corpulence());
    }

    @Test
    void invalidDate() {
        PetState state = new PetState(Collections.singletonList(new ItemTemplateEffectEntry(Effect.PET_LAST_MEAL_DATE, 2026, 1599, 0, "")));

        assertNull(state.lastMealDate());
    }

    @Test
    void weight() {
        PetState state = new PetState(Collections.emptyList());

        state.characteristics().put(Effect.ADD_STRENGTH, 10);
        state.characteristics().put(Effect.ADD_WISDOM, 2);
        state.characteristics().put(Effect.ADD_DAMAGE_PERCENT, 3);
        state.characteristics().put(Effect.ADD_REDUCE_DAMAGE_PERCENT_FIRE, 1);
        state.characteristics().put(Effect.ADD_DAMAGE, 1);
        state.characteristics().put(Effect.ADD_HEAL_POINTS, 1);

        assertEquals(10 + 6 + 6 + 4 + 8 + 8, state.weight());
    }

    @Test
    void lifeCannotBeNegative() {
        PetState state = new PetState(Collections.emptyList());
        state.setLife(-5);

        assertEquals(0, state.life());
    }
}
