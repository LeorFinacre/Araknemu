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

package fr.quatrevieux.araknemu.game.player.incarnation;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IncarnationTest extends GameBaseCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplate(new ItemTemplate(10126, 6, "Epée du bandit fine-lame", 30, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_FIRE, 1, 5, 0, "1d5+0"),
            new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 1, 5, 0, "1d5+0")
        ), 10, "", 0, "5;1;1;40;40;5;1", 3000));
    }

    @Test
    void byWeapon() {
        assertFalse(Incarnation.byWeapon(40).isPresent());

        assertEquals(8035, Incarnation.byWeapon(10126).get().gfxId());
        assertEquals(8032, Incarnation.byWeapon(10125).get().gfxId());
        assertEquals(8033, Incarnation.byWeapon(10127).get().gfxId());
        assertEquals(8034, Incarnation.byWeapon(10133).get().gfxId());
        assertEquals(10126, Incarnation.byWeapon(10126).get().weapon());

        assertEquals(20, Incarnation.byWeapon(10126).get().spells().length);
        assertEquals(1541, Incarnation.byWeapon(10126).get().spells()[0]);
        assertEquals(1560, Incarnation.byWeapon(10126).get().spells()[19]);
        assertEquals(1561, Incarnation.byWeapon(10125).get().spells()[0]);
        assertEquals(1586, Incarnation.byWeapon(10127).get().spells()[5]);
        assertEquals(1620, Incarnation.byWeapon(10133).get().spells()[19]);
    }

    @Test
    void equipped() throws Exception {
        assertFalse(Incarnation.equipped(gamePlayer().inventory()).isPresent());

        gamePlayer().inventory().add(container.get(ItemService.class).create(10126), 1, 1);

        assertEquals(10126, Incarnation.equipped(gamePlayer().inventory()).get().weapon());
    }

    @Test
    void experienceTable() {
        assertEquals(0, Incarnation.experienceAt(1));
        assertEquals(1750, Incarnation.experienceAt(2));
        assertEquals(1237750, Incarnation.experienceAt(50));
        assertEquals(1237750, Incarnation.experienceAt(60));

        assertEquals(1, Incarnation.levelOf(0));
        assertEquals(1, Incarnation.levelOf(1749));
        assertEquals(2, Incarnation.levelOf(1750));
        assertEquals(50, Incarnation.levelOf(1237750));
        assertEquals(50, Incarnation.levelOf(100000000));
    }

    @Test
    void spellLevel() {
        assertEquals(1, Incarnation.spellLevel(1));
        assertEquals(1, Incarnation.spellLevel(9));
        assertEquals(2, Incarnation.spellLevel(10));
        assertEquals(5, Incarnation.spellLevel(45));
        assertEquals(6, Incarnation.spellLevel(50));
    }

    @Test
    void levelAndExperienceOfTheWeapon() {
        ItemService service = container.get(ItemService.class);

        assertEquals(0, Incarnation.experience(service.create(10126)));
        assertEquals(1, Incarnation.level(service.create(10126)));

        assertEquals(30000, Incarnation.experience(service.retrieve(10126, Collections.singletonList(Incarnation.effect(30000)))));
        assertEquals(7, Incarnation.level(service.retrieve(10126, Collections.singletonList(Incarnation.effect(30000)))));
    }

    @Test
    void effect() {
        ItemTemplateEffectEntry effect = Incarnation.effect(30000);

        assertEquals(Effect.INCARNATION_LEVEL, effect.effect());
        assertEquals(30000, effect.min());
        assertEquals(0, effect.max());
        assertEquals(7, effect.special());

        // Capped to the maximal level
        assertEquals(1237750, Incarnation.effect(2000000).min());
        assertEquals(50, Incarnation.effect(2000000).special());
    }
}
