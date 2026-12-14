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
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ElementPotionTest {
    @Test
    void fromTemplate() {
        ElementPotion potion = ElementPotion.fromTemplate(new ItemTemplate(1348, 26, "Potion de Séisme", 50, new ArrayList<>(), 1, "", 0, "", 1));

        assertEquals(1348, potion.templateId());
        assertEquals(Effect.INFLICT_DAMAGE_EARTH, potion.element());
        assertEquals(50, potion.level());

        assertNull(ElementPotion.fromTemplate(new ItemTemplate(2529, 26, "Potion de métal liquide", 1, new ArrayList<>(), 1, "", 0, "", 1)));
        assertNull(ElementPotion.fromTemplate(new ItemTemplate(1348, 78, "Not a potion", 50, new ArrayList<>(), 1, "", 0, "", 1)));
    }

    @Test
    void damagePercent() {
        assertEquals(50, new ElementPotion(1333, Effect.INFLICT_DAMAGE_FIRE, 1).damagePercent());
        assertEquals(65, new ElementPotion(1343, Effect.INFLICT_DAMAGE_FIRE, 25).damagePercent());
        assertEquals(85, new ElementPotion(1345, Effect.INFLICT_DAMAGE_FIRE, 50).damagePercent());
    }

    @Test
    void chance() {
        ElementPotion small = new ElementPotion(1333, Effect.INFLICT_DAMAGE_FIRE, 1);
        ElementPotion big = new ElementPotion(1345, Effect.INFLICT_DAMAGE_FIRE, 50);

        assertEquals(10, small.chance(20, 100));
        assertEquals(95, small.chance(100, 1));
        assertEquals(22, big.chance(100, 100));
        assertEquals(0, big.chance(1, 100));
        assertEquals(3, big.chance(20, 200));
        assertEquals(5, big.chance(100, 2000));
    }
}
