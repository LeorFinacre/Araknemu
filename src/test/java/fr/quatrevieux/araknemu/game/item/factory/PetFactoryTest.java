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

package fr.quatrevieux.araknemu.game.item.factory;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.SuperType;
import fr.quatrevieux.araknemu.game.item.effect.mapping.EffectToCharacteristicMapping;
import fr.quatrevieux.araknemu.game.item.effect.mapping.EffectToSpecialMapping;
import fr.quatrevieux.araknemu.game.item.type.Pet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetFactoryTest extends GameBaseCase {
    private ItemService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushPets();
        service = container.get(ItemService.class);
    }

    @Test
    void type() {
        assertEquals(SuperType.PET, new PetFactory(container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)).type());
    }

    @Test
    void createWithLifeOnTemplate() {
        Pet pet = (Pet) service.create(7414, true);

        assertEquals(10, pet.life());
        assertTrue(pet.characteristics().isEmpty());
        assertEquals(1, pet.specials().size());
        assertEquals(Effect.PET_LIFE, pet.specials().get(0).effect());
        assertEquals(10, pet.specials().get(0).arguments()[2]);
    }

    @Test
    void createWithoutLifeOnTemplate() {
        Pet pet = (Pet) service.create(1728);

        assertEquals(Pet.DEFAULT_LIFE, pet.life());
        assertTrue(pet.characteristics().isEmpty());
    }

    @Test
    void createWithFixedCharacteristics() {
        Pet pet = (Pet) service.create(1711);

        assertEquals(6, pet.life());
        assertEquals(1, pet.characteristics().size());
        assertEquals(Effect.ADD_WISDOM, pet.characteristics().get(0).effect());
        assertEquals(20, pet.characteristics().get(0).value());
    }

    @Test
    void retrieve() {
        Pet pet = (Pet) service.retrieve(1728, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.PET_LIFE, 0, 0, 3, ""),
            new ItemTemplateEffectEntry(Effect.ADD_CHANCE, 12, 0, 0, "")
        ));

        assertEquals(3, pet.life());
        assertEquals(1, pet.characteristics().size());
        assertEquals(12, pet.characteristics().get(0).value());
    }

    @Test
    void withLife() {
        Pet pet = (Pet) service.create(7414);
        Pet newPet = pet.withLife(2);

        assertEquals(10, pet.life());
        assertEquals(2, newPet.life());
        assertEquals(pet.template(), newPet.template());
        assertEquals(1, newPet.specials().size());
    }
}
