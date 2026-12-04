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

package fr.quatrevieux.araknemu.game.exploration.interaction.action.fight;

import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.fight.type.TaxCollectorType;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttackTestCase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttackTaxCollectorTest extends TaxCollectorAttackTestCase {
    @Test
    void values() {
        AttackTaxCollector action = new AttackTaxCollector(attacker, taxCollector.id(), attackService);

        assertSame(attacker, action.performer());
        assertEquals(ActionType.ATTACK_TAX_COLLECTOR, action.type());
        assertArrayEquals(new Object[] {taxCollector.id()}, action.arguments());
    }

    @Test
    void start() {
        new AttackTaxCollector(attacker, taxCollector.id(), attackService).start(null);

        assertNotNull(taxCollector.attack());
        assertTrue(attacker.player().isFighting());
        assertInstanceOf(TaxCollectorType.class, attacker.player().fighter().fight().type());
        requestStack.assertNotContainsPrefix("cs");
    }

    @Test
    void startOwnTaxCollector() {
        guild.join(attacker.player());
        requestStack.clear();

        new AttackTaxCollector(attacker, taxCollector.id(), attackService).start(null);

        assertNull(taxCollector.attack());
        assertFalse(attacker.player().isFighting());
        requestStack.assertLast("csVous ne pouvez pas attaquer un percepteur de votre guilde.");
    }

    @Test
    void startUnknownTarget() {
        new AttackTaxCollector(attacker, -123456, attackService).start(null);

        assertNull(taxCollector.attack());
        assertFalse(attacker.player().isFighting());
    }

    @Test
    void startOnNonTaxCollector() throws Exception {
        new AttackTaxCollector(attacker, attacker.id(), attackService).start(null);

        assertNull(taxCollector.attack());
        assertFalse(attacker.player().isFighting());
    }
}
