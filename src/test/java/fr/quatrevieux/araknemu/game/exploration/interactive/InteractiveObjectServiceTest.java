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

package fr.quatrevieux.araknemu.game.exploration.interactive;

import fr.quatrevieux.araknemu.core.event.DefaultListenerAggregate;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.data.world.repository.environment.InteractiveObjectTemplateRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameService;
import fr.quatrevieux.araknemu.game.event.GameStopped;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.DrawWater;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Skill;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.arakne.utils.value.helper.RandomUtil;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InteractiveObjectServiceTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private InteractiveObjectService service;
    private DrawWater drawWater;
    private ExplorationMap map;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        dataSet.pushInteractiveObject(new InteractiveObjectTemplate(3801, "Puits", new int[] {102}, 1500, 120000, 4));

        map = container.get(ExplorationMapService.class).load(10300);
        executor = Executors.newSingleThreadScheduledExecutor();
        drawWater = new DrawWater(container.get(ItemService.class), new RandomUtil());
        service = new InteractiveObjectService(
            container.get(InteractiveObjectTemplateRepository.class),
            executor,
            new Skill[] {drawWater}
        );
    }

    @Test
    void name() {
        assertEquals("map.interactive", service.name());
    }

    @Test
    void preload() {
        Logger logger = Mockito.mock(Logger.class);

        service.preload(logger);

        Mockito.verify(logger).info("Loading interactive objects...");
        Mockito.verify(logger).info("{} interactive objects loaded", 1);
    }

    @Test
    void get() {
        InteractiveObject object = service.get(map, 267);

        assertEquals(3801, object.template().id());
        assertEquals(map.get(267), object.cell());
        assertSame(object, service.get(map, 267));
    }

    @Test
    void getNotFound() {
        assertNull(service.get(map, 279));
        assertNull(service.get(map, 1000));
    }

    @Test
    void all() {
        assertCount(1, service.all(map));
        assertSame(service.get(map, 267), service.all(map).iterator().next());
        assertCount(0, service.all(container.get(ExplorationMapService.class).load(10340)));
    }

    @Test
    void skill() {
        assertSame(drawWater, service.skill(102));
        assertNull(service.skill(44));
    }

    @Test
    void lazySkills() {
        AtomicInteger calls = new AtomicInteger();
        DrawWater lazy = new DrawWater(container.get(ItemService.class), new RandomUtil());

        service = new InteractiveObjectService(
            container.get(InteractiveObjectTemplateRepository.class),
            executor,
            new Skill[0],
            () -> {
                calls.incrementAndGet();
                return Collections.singletonList(lazy);
            }
        );

        assertEquals(0, calls.get());
        assertSame(lazy, service.skill(102));
        assertNull(service.skill(44));
        assertEquals(1, calls.get());
    }

    @Test
    void gameStoppedShouldShutdownExecutor() {
        ListenerAggregate dispatcher = new DefaultListenerAggregate();
        dispatcher.register(service);

        dispatcher.dispatch(new GameStopped(container.get(GameService.class)));

        assertTrue(executor.isShutdown());
    }
}
