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

package fr.quatrevieux.araknemu.network.game.in.contact;

import fr.quatrevieux.araknemu.data.constant.ContactType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AskContactListTest {
    @Test
    void friend() {
        AskContactList.Parser parser = new AskContactList.Parser(ContactType.FRIEND);

        assertEquals("FL", parser.code());
        assertEquals(ContactType.FRIEND, parser.parse("").type());
    }

    @Test
    void enemy() {
        AskContactList.Parser parser = new AskContactList.Parser(ContactType.ENEMY);

        assertEquals("iL", parser.code());
        assertEquals(ContactType.ENEMY, parser.parse("").type());
    }
}
