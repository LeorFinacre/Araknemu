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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.emote;

import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.data.world.entity.environment.MapTrigger;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LearnEmoteFactoryTest {
    @Test
    void create() {
        CellAction action = new LearnEmoteFactory().create(new MapTrigger(2047, 282, LearnEmote.ACTION_ID, "5", ""));

        assertInstanceOf(LearnEmote.class, action);
        assertEquals(282, action.cell());
        assertSame(Emote.FEAR, ((LearnEmote) action).emote());
    }

    @Test
    void createInvalidEmote() {
        assertThrows(IllegalArgumentException.class, () -> new LearnEmoteFactory().create(new MapTrigger(2047, 282, LearnEmote.ACTION_ID, "404", "")));
    }
}
