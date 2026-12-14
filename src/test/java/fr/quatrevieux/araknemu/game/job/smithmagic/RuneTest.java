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

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RuneTest {
    @Test
    void fromTemplate() {
        Rune rune = Rune.fromTemplate(new ItemTemplate(1554, 78, "Rune Ra Vi", 30, Arrays.asList(new ItemTemplateEffectEntry(Effect.ADD_VITALITY, 30, 0, 0, "0d0+30")), 1, "", 0, "", 1));

        assertEquals(1554, rune.templateId());
        assertEquals(SmithmagicCharacteristic.VITALITY, rune.characteristic());
        assertEquals(30, rune.bonus());
        assertEquals(7.5, rune.weight());
    }

    @Test
    void fromTemplateInvalid() {
        // Not a rune
        assertNull(Rune.fromTemplate(new ItemTemplate(39, 1, "Amulette", 1, Arrays.asList(new ItemTemplateEffectEntry(Effect.ADD_INTELLIGENCE, 2, 0, 0, "0d0+2")), 1, "", 0, "", 1)));

        // Without effect
        assertNull(Rune.fromTemplate(new ItemTemplate(10057, 78, "Rune de chasse", 10, new ArrayList<>(), 1, "", 0, "", 1)));

        // Negative effect
        assertNull(Rune.fromTemplate(new ItemTemplate(1, 78, "Rune", 10, Arrays.asList(new ItemTemplateEffectEntry(Effect.SUB_STRENGTH, 1, 0, 0, "0d0+1")), 1, "", 0, "", 1)));

        // Not a smithmagic characteristic
        assertNull(Rune.fromTemplate(new ItemTemplate(1, 78, "Rune", 10, Arrays.asList(new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_FIRE, 1, 2, 0, "1d2+0")), 1, "", 0, "", 1)));
    }
}
