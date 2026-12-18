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
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SmithmagicChanceTest {
    /**
     * Strength 1 to 10, vitality 10 to 30, wisdom 1 to 5
     */
    static ItemTemplate amulet() {
        return new ItemTemplate(90010, 1, "Amulette", 50, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 1, 10, 0, "1d10+0"),
            new ItemTemplateEffectEntry(Effect.ADD_VITALITY, 10, 30, 0, "1d21+9"),
            new ItemTemplateEffectEntry(Effect.ADD_WISDOM, 1, 5, 0, "1d5+0")
        ), 1, "", 0, "", 1);
    }

    static SmithmagicEffects item(int strength, int vitality, int wisdom) {
        final List<ItemTemplateEffectEntry> effects = new ArrayList<>();

        effects.add(new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, strength, 0, 0, "0d0+" + strength));
        effects.add(new ItemTemplateEffectEntry(Effect.ADD_VITALITY, vitality, 0, 0, "0d0+" + vitality));
        effects.add(new ItemTemplateEffectEntry(Effect.ADD_WISDOM, wisdom, 0, 0, "0d0+" + wisdom));

        return new SmithmagicEffects(TestItemEffectTemplates.templates(), effects);
    }

    static Rune rune(SmithmagicCharacteristic characteristic, int bonus) {
        return new Rune(1, characteristic, bonus);
    }

    @Test
    void normal() {
        assertChance(18, 28, 54, SmithmagicChance.compute(amulet(), item(5, 20, 3), rune(SmithmagicCharacteristic.STRENGTH, 1)));
    }

    @Test
    void normalSmallRuneNearTheMaximum() {
        assertChance(15, 50, 35, SmithmagicChance.compute(amulet(), item(9, 20, 3), rune(SmithmagicCharacteristic.STRENGTH, 1)));
    }

    @Test
    void overmax() {
        assertChance(20, 30, 50, SmithmagicChance.compute(amulet(), item(1, 10, 1), rune(SmithmagicCharacteristic.STRENGTH, 10)));
    }

    @Test
    void overmaxNearTheMaximum() {
        assertChance(1, 22, 77, SmithmagicChance.compute(amulet(), item(10, 20, 3), rune(SmithmagicCharacteristic.STRENGTH, 1)));
    }

    @Test
    void overmaxAboveTheMaximalWeight() {
        assertChance(0, 0, 100, SmithmagicChance.compute(amulet(), item(10, 20, 3), rune(SmithmagicCharacteristic.STRENGTH, 91)));
    }

    @Test
    void exotic() {
        assertChance(46, 50, 4, SmithmagicChance.compute(amulet(), item(5, 20, 3), rune(SmithmagicCharacteristic.INTELLIGENCE, 1)));
    }

    @Test
    void exoticHeavyRune() {
        assertChance(1, 0, 99, SmithmagicChance.compute(amulet(), item(5, 20, 3), rune(SmithmagicCharacteristic.ACTION_POINTS, 1)));
    }

    @Test
    void exoticAboveTheMaximalWeight() {
        SmithmagicEffects item = item(5, 20, 3);
        item.set(SmithmagicCharacteristic.ACTION_POINTS, 1);

        assertChance(0, 0, 100, SmithmagicChance.compute(amulet(), item, rune(SmithmagicCharacteristic.ACTION_POINTS, 1)));
    }

    @Test
    void exoticWeightTooHigh() {
        SmithmagicEffects item = item(5, 20, 3);
        item.set(SmithmagicCharacteristic.MOVEMENT_POINTS, 1);
        item.set(SmithmagicCharacteristic.AGILITY, 11);

        assertChance(0, 0, 100, SmithmagicChance.compute(amulet(), item, rune(SmithmagicCharacteristic.INTELLIGENCE, 1)));
    }

    @Test
    void jets() {
        ItemTemplate template = new ItemTemplate(1, 1, "Amulette", 50, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 1, 10, 0, "1d10+0"),
            new ItemTemplateEffectEntry(Effect.SUB_WISDOM, 2, 5, 0, "1d4+1"),
            new ItemTemplateEffectEntry(Effect.ADD_ACTION_POINTS, 1, 0, 0, "0d0+1"),
            new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_NEUTRAL, 1, 5, 0, "1d5+0")
        ), 1, "", 0, "", 1);

        assertEquals(3, SmithmagicChance.jets(template).size());
        assertEquals(1, SmithmagicChance.jets(template).get(SmithmagicCharacteristic.STRENGTH).min());
        assertEquals(10, SmithmagicChance.jets(template).get(SmithmagicCharacteristic.STRENGTH).max());
        assertEquals(-5, SmithmagicChance.jets(template).get(SmithmagicCharacteristic.WISDOM).min());
        assertEquals(-2, SmithmagicChance.jets(template).get(SmithmagicCharacteristic.WISDOM).max());
        assertEquals(1, SmithmagicChance.jets(template).get(SmithmagicCharacteristic.ACTION_POINTS).min());
        assertEquals(1, SmithmagicChance.jets(template).get(SmithmagicCharacteristic.ACTION_POINTS).max());
    }

    private static void assertChance(int critical, int neutral, int failure, SmithmagicChance chance) {
        assertEquals(critical, chance.critical(), chance.toString());
        assertEquals(neutral, chance.neutral(), chance.toString());
        assertEquals(failure, chance.failure(), chance.toString());
    }
}
