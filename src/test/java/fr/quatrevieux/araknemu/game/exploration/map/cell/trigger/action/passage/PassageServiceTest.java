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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage;

import fr.quatrevieux.araknemu.core.event.DefaultListenerAggregate;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameService;
import fr.quatrevieux.araknemu.game.event.GameStopped;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PassageServiceTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private PassageService service;
    private ExplorationMap map;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        map = container.get(ExplorationMapService.class).load(10300);
        executor = Executors.newSingleThreadScheduledExecutor();
        service = new PassageService(executor);
    }

    @Test
    void registerShouldReturnSameInstance() {
        Passage passage = service.register(10300, 274, new int[] {153}, new int[] {138}, Duration.ofSeconds(120));

        assertSame(passage, service.register(10300, 274, new int[] {153}, new int[] {138}, Duration.ofSeconds(120)));
    }

    @Test
    void locked() {
        Passage passage = service.register(10300, 274, new int[] {153}, new int[] {138}, Duration.ofSeconds(120));

        assertTrue(service.locked(10300, 138));
        assertFalse(service.locked(10300, 139));
        assertFalse(service.locked(10340, 138));

        passage.open(map);

        assertFalse(service.locked(10300, 138));
        passage.close(map);
    }

    @Test
    void walkable() {
        Passage passage = service.register(10300, 274, new int[] {153}, new int[] {278, 279}, Duration.ofSeconds(120));

        assertFalse(service.walkable(map.get(278)));
        assertFalse(service.walkable(map.get(279)));
        assertTrue(service.walkable(map.get(395)));

        passage.open(map);

        assertTrue(service.walkable(map.get(278)));
        assertTrue(service.walkable(map.get(279)));
        passage.close(map);
    }

    @Test
    void walkableOneWay() {
        Passage passage = service.register(10300, 274, new int[] {153}, new int[] {278}, Duration.ofSeconds(120)).oneWay(from -> from.id() == 263);

        assertFalse(service.walkable(map.get(278), map.get(263)));

        passage.open(map);

        assertTrue(service.walkable(map.get(278), map.get(263)));
        assertFalse(service.walkable(map.get(278), map.get(293)));
        assertTrue(service.walkable(map.get(278)));
        assertTrue(passage.allows(map.get(263)));
        assertFalse(passage.allows(map.get(293)));

        passage.close(map);
    }

    @Test
    void walkableWithoutPassage() {
        assertFalse(service.walkable(map.get(278)));
        assertTrue(service.walkable(map.get(279)));
    }

    @Test
    void packets() {
        assertEquals(0, service.packets(map).size());

        service.register(10300, 274, new int[] {153}, new int[] {138}, Duration.ofSeconds(120));
        service.register(10300, 275, new int[] {154}, new int[] {139}, Duration.ofSeconds(120));

        assertEquals(2, service.packets(map).size());
    }

    @Test
    void gameStoppedShouldShutdownExecutor() {
        ListenerAggregate dispatcher = new DefaultListenerAggregate();
        dispatcher.register(service);

        dispatcher.dispatch(new GameStopped(container.get(GameService.class)));

        assertTrue(executor.isShutdown());
    }
}
