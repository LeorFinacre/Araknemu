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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.alignment;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackTestCase;
import fr.quatrevieux.araknemu.game.conquest.prison.PrisonService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrisonActionsTest extends PrismAttackTestCase {
    private PrisonService prison;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        prison = container.get(PrisonService.class);
    }

    @Test
    void factories() {
        assertEquals("PRISON_BAIL", new PayPrisonBail.Factory(prison).type());
        assertEquals("PRISON_LEAVE", new LeavePrison.Factory(prison).type());
        assertInstanceOf(PayPrisonBail.class, new PayPrisonBail.Factory(prison).create(new ResponseAction(1, "PRISON_BAIL", "")));
        assertInstanceOf(LeavePrison.class, new LeavePrison.Factory(prison).create(new ResponseAction(1, "PRISON_LEAVE", "")));
    }

    @Test
    void payBail() {
        final PayPrisonBail action = new PayPrisonBail(prison);

        if (attacker.inventory().kamas() > 0) {
            attacker.inventory().removeKamas(attacker.inventory().kamas());
        }

        assertFalse(action.check(attacker));

        prison.imprison(attacker.player(), Alignment.BRAKMARIAN);
        assertFalse(action.check(attacker));

        attacker.inventory().addKamas(1000);
        assertTrue(action.check(attacker));

        action.apply(attacker);

        assertEquals(0, attacker.inventory().kamas());
        assertFalse(prison.isPrisoner(attacker.player()));
    }

    @Test
    void leaveBeforeTheEndOfTheSentence() {
        final LeavePrison action = new LeavePrison(prison);

        assertFalse(action.check(attacker));

        prison.imprison(attacker.player(), Alignment.BRAKMARIAN);
        assertFalse(action.check(attacker));

        action.apply(attacker);
        assertTrue(prison.isPrisoner(attacker.player()));
    }

    @Test
    void prisonerCondition() {
        final ConditionParser parser = container.get(ConditionParser.class);

        assertTrue(parser.parse("Pi=0").check(attacker.player()));
        assertFalse(parser.parse("Pi=1").check(attacker.player()));
        assertTrue(parser.parse("Pi!1").check(attacker.player()));

        prison.imprison(attacker.player(), Alignment.BRAKMARIAN);

        assertFalse(parser.parse("Pi=0").check(attacker.player()));
        assertTrue(parser.parse("Pi=1").check(attacker.player()));
        assertFalse(parser.parse("Pi!1").check(attacker.player()));
        assertTrue(parser.parse("Pi=1&PP<2").check(attacker.player()));
    }
}
