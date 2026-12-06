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

package fr.quatrevieux.araknemu.network.game.in.quest;

import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuestRequestsTest {
    @Test
    void list() {
        QuestListRequest.Parser parser = new QuestListRequest.Parser();

        assertEquals("QL", parser.code());
        assertInstanceOf(QuestListRequest.class, parser.parse(""));
    }

    @Test
    void step() {
        QuestStepRequest.Parser parser = new QuestStepRequest.Parser();

        assertEquals("QS", parser.code());

        QuestStepRequest request = parser.parse("3");
        assertEquals(3, request.questId());
        assertEquals(0, request.delta());

        assertEquals(1, parser.parse("3|+1").delta());
        assertEquals(-1, parser.parse("3|-1").delta());
        assertThrows(ParsePacketException.class, () -> parser.parse("foo"));
    }
}
