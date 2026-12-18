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

package fr.quatrevieux.araknemu.game.item.effect;

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.constant.EffectType;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemEffectTemplate;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemEffectTemplatesTest {
    @Test
    void typeAndGet() {
        ItemEffectTemplate strength = new ItemEffectTemplate(118, EffectType.CHARACTERISTIC, Characteristic.STRENGTH, 1, "");
        ItemEffectTemplates templates = new ItemEffectTemplates(Arrays.asList(
            strength,
            new ItemEffectTemplate(800, EffectType.SPECIAL, null, 0, ""),
            new ItemEffectTemplate(4, EffectType.NONE, null, 0, "Known by the client only")
        ));

        assertSame(strength, templates.get(Effect.ADD_STRENGTH));
        assertEquals(EffectType.CHARACTERISTIC, templates.type(Effect.ADD_STRENGTH));
        assertEquals(EffectType.SPECIAL, templates.type(Effect.PET_LIFE));
        assertEquals(EffectType.NONE, templates.type(Effect.ADD_AGILITY));
        assertNull(templates.get(Effect.ADD_AGILITY));
        assertEquals(1, templates.byType(EffectType.CHARACTERISTIC).size());
        assertEquals(0, templates.byType(EffectType.NONE).size());
    }

    @Test
    void missing() {
        ItemEffectTemplates templates = new ItemEffectTemplates(Collections.singletonList(
            new ItemEffectTemplate(118, EffectType.CHARACTERISTIC, Characteristic.STRENGTH, 1, "")
        ));

        assertTrue(templates.missing().contains(Effect.ADD_AGILITY));
        assertTrue(!templates.missing().contains(Effect.ADD_STRENGTH));
        assertTrue(!templates.missing().contains(Effect.NONE));
    }

    @Test
    void testDataShouldCoverAllTheEffects() {
        assertEquals(Collections.emptySet(), TestItemEffectTemplates.templates().missing());
    }

    @Test
    void characteristicEffectShouldHaveACharacteristic() {
        assertThrows(IllegalArgumentException.class, () -> new ItemEffectTemplate(118, EffectType.CHARACTERISTIC, null, 1, ""));
        assertThrows(IllegalArgumentException.class, () -> new ItemEffectTemplate(118, EffectType.CHARACTERISTIC, Characteristic.STRENGTH, 0, ""));
    }
}
