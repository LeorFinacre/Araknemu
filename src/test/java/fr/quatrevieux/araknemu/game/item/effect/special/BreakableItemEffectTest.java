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

package fr.quatrevieux.araknemu.game.item.effect.special;

import fr.quatrevieux.araknemu.game.item.effect.TestItemEffectTemplates;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.item.effect.mapping.EffectToSpecialMapping;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BreakableItemEffectTest {
    @Test
    void createFromTemplateShouldSetMaxDurability() {
        SpecialEffect effect = new BreakableItemEffect().create(new ItemTemplateEffectEntry(Effect.BREAKABLE_ITEM_POINTS, 10, 0, 0, "0d0+10"), false);

        assertEquals(Effect.BREAKABLE_ITEM_POINTS, effect.effect());
        assertArrayEquals(new int[] {10, 10, 10}, effect.arguments());
        assertEquals("0d0+10", effect.text());
        assertEquals(10, BreakableItemEffect.durability(effect));
    }

    @Test
    void createFromMalformedTemplate() {
        assertArrayEquals(new int[] {1, 1, 1}, new BreakableItemEffect().create(new ItemTemplateEffectEntry(Effect.BREAKABLE_ITEM_POINTS, 1, 0, 1, "0d0+1"), false).arguments());
        assertArrayEquals(new int[] {1, 1, 1}, new BreakableItemEffect().create(new ItemTemplateEffectEntry(Effect.BREAKABLE_ITEM_POINTS, 0, 1, 1, "1d2+-1"), false).arguments());
    }

    @Test
    void createFromSavedItemShouldKeepDurability() {
        SpecialEffect effect = new BreakableItemEffect().create(new ItemTemplateEffectEntry(Effect.BREAKABLE_ITEM_POINTS, 10, 4, 10, "0d0+10"), false);

        assertArrayEquals(new int[] {10, 4, 10}, effect.arguments());
        assertEquals(4, BreakableItemEffect.durability(effect));
    }

    @Test
    void withDurability() {
        SpecialEffect effect = new BreakableItemEffect().create(new ItemTemplateEffectEntry(Effect.BREAKABLE_ITEM_POINTS, 10, 0, 0, "0d0+10"), false);

        ItemTemplateEffectEntry entry = BreakableItemEffect.withDurability(effect, 9);

        assertEquals(Effect.BREAKABLE_ITEM_POINTS, entry.effect());
        assertEquals(10, entry.min());
        assertEquals(9, entry.max());
        assertEquals(10, entry.special());
        assertEquals("0d0+10", entry.text());
    }

    @Test
    void mapping() {
        SpecialEffect effect = new EffectToSpecialMapping(TestItemEffectTemplates.templates()).create(new ItemTemplateEffectEntry(Effect.BREAKABLE_ITEM_POINTS, 20, 0, 0, "0d0+20"), false);

        assertArrayEquals(new int[] {20, 20, 20}, effect.arguments());
    }
}
