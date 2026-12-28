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
package fr.quatrevieux.araknemu.network.game.out.spell;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.incarnation.Incarnation;
import fr.quatrevieux.araknemu.game.spell.SpellService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IncarnationSpellListTest extends GameBaseCase {
    @Test
    void generate() throws Exception {
        dataSet.pushIncarnationSpells();

        fr.quatrevieux.araknemu.game.player.incarnation.IncarnationSpellList spells = new fr.quatrevieux.araknemu.game.player.incarnation.IncarnationSpellList(
            Incarnation.byWeapon(10126).get(),
            2,
            container.get(SpellService.class)
        );

        assertEquals(
            "SL1541~2~b;1542~2~c;1543~2~d;1544~2~e;1545~2~f;1546~2~g;1547~2~h;1548~2~i;1549~2~j;1550~2~k;1551~2~l;1552~2~m;1553~2~n;1554~2~o;1555~2~p;1556~2~q;1557~2~r;1558~2~s;1559~2~t;1560~2~u",
            new IncarnationSpellList(spells).toString()
        );
    }
}
