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

import fr.quatrevieux.araknemu.game.item.effect.TestItemEffectTemplates;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SmithmagicEffectsTest {
    static void assertEffect(ItemTemplateEffectEntry expected, ItemTemplateEffectEntry actual) {
        assertEquals(expected.effect(), actual.effect());
        assertEquals(expected.min(), actual.min());
        assertEquals(expected.max(), actual.max());
        assertEquals(expected.special(), actual.special());
        assertEquals(expected.text(), actual.text());
    }

    private SmithmagicEffects effects() {
        return new SmithmagicEffects(TestItemEffectTemplates.templates(), Arrays.asList(
            new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_NEUTRAL, 10, 20, 0, "1d11+9"),
            new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 5, 0, 0, "0d0+5"),
            new ItemTemplateEffectEntry(Effect.SUB_WISDOM, 3, 0, 0, "0d0+3"),
            new ItemTemplateEffectEntry(Effect.RECEIVED_DATE, 2026, 1114, 1200, "")
        ));
    }

    @Test
    void value() {
        SmithmagicEffects effects = effects();

        assertEquals(5, effects.value(SmithmagicCharacteristic.STRENGTH));
        assertEquals(-3, effects.value(SmithmagicCharacteristic.WISDOM));
        assertEquals(0, effects.value(SmithmagicCharacteristic.VITALITY));
    }

    @Test
    void lines() {
        Map<SmithmagicCharacteristic, Integer> expected = new LinkedHashMap<>();
        expected.put(SmithmagicCharacteristic.STRENGTH, 5);
        expected.put(SmithmagicCharacteristic.WISDOM, -3);

        assertEquals(expected, effects().lines());
    }

    @Test
    void setExistingLine() {
        SmithmagicEffects effects = effects();

        effects.set(SmithmagicCharacteristic.STRENGTH, 8);
        effects.set(SmithmagicCharacteristic.WISDOM, 2);

        List<ItemTemplateEffectEntry> list = effects.toList();

        assertEffect(new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 8, 0, 0, "0d0+8"), list.get(1));
        assertEffect(new ItemTemplateEffectEntry(Effect.ADD_WISDOM, 2, 0, 0, "0d0+2"), list.get(2));
        assertEquals(4, list.size());
    }

    @Test
    void setToNegativeValue() {
        SmithmagicEffects effects = effects();

        effects.set(SmithmagicCharacteristic.STRENGTH, -2);

        assertEffect(new ItemTemplateEffectEntry(Effect.SUB_STRENGTH, 2, 0, 0, "0d0+2"), effects.toList().get(1));
        assertEquals(-2, effects.value(SmithmagicCharacteristic.STRENGTH));
    }

    @Test
    void setNewLineIsAddedAfterTheCharacteristics() {
        SmithmagicEffects effects = effects();

        effects.set(SmithmagicCharacteristic.ACTION_POINTS, 1);

        List<ItemTemplateEffectEntry> list = effects.toList();

        assertEffect(new ItemTemplateEffectEntry(Effect.ADD_ACTION_POINTS, 1, 0, 0, "0d0+1"), list.get(3));
        assertEquals(Effect.RECEIVED_DATE, list.get(4).effect());
    }

    @Test
    void setZeroRemovesTheLine() {
        SmithmagicEffects effects = effects();

        effects.set(SmithmagicCharacteristic.WISDOM, 0);

        assertEquals(3, effects.toList().size());
        assertFalse(effects.lines().containsKey(SmithmagicCharacteristic.WISDOM));
    }

    @Test
    void setNegativeValueWithoutNegativeEffectRemovesTheLine() {
        SmithmagicEffects effects = effects();

        effects.set(SmithmagicCharacteristic.SUMMONS, 1);
        effects.set(SmithmagicCharacteristic.SUMMONS, -1);

        assertEquals(0, effects.value(SmithmagicCharacteristic.SUMMONS));
    }

    @Test
    void well() {
        SmithmagicEffects effects = effects();

        assertEquals(0, effects.well());

        effects.setWell(12);
        assertEquals(12, effects.well());
        assertEffect(new ItemTemplateEffectEntry(Effect.SMITHMAGIC_WELL, 12, 0, 0, ""), effects.toList().get(4));

        effects.setWell(3);
        assertEquals(3, effects.well());
        assertEquals(5, effects.toList().size());

        effects.setWell(0);
        assertEquals(0, effects.well());
        assertEquals(4, effects.toList().size());
    }

    @Test
    void sign() {
        SmithmagicEffects effects = effects();

        effects.sign("Bob");
        effects.sign("Robert");

        assertEffect(new ItemTemplateEffectEntry(Effect.MODIFIED_BY, 0, 0, 0, "Robert"), effects.toList().get(4));
        assertEquals(5, effects.toList().size());
    }

    @Test
    void changeElement() {
        SmithmagicEffects effects = effects();

        assertTrue(effects.hasNeutralDamage());

        effects.changeElement(Effect.INFLICT_DAMAGE_FIRE, 85);

        assertFalse(effects.hasNeutralDamage());
        assertEffect(new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_FIRE, 8, 17, 0, "1d10+7"), effects.toList().get(0));
    }

    @Test
    void changeElementShouldKeepAtLeastOneDamage() {
        SmithmagicEffects effects = new SmithmagicEffects(TestItemEffectTemplates.templates(), Arrays.asList(
            new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_NEUTRAL, 1, 1, 0, "0d0+1")
        ));

        effects.changeElement(Effect.INFLICT_DAMAGE_WATER, 50);

        assertEffect(new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_WATER, 1, 1, 0, "1d1+0"), effects.toList().get(0));
    }
}
