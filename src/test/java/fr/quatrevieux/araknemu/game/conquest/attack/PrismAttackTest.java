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

package fr.quatrevieux.araknemu.game.conquest.attack;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.conquest.GamePrism;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrismAttackTest extends GameBaseCase {
    private GamePrism prism;
    private PrismAttack attack;
    private GamePlayer first;
    private GamePlayer second;
    private GamePlayer third;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        prism = new GamePrism(new Prism(5, 1, Alignment.BRAKMARIAN, 449, new Position(10340, 123), Instant.now()));
        attack = new PrismAttack(prism, Instant.now(), Duration.ofMinutes(1), 2);

        first = makeSimpleGamePlayer(10);
        second = makeSimpleGamePlayer(11);
        third = makeSimpleGamePlayer(12);
        first.properties().alignment().change(Alignment.BRAKMARIAN);
        second.properties().alignment().change(Alignment.BRAKMARIAN);
        third.properties().alignment().change(Alignment.BRAKMARIAN);
        third.properties().alignment().addHonor(1500);
    }

    @Test
    void defaults() {
        assertSame(prism, attack.prism());
        assertEquals(Duration.ofMinutes(1), attack.preparation());
        assertTrue(attack.remainingTime().getSeconds() >= 59);
        assertEquals(2, attack.maxDefenders());
        assertFalse(attack.started());
        assertTrue(attack.attackers().isEmpty());
        assertThrows(IllegalStateException.class, attack::fight);
    }

    @Test
    void defendersAndReservists() {
        assertTrue(attack.addDefender(first));
        assertFalse(attack.addDefender(first));
        assertTrue(attack.addDefender(second));
        assertTrue(attack.addDefender(third));

        assertEquals(Arrays.asList(first, second, third), attack.defenders());
        assertEquals(Arrays.asList(first, second), attack.fighters());
        assertTrue(attack.isDefender(third));
        assertTrue(attack.isReservist(third));
        assertFalse(attack.isReservist(first));

        assertTrue(attack.removeDefender(first));
        assertFalse(attack.removeDefender(first));
        assertEquals(Arrays.asList(second, third), attack.fighters());
        assertFalse(attack.isReservist(third));
    }

    @Test
    void switchPlaces() {
        attack.addDefender(first);
        attack.addDefender(second);
        attack.addDefender(third);

        // Two fighters cannot switch
        assertFalse(attack.switchPlaces(first, second));

        // The reservist has a higher grade
        assertTrue(attack.switchPlaces(third, first));
        assertEquals(Arrays.asList(third, second), attack.fighters());
        assertTrue(attack.isReservist(first));

        // The reservist has a lower grade
        assertFalse(attack.switchPlaces(first, third));

        // A fighter gives its place
        assertTrue(attack.switchPlaces(second, first));
        assertEquals(Arrays.asList(third, first), attack.fighters());
    }

    @Test
    void started() {
        attack.addDefender(first);
        attack.setStarted();

        assertTrue(attack.started());
        assertEquals(Duration.ZERO, attack.remainingTime());
        assertFalse(attack.addDefender(second));
        assertFalse(attack.switchPlaces(first, second));
        assertEquals(Collections.singletonList(first), attack.fighters());
    }
}
