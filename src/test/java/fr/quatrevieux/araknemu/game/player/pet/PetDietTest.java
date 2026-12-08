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
import fr.quatrevieux.araknemu.data.world.entity.item.PetTemplate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetDietTest {
    @Test
    void items() {
        PetDiet diet = new PetDiet(new PetTemplate(1728, 7537, PetTemplate.FoodType.ITEMS, 5, 72, 80, 1, "77|301#367#376;d6|368#369|757;zz|12;7e|"));

        assertEquals(Effect.ADD_AGILITY, diet.characteristic(301));
        assertEquals(Effect.ADD_AGILITY, diet.characteristic(376));
        assertEquals(Effect.ADD_REDUCE_DAMAGE_PERCENT_NEUTRAL, diet.characteristic(369));
        assertEquals(Effect.ADD_REDUCE_DAMAGE_PERCENT_NEUTRAL, diet.characteristic(757));
        assertNull(diet.characteristic(12));
        assertNull(diet.characteristic(404));
        assertTrue(diet.souls().isEmpty());
    }

    @Test
    void souls() {
        PetDiet diet = new PetDiet(new PetTemplate(8154, 8173, PetTemplate.FoodType.SOULS, 0, 0, 80, 1, "d5|194,50;d3|198,50#240"));

        assertEquals(50, diet.souls().get(Effect.ADD_REDUCE_DAMAGE_PERCENT_FIRE).get(194));
        assertEquals(50, diet.souls().get(Effect.ADD_REDUCE_DAMAGE_PERCENT_WATER).get(198));
        assertEquals(1, diet.souls().get(Effect.ADD_REDUCE_DAMAGE_PERCENT_WATER).get(240));
        assertNull(diet.characteristic(194));
    }

    @Test
    void empty() {
        PetDiet diet = new PetDiet(new PetTemplate(1711, 7536, PetTemplate.FoodType.NONE, 0, 0, 0, 0, ""));

        assertNull(diet.characteristic(0));
        assertTrue(diet.souls().isEmpty());
    }

    @Test
    void foodTypeById() {
        assertEquals(PetTemplate.FoodType.NONE, PetTemplate.FoodType.byId(0));
        assertEquals(PetTemplate.FoodType.SOULS, PetTemplate.FoodType.byId(1));
        assertEquals(PetTemplate.FoodType.ITEMS, PetTemplate.FoodType.byId(2));
        assertEquals(PetTemplate.FoodType.ITEM_TYPES, PetTemplate.FoodType.byId(3));
        assertThrows(IllegalArgumentException.class, () -> PetTemplate.FoodType.byId(4));
    }
}
