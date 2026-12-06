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

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QuestStepDetailTest {
    @Test
    void firstStep() {
        Map<Integer, Boolean> objectives = new LinkedHashMap<>();
        objectives.put(100, true);
        objectives.put(101, false);

        assertEquals("QS3|10|100,1;101,0||11;12", new QuestStepDetail(3, 10, objectives, new int[] {10, 11, 12}, 0).toString());
    }

    @Test
    void middleStep() {
        Map<Integer, Boolean> objectives = new LinkedHashMap<>();
        objectives.put(102, false);

        assertEquals("QS3|11|102,0|10|12", new QuestStepDetail(3, 11, objectives, new int[] {10, 11, 12}, 1).toString());
    }

    @Test
    void lastStep() {
        Map<Integer, Boolean> objectives = new LinkedHashMap<>();
        objectives.put(103, true);

        assertEquals("QS3|12|103,1|10;11|", new QuestStepDetail(3, 12, objectives, new int[] {10, 11, 12}, 2).toString());
    }
}
