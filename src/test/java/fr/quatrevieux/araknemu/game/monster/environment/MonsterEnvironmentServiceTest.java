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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.monster.environment;

import fr.quatrevieux.araknemu.core.event.DefaultListenerAggregate;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupPosition;
import fr.quatrevieux.araknemu.data.world.repository.monster.MonsterGroupDataRepository;
import fr.quatrevieux.araknemu.data.world.repository.monster.MonsterGroupPositionRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.activity.ActivityService;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroupFactory;
import fr.quatrevieux.araknemu.network.game.out.game.AddSprites;
import io.github.artsok.RepeatedIfExceptionsTest;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.sql.SQLException;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MonsterEnvironmentServiceTest extends GameBaseCase {
    private MonsterEnvironmentService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushMaps()
            .pushAreas()
            .pushSubAreas()
            .pushMonsterGroups()
            .pushMonsterSpells()
            .pushMonsterTemplates()
        ;

        service = new MonsterEnvironmentService(
            container.get(ActivityService.class),
            container.get(FightService.class),
            container.get(MonsterGroupFactory.class),
            container.get(MonsterGroupPositionRepository.class),
            container.get(MonsterGroupDataRepository.class),
            container.get(GameConfiguration.class).activity()
        );
    }

    @Test
    void onMapLoadedShouldSpawnMonsterGroups() throws SQLException {
        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);

        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, -1, 1));

        ListenerAggregate dispatcher = new DefaultListenerAggregate();
        dispatcher.register(service);

        dispatcher.dispatch(new MapLoaded(map));

        Collection<ExplorationCreature> creatures = map.creatures();

        assertCount(2, creatures);
        assertContainsOnly(MonsterGroup.class, creatures);
    }

    @Test
    void byMap() throws SQLException {
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, -1, 1));
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10300, 123, 2));
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10300, 125, 2));

        assertCount(0, service.byMap(123));
        assertCount(1, service.byMap(10340));
        assertCount(2, service.byMap(10300));

        assertSame(service.byMap(10340), service.byMap(10340));
    }

    @Test
    void preload() throws SQLException {
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, -1, 1));
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10300, 123, 2));
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10300, 125, 2));

        Logger logger = Mockito.mock(Logger.class);

        service.preload(logger);

        Mockito.verify(logger).info("Loading monster groups data...");
        Mockito.verify(logger).info("{} monster groups loaded", 4);
        Mockito.verify(logger).info("Loading monster groups positions...");
        Mockito.verify(logger).info("{} Map positions loaded, with {} roaming groups", 2, 0);

        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10540, -1, 1));
        assertCount(0, service.byMap(10540));
        assertCount(1, service.byMap(10340));
    }

    @Test
    void roamingGroupIsSpawnedOnOnlyOneMap() throws SQLException {
        List<ExplorationMap> maps = loadRoamingMaps();

        assertEquals(1, countGroups(maps));
    }

    @Test
    void roamingGroupRespawnsOnARandomMap() throws SQLException {
        List<ExplorationMap> maps = loadRoamingMaps();
        Set<Integer> usedMaps = new HashSet<>();

        for (int i = 0; i < 30; ++i) {
            ExplorationMap current = maps.stream().filter(map -> !map.creatures().isEmpty()).findFirst().get();
            LivingMonsterGroupPosition position = service.byMap(current.id()).iterator().next();
            MonsterGroup group = position.available().get(0);

            usedMaps.add(current.id());
            assertTrue(current.remove(group));
            assertEquals(0, countGroups(maps));

            position.respawn();

            assertEquals(1, countGroups(maps));
        }

        assertEquals(2, usedMaps.size());
    }

    @Test
    void roamingGroupRespawnsOnAMapNotLoadedYet() throws SQLException {
        dataSet.pushRoamingMonsterGroup();

        ExplorationMap loaded = container.get(ExplorationMapService.class).load(10340);
        ExplorationMap notLoaded = container.get(ExplorationMapService.class).load(10342);

        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, -1, 5));
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10342, -1, 5));
        service.preload(Mockito.mock(Logger.class));

        ListenerAggregate dispatcher = new DefaultListenerAggregate();
        dispatcher.register(service);
        dispatcher.dispatch(new MapLoaded(loaded));

        LivingMonsterGroupPosition position = service.byMap(10340).iterator().next();

        // Respawn until the group is selected on the map which is not loaded
        for (int i = 0; i < 100 && !loaded.creatures().isEmpty(); ++i) {
            loaded.remove(position.available().get(0));
            position.respawn();
        }

        assertEquals(0, countGroups(Arrays.asList(loaded, notLoaded)));

        dispatcher.dispatch(new MapLoaded(notLoaded));

        assertEquals(1, countGroups(Arrays.asList(loaded, notLoaded)));
        assertCount(1, notLoaded.creatures());
    }

    @Test
    void roamingGroupMapWithoutSpawnCellShouldBeRemoved() throws SQLException {
        dataSet.pushRoamingMonsterGroup();

        ExplorationMap valid = container.get(ExplorationMapService.class).load(10340);
        ExplorationMap invalid = container.get(ExplorationMapService.class).load(10300);

        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, -1, 5));
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10300, -1, 5));
        service.preload(Mockito.mock(Logger.class));

        ListenerAggregate dispatcher = new DefaultListenerAggregate();
        dispatcher.register(service);

        dispatcher.dispatch(new MapLoaded(invalid)); // The error is logged by the dispatcher
        dispatcher.dispatch(new MapLoaded(valid));

        assertCount(1, valid.creatures());

        LivingMonsterGroupPosition position = service.byMap(10340).iterator().next();

        for (int i = 0; i < 10; ++i) {
            valid.remove(position.available().get(0));
            position.respawn();

            assertCount(1, valid.creatures());
        }
    }

    @Test
    void roamingGroupIsNotRestoredAfterAWonFight() throws SQLException {
        List<ExplorationMap> maps = loadRoamingMaps();
        ExplorationMap current = maps.stream().filter(map -> !map.creatures().isEmpty()).findFirst().get();
        LivingMonsterGroupPosition position = service.byMap(current.id()).iterator().next();
        MonsterGroup group = position.available().get(0);

        current.remove(group);

        assertFalse(position.restore(group));
        assertEquals(0, countGroups(maps));
    }

    @Test
    void preloadWithRoamingGroup() throws SQLException {
        dataSet.pushRoamingMonsterGroup();
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, -1, 1));
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, -1, 5));
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10300, -1, 5));

        Logger logger = Mockito.mock(Logger.class);

        service.preload(logger);

        Mockito.verify(logger).info("{} Map positions loaded, with {} roaming groups", 2, 1);
        assertCount(2, service.byMap(10340));
        assertCount(1, service.byMap(10300));
    }

    private List<ExplorationMap> loadRoamingMaps() throws SQLException {
        dataSet.pushRoamingMonsterGroup();

        List<ExplorationMap> maps = Arrays.asList(
            container.get(ExplorationMapService.class).load(10340),
            container.get(ExplorationMapService.class).load(10342)
        );

        for (ExplorationMap map : maps) {
            dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(map.id(), -1, 5));
        }

        service.preload(Mockito.mock(Logger.class));

        ListenerAggregate dispatcher = new DefaultListenerAggregate();
        dispatcher.register(service);

        for (ExplorationMap map : maps) {
            dispatcher.dispatch(new MapLoaded(map));
        }

        return maps;
    }

    private long countGroups(List<ExplorationMap> maps) {
        return maps.stream().flatMap(map -> map.creatures().stream()).filter(MonsterGroup.class::isInstance).count();
    }

    @RepeatedIfExceptionsTest
    void respawn() throws InterruptedException, SQLException {
        LivingMonsterGroupPosition monsterGroupPosition = new LivingMonsterGroupPosition(
            container.get(MonsterGroupFactory.class),
            container.get(MonsterEnvironmentService.class),
            container.get(FightService.class),
            container.get(MonsterGroupDataRepository.class).get(3),
            new RandomCellSelector(), false
        );

        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);
        monsterGroupPosition.populate(map);

        map.remove(monsterGroupPosition.available().get(0));

        explorationPlayer().changeMap(map, 123);
        requestStack.clear();

        service.respawn(monsterGroupPosition, Duration.ZERO);

        Thread.sleep(50);

        MonsterGroup lastGroup = monsterGroupPosition.available().get(0);

        requestStack.assertLast(new AddSprites(Collections.singleton(lastGroup.sprite())));
    }

    @Test
    void cantRespawnIfAlreadyFull() throws InterruptedException, SQLException {
        LivingMonsterGroupPosition monsterGroupPosition = new LivingMonsterGroupPosition(
            container.get(MonsterGroupFactory.class),
            container.get(MonsterEnvironmentService.class),
            container.get(FightService.class),
            container.get(MonsterGroupDataRepository.class).get(3),
            new RandomCellSelector(), false
        );

        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);
        monsterGroupPosition.populate(map);

        explorationPlayer().changeMap(map, 123);
        requestStack.clear();

        service.respawn(monsterGroupPosition, Duration.ZERO);
        Thread.sleep(50);

        assertEquals(1, monsterGroupPosition.available().size());
        requestStack.assertEmpty();
    }

    @RepeatedIfExceptionsTest(repeats = 3)
    void respawnWithDelay() throws InterruptedException, SQLException {
        LivingMonsterGroupPosition monsterGroupPosition = new LivingMonsterGroupPosition(
            container.get(MonsterGroupFactory.class),
            container.get(MonsterEnvironmentService.class),
            container.get(FightService.class),
            container.get(MonsterGroupDataRepository.class).get(3),
            new RandomCellSelector(), false
        );

        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);
        monsterGroupPosition.populate(map);
        map.remove(monsterGroupPosition.available().get(0));

        int size = monsterGroupPosition.available().size();

        explorationPlayer().changeMap(map, 123);
        requestStack.clear();

        service.respawn(monsterGroupPosition, Duration.ofMillis(50));
        Thread.sleep(40);

        assertEquals(size, monsterGroupPosition.available().size());
        Thread.sleep(20);

        MonsterGroup lastGroup = monsterGroupPosition.available().get(0);

        requestStack.assertLast(new AddSprites(Collections.singleton(lastGroup.sprite())));
    }

    @RepeatedIfExceptionsTest
    void respawnWithDelayAndRespawnSpeedFactor() throws InterruptedException, SQLException {
        setConfigValue("activity.monsters.respawnSpeedFactor", "4");
        LivingMonsterGroupPosition monsterGroupPosition = new LivingMonsterGroupPosition(
            container.get(MonsterGroupFactory.class),
            container.get(MonsterEnvironmentService.class),
            container.get(FightService.class),
            container.get(MonsterGroupDataRepository.class).get(3),
            new RandomCellSelector(), false
        );

        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);
        monsterGroupPosition.populate(map);

        map.remove(monsterGroupPosition.available().get(0));

        explorationPlayer().changeMap(map, 123);
        requestStack.clear();

        service.respawn(monsterGroupPosition, Duration.ofMillis(50));
        Thread.sleep(40);

        MonsterGroup lastGroup = monsterGroupPosition.available().get(0);

        requestStack.assertLast(new AddSprites(Collections.singleton(lastGroup.sprite())));
    }

    @Test
    void groups() throws SQLException {
        assertEquals(0, service.groups().count());

        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, -1, 1));
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10300, 123, 2));
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10300, 125, 2));

        service.preload(container.get(Logger.class));
        assertEquals(3, service.groups().count());

        assertFalse(service.groups().findFirst().get().fixed());
        assertTrue(service.groups().skip(1).findFirst().get().fixed());
        assertTrue(service.groups().skip(2).findFirst().get().fixed());
    }

    @Test
    void name() {
        assertEquals("monster.environment", service.name());
    }
}
