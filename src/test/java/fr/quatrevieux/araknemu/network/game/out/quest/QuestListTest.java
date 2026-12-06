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

package fr.quatrevieux.araknemu.network.game.out.quest;

import fr.quatrevieux.araknemu.data.living.entity.player.PlayerQuest;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.game.quest.GameQuest;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QuestListTest {
    @Test
    void empty() {
        assertEquals("QL", new QuestList(Collections.emptyList()).toString());
    }

    @Test
    void quests() {
        assertEquals("QL|3;0;1|5;1;2", new QuestList(Arrays.asList(
            new GameQuest(new Quest(3, new int[] {10}), new PlayerQuest(1, 3, 10)),
            new GameQuest(new Quest(5, new int[] {20}), new PlayerQuest(1, 5, 20, true, new int[0]))
        )).toString());
    }
}
