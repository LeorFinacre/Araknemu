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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.prison;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackTestCase;
import fr.quatrevieux.araknemu.game.conquest.prison.PrisonService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.Passage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FreePrisonersTest extends PrismAttackTestCase {
    private PrisonService prisonService;
    private Passage bars;
    private FreePrisoners action;
    private ExplorationPlayer ally;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        prisonService = container.get(PrisonService.class);
        prisonService.preload(container.get(org.apache.logging.log4j.Logger.class));
        bars = new Passage(new int[] {123}, new int[] {124}, Duration.ofSeconds(60), Executors.newSingleThreadScheduledExecutor());

        // The map 10340 is used as prison of Brakmar
        action = new FreePrisoners(150, 10340, Alignment.BRAKMARIAN, bars, () -> prisonService, () -> mapService);

        ally = makeExplorationPlayer(makeSimpleGamePlayer(10));
        ally.player().properties().alignment().change(Alignment.BONTARIAN);
        ally.leave();
        ally.changeMap(mapService.load(10342), 200);

        // The defender is a brakmarian prisoner of Bonta, in the same room
        defender.leave();
        defender.changeMap(mapService.load(10340), 250);
    }

    @Test
    void values() {
        assertEquals(150, action.cell());
        assertEquals(Alignment.BRAKMARIAN, action.prison());
        assertSame(bars, action.bars());
    }

    @Test
    void freeTheAlliesPresentInThePrison() {
        prisonService.imprison(attacker.player(), Alignment.BRAKMARIAN);
        prisonService.imprison(defender.player(), Alignment.BONTARIAN);

        action.perform(ally);

        assertTrue(bars.opened());
        assertFalse(prisonService.isPrisoner(attacker.player()));
        assertTrue(prisonService.isPrisoner(defender.player()));

        // The freed prisoner stays in the prison : it must leave by itself
        assertSame(mapService.load(10340), attacker.map());
    }

    @Test
    void enemyOfThePrisonersCannotUseTheLever() {
        prisonService.imprison(attacker.player(), Alignment.BRAKMARIAN);

        defender.leave();
        defender.changeMap(mapService.load(10342), 250);
        action.perform(defender);

        assertFalse(bars.opened());
        assertTrue(prisonService.isPrisoner(attacker.player()));
    }

    @Test
    void neutralPlayerCannotUseTheLever() {
        prisonService.imprison(attacker.player(), Alignment.BRAKMARIAN);
        ally.player().properties().alignment().change(Alignment.NEUTRAL);

        action.perform(ally);

        assertFalse(bars.opened());
        assertTrue(prisonService.isPrisoner(attacker.player()));
    }

    @Test
    void prisonerCannotUseTheLever() {
        prisonService.imprison(attacker.player(), Alignment.BRAKMARIAN);
        prisonService.imprison(ally.player(), Alignment.BRAKMARIAN);

        action.perform(ally);

        assertFalse(bars.opened());
        assertTrue(prisonService.isPrisoner(attacker.player()));
    }
}
