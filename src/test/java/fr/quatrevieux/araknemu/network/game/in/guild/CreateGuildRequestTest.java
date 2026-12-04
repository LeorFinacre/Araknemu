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

package fr.quatrevieux.araknemu.network.game.in.guild;

import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateGuildRequestTest {
    private final CreateGuildRequest.Parser parser = new CreateGuildRequest.Parser();

    @Test
    void parse() {
        CreateGuildRequest packet = parser.parse("9|16777215|44|0|My Guild");

        assertEquals(new GuildEmblem(9, 16777215, 44, 0), packet.emblem());
        assertEquals("My Guild", packet.name());
        assertEquals("gC", parser.code());
    }

    @Test
    void parseInvalid() {
        assertThrows(ParsePacketException.class, () -> parser.parse("9|16777215|44"));
        assertThrows(ParsePacketException.class, () -> parser.parse("9|-1|44|0|My Guild"));
        assertThrows(ParsePacketException.class, () -> parser.parse("9|a|44|0|My Guild"));
    }
}
