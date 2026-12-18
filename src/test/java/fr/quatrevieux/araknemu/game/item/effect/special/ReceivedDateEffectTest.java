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

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ReceivedDateEffectTest {
    @Test
    void createFromTemplateShouldSetCurrentDate() {
        LocalDateTime now = LocalDateTime.now();
        SpecialEffect effect = new ReceivedDateEffect().create(new ItemTemplateEffectEntry(Effect.RECEIVED_DATE, 0, 0, 0, ""), false);

        assertEquals(Effect.RECEIVED_DATE, effect.effect());
        assertEquals(now.getYear(), effect.arguments()[0]);
        assertEquals((now.getMonthValue() - 1) * 100 + now.getDayOfMonth(), effect.arguments()[1]);
    }

    @Test
    void createFromSavedItemShouldKeepDate() {
        SpecialEffect effect = new ReceivedDateEffect().create(new ItemTemplateEffectEntry(Effect.RECEIVED_DATE, 2026, 1109, 1754, ""), false);

        assertArrayEquals(new int[] {2026, 1109, 1754}, effect.arguments());
    }

    @Test
    void mapping() {
        SpecialEffect effect = new EffectToSpecialMapping(TestItemEffectTemplates.templates()).create(new ItemTemplateEffectEntry(Effect.RECEIVED_DATE, 0, 0, 0, ""), false);

        assertEquals(LocalDateTime.now().getYear(), effect.arguments()[0]);
    }
}
