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

package fr.quatrevieux.araknemu.game.player.alignment;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlignmentRulesTest {
    @Test
    void canAttack() {
        assertFalse(AlignmentRules.canAttack(Alignment.NEUTRAL, Alignment.BONTARIAN));
        assertFalse(AlignmentRules.canAttack(Alignment.NONE, Alignment.BONTARIAN));
        assertFalse(AlignmentRules.canAttack(Alignment.BONTARIAN, Alignment.BONTARIAN));
        assertFalse(AlignmentRules.canAttack(Alignment.BONTARIAN, Alignment.NONE));
        assertTrue(AlignmentRules.canAttack(Alignment.BONTARIAN, Alignment.BRAKMARIAN));
        assertTrue(AlignmentRules.canAttack(Alignment.BONTARIAN, Alignment.NEUTRAL));
        assertTrue(AlignmentRules.canAttack(Alignment.BRAKMARIAN, Alignment.MERCENARY));
        assertTrue(AlignmentRules.canAttack(Alignment.MERCENARY, Alignment.MERCENARY));
    }

    @Test
    void canJoin() {
        assertTrue(AlignmentRules.canJoin(Alignment.NEUTRAL, Alignment.NONE));
        assertTrue(AlignmentRules.canJoin(Alignment.NEUTRAL, Alignment.NEUTRAL));
        assertFalse(AlignmentRules.canJoin(Alignment.NEUTRAL, Alignment.BONTARIAN));
        assertTrue(AlignmentRules.canJoin(Alignment.BONTARIAN, Alignment.BONTARIAN));
        assertFalse(AlignmentRules.canJoin(Alignment.BONTARIAN, Alignment.BRAKMARIAN));
        assertTrue(AlignmentRules.canJoin(Alignment.BONTARIAN, Alignment.MERCENARY));
        assertTrue(AlignmentRules.canJoin(Alignment.MERCENARY, Alignment.BRAKMARIAN));
        assertFalse(AlignmentRules.canJoin(Alignment.NONE, Alignment.NEUTRAL));
    }
}
