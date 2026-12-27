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

import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackTestCase;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ExplorationActionRegistry;
import fr.quatrevieux.araknemu.game.fight.type.PrismType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttackPrismTest extends PrismAttackTestCase {
    @Test
    void values() {
        AttackPrism action = new AttackPrism(attacker, prism.id(), service);

        assertSame(attacker, action.performer());
        assertEquals(ActionType.ATTACK_PRISM, action.type());
        assertEquals(912, action.type().id());
        assertArrayEquals(new Object[] {prism.id()}, action.arguments());
    }

    @Test
    void start() {
        new AttackPrism(attacker, prism.id(), service).start(null);

        assertNotNull(service.attack(subArea));
        assertTrue(attacker.player().isFighting());
        assertInstanceOf(PrismType.class, attacker.player().fighter().fight().type());
    }

    @Test
    void startUnknownTarget() {
        new AttackPrism(attacker, -123456, service).start(null);

        assertNull(service.attack(subArea));
        assertFalse(attacker.player().isFighting());
    }

    @Test
    void startOnNonPrism() {
        new AttackPrism(attacker, attacker.id(), service).start(null);

        assertNull(service.attack(subArea));
        assertFalse(attacker.player().isFighting());
    }

    @Test
    void factory() {
        final ExplorationActionRegistry registry = new ExplorationActionRegistry(new PrismActionsFactories(service, container.get(fr.quatrevieux.araknemu.game.conquest.PrismTravelService.class)));

        assertInstanceOf(AttackPrism.class, registry.create(attacker, ActionType.ATTACK_PRISM, new String[] {Integer.toString(prism.id())}));
        assertThrows(IllegalArgumentException.class, () -> registry.create(attacker, ActionType.ATTACK_PRISM, new String[0]));
    }
}
