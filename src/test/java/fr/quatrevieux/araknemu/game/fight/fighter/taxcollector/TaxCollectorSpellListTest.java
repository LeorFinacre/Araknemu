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

package fr.quatrevieux.araknemu.game.fight.fighter.taxcollector;

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttackTestCase;
import fr.quatrevieux.araknemu.game.spell.Spell;
import fr.quatrevieux.araknemu.game.spell.SpellService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaxCollectorSpellListTest extends TaxCollectorAttackTestCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushSpells();
    }

    @Test
    void withoutSpells() {
        TaxCollectorSpellList spells = TaxCollectorSpellList.create(guild, container.get(SpellService.class));

        assertFalse(spells.iterator().hasNext());
        assertFalse(spells.has(451));
    }

    @Test
    void withBoughtSpells() throws Exception {
        final Method method = GameGuild.class.getDeclaredMethod("entity");
        method.setAccessible(true);
        final Guild entity = (Guild) method.invoke(guild);

        entity.spells().put(3, 2);
        entity.spells().put(6, 10);

        TaxCollectorSpellList spells = TaxCollectorSpellList.create(guild, container.get(SpellService.class));

        assertTrue(spells.has(3));
        assertTrue(spells.has(6));
        assertFalse(spells.has(451));
        assertEquals(2, spells.get(3).level());
        assertEquals(container.get(SpellService.class).get(6).max(), spells.get(6).level());

        List<Spell> list = new ArrayList<>();
        spells.forEach(list::add);
        assertEquals(2, list.size());
    }

    @Test
    void constructor() {
        Spell spell = container.get(SpellService.class).get(3).level(1);
        TaxCollectorSpellList spells = new TaxCollectorSpellList(Collections.singletonMap(3, spell));

        assertSame(spell, spells.get(3));
        assertTrue(spells.has(3));
        assertFalse(spells.has(4));
        assertSame(spell, spells.iterator().next());
    }
}
