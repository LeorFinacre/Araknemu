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

package fr.quatrevieux.araknemu.game.conquest;

import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttack;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackTestCase;
import fr.quatrevieux.araknemu.game.conquest.event.PrismAttackFinished;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.event.ExplorationPlayerCreated;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.info.Pvp;
import fr.quatrevieux.araknemu.util.ExecutorFactory;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VillageAttackServiceTest extends PrismAttackTestCase {
    private ScheduledExecutorService executor;
    private VillageAttackService villageService;
    private Village village;
    private ExplorationSubArea villageSubArea;
    private ExplorationSubArea reservedSubArea;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        // Village on the subarea 454 (map 10540), owned by Brakmar, with its gate on the map 10340
        dataSet.pushConquestVillage(new ConquestVillage(454, new int[] {454, 1}, new Position(10540, 123), Alignment.BRAKMARIAN, new int[] {1}, 10340, Duration.ofSeconds(1)));
        conquestService.preload(container.get(Logger.class));

        executor = ExecutorFactory.createSingleThread();
        villageService = new VillageAttackService(conquestService, container.get(fr.quatrevieux.araknemu.game.player.PlayerService.class), mapService, executor, container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class));
        container.get(ListenerAggregate.class).register(villageService);

        villageSubArea = container.get(AreaService.class).get(454);
        reservedSubArea = container.get(AreaService.class).get(1);
        village = conquestService.village(villageSubArea);

        // The map is already loaded by the test case : simulate its loading to display the heart
        assertNull(village.heart().map());
        container.get(ListenerAggregate.class).dispatch(new MapLoaded(mapService.load(10540)));

        requestStack.clear();
    }

    @AfterEach
    void stopExecutor() {
        executor.shutdownNow();
        container.get(ListenerAggregate.class).unregister(villageService);
    }

    @Test
    void heart() {
        final GamePrism heart = village.heart();

        assertNotNull(heart);
        assertSame(village, heart.village());
        assertEquals(Alignment.BRAKMARIAN, heart.alignment());
        assertEquals(new Position(10540, 123), heart.position());
        assertEquals(Village.HEART_ID_OFFSET + 454, heart.entity().id());
        assertSame(heart, conquestService.gamePrism(villageSubArea));

        // Displayed when the map is loaded
        assertSame(mapService.load(10540), heart.map());
    }

    @Test
    void accessWhileTheGateIsClosed() {
        assertFalse(village.attacked());
        assertFalse(village.doorOpen());
        assertFalse(village.prismRoomOpen());

        assertTrue(villageSubArea.canEnter(Alignment.BRAKMARIAN));
        assertFalse(villageSubArea.canEnter(Alignment.BONTARIAN));
        assertFalse(villageSubArea.canEnter(Alignment.NEUTRAL));
        assertTrue(reservedSubArea.canEnter(Alignment.BRAKMARIAN));
        assertFalse(reservedSubArea.canEnter(Alignment.BONTARIAN));
        assertFalse(reservedSubArea.canEnter(Alignment.NEUTRAL));

        // Not part of a village, or not reserved
        assertTrue(subArea.canEnter(Alignment.BONTARIAN));
        assertTrue(container.get(AreaService.class).get(3).canEnter(Alignment.BONTARIAN));
    }

    @Test
    void guardsDefeatedByAnInvalidPlayer() {
        // Wrong map
        assertFalse(villageService.guardsDefeated(attacker.player(), 10540));

        // Same alignment as the owner
        defender.player().properties().alignment().enablePvp();
        assertFalse(villageService.guardsDefeated(defender.player(), 10340));

        // Without the PvP mode
        attacker.player().properties().alignment().disablePvp();
        assertFalse(villageService.guardsDefeated(attacker.player(), 10340));

        assertFalse(village.attacked());
        assertSame(village, villageService.byGateMap(10340));
        assertNull(villageService.byGateMap(10540));
    }

    @Test
    void attackWithoutHeartDestruction() throws Exception {
        assertTrue(villageService.guardsDefeated(attacker.player(), 10340));
        assertFalse(villageService.guardsDefeated(attacker.player(), 10340));

        assertTrue(village.attacked());
        assertTrue(village.doorOpen());
        assertEquals(Alignment.BONTARIAN, village.attacker());
        assertTrue(reservedSubArea.canEnter(Alignment.BONTARIAN));
        assertTrue(reservedSubArea.canEnter(Alignment.NEUTRAL));
        assertFalse(villageSubArea.canEnter(Alignment.BONTARIAN));

        stackOf(attacker.player()).assertOne(Pvp.villageAttackedByAllies(villageSubArea.area().id()));
        stackOf(defender.player()).assertOne(Pvp.villageAttacked(villageSubArea.area().id()));

        waitUntil(() -> village.prismRoomOpen());
        assertFalse(village.doorOpen());
        assertTrue(villageSubArea.canEnter(Alignment.BONTARIAN));
        stackOf(attacker.player()).assertOne(Pvp.villageHeartOpenedByAllies(villageSubArea.area().id()));
        stackOf(defender.player()).assertOne(Pvp.villageHeartOpenToEnemies(villageSubArea.area().id()));

        waitUntil(() -> !village.attacked());
        assertNull(village.attacker());
        assertEquals(Alignment.BRAKMARIAN, village.owner());
        assertFalse(villageSubArea.canEnter(Alignment.BONTARIAN));
        assertFalse(reservedSubArea.canEnter(Alignment.BONTARIAN));
    }

    @Test
    void heartCannotBeAttackedWhileTheRoomIsClosed() throws Exception {
        attacker.changeMap(mapService.load(10540), 200);
        stackOf(attacker.player()).clear();

        assertNull(service.attack(attacker, village.heart()));
        stackOf(attacker.player()).assertLast(Error.prismCantAccess());

        villageService.openDoor(village, Alignment.BONTARIAN);
        assertNull(service.attack(attacker, village.heart()));
    }

    @Test
    void heartDestroyed() throws Exception {
        final GamePrism heart = village.heart();

        attacker.changeMap(mapService.load(10540), 200);
        villageService.openDoor(village, Alignment.BONTARIAN);
        waitUntil(() -> village.prismRoomOpen());

        final PrismAttack attack = service.attack(attacker, heart);
        assertNotNull(attack);

        final Fight fight = attack.fight();

        waitUntilActive(fight);
        stackOf(attacker.player()).clear();
        prismTeam(fight).prism().life().kill(attacker.player().fighter());

        waitUntil(() -> !fight.alive());
        waitUntil(() -> Alignment.BONTARIAN == village.conqueror());

        // Not removed : the owner changes later
        assertSame(heart, conquestService.gamePrism(villageSubArea));
        assertEquals(Alignment.BRAKMARIAN, village.owner());
        assertEquals(250, attacker.player().properties().alignment().honor());

        waitUntil(() -> !village.prismRoomOpen());
        stackOf(attacker.player()).assertOne(Pvp.villageHeartClosed(villageSubArea.area().id()));

        // Done one minute after the closing of the prism room
        defender.changeMap(mapService.load(10540), 250);
        stackOf(defender.player()).clear();
        villageService.changeOwner(village);

        assertFalse(village.attacked());
        assertEquals(Alignment.BONTARIAN, village.owner());
        assertEquals(Alignment.BONTARIAN, villageSubArea.alignment());
        assertNotSame(heart, village.heart());
        assertEquals(Alignment.BONTARIAN, village.heart().alignment());
        assertSame(mapService.load(10540), village.heart().map());
        assertNull(heart.map());

        // The enemies are expelled
        stackOf(defender.player()).assertOne(new Information(VillageAttackService.EXPELLED_MESSAGE));
        assertEquals(defender.player().savedPosition().map(), defender.player().position().map());
        assertTrue(villageSubArea.canEnter(Alignment.BONTARIAN));
        assertFalse(villageSubArea.canEnter(Alignment.BRAKMARIAN));
    }

    @Test
    void expelledAtTheEndOfTheFight() throws Exception {
        conquestService.changeVillageOwner(village, Alignment.BONTARIAN);
        defender.player().setSavedPosition(new Position(10340, 200));
        container.get(ListenerAggregate.class).dispatch(new ExplorationPlayerCreated(defender));

        // The defender was fighting into the village during its capture
        expelledAfterFight().add(defender.id());
        stackOf(defender.player()).clear();

        // Back on the map of the fight
        defender.changeMap(mapService.load(10540), 250);

        waitUntil(() -> defender.player().position().map() == 10340);
        stackOf(defender.player()).assertOne(new Information(VillageAttackService.EXPELLED_MESSAGE));
        assertFalse(expelledAfterFight().contains(defender.id()));

        // Only once
        defender.changeMap(mapService.load(10540), 250);
        Thread.sleep(100);
        assertEquals(10540, defender.player().position().map());
    }

    @Test
    void notExpelledOutsideTheVillageOrWhenTheVillageIsTakenBack() throws Exception {
        defender.player().setSavedPosition(new Position(10340, 200));
        container.get(ListenerAggregate.class).dispatch(new ExplorationPlayerCreated(defender));

        // Lost fight : back to the save position, outside the village
        expelledAfterFight().add(defender.id());
        defender.changeMap(mapService.load(10340), 250);
        assertFalse(expelledAfterFight().contains(defender.id()));

        // The village belongs again to the alignment of the player
        expelledAfterFight().add(defender.id());
        defender.changeMap(mapService.load(10540), 250);
        Thread.sleep(100);

        assertEquals(10540, defender.player().position().map());
        assertFalse(expelledAfterFight().contains(defender.id()));
    }

    @SuppressWarnings("unchecked")
    private Set<Integer> expelledAfterFight() throws Exception {
        final Field field = VillageAttackService.class.getDeclaredField("expelledAfterFight");
        field.setAccessible(true);

        return (Set<Integer>) field.get(villageService);
    }

    @Test
    void heartSurvived() throws Exception {
        villageService.openDoor(village, Alignment.BONTARIAN);
        waitUntil(() -> village.prismRoomOpen());

        container.get(ListenerAggregate.class).dispatch(new PrismAttackFinished(new PrismAttack(village.heart(), java.time.Instant.now(), Duration.ZERO, 7), true));

        assertNull(village.conqueror());
        waitUntil(() -> !village.attacked());
        assertEquals(Alignment.BRAKMARIAN, village.owner());
    }

    @Test
    void neutralVillageIsTakenByTheAttackers() throws Exception {
        conquestService.changeVillageOwner(village, Alignment.NEUTRAL);

        assertNull(village.heart());
        assertTrue(villageSubArea.canEnter(Alignment.BONTARIAN));

        villageService.openDoor(village, Alignment.BONTARIAN);
        waitUntil(() -> village.attacked() && !village.doorOpen() && !village.prismRoomOpen());

        assertEquals(Alignment.BONTARIAN, village.conqueror());

        villageService.changeOwner(village);
        assertEquals(Alignment.BONTARIAN, village.owner());
    }
}
