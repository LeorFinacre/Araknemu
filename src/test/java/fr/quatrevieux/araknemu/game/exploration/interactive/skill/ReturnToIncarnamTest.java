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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.quatrevieux.araknemu.core.network.util.DummyChannel;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReturnToIncarnamTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private ExplorationMapService mapService;
    private ExplorationPlayer player;
    private GameSession session;
    private InteractiveObject statue;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();

        executor = Executors.newSingleThreadScheduledExecutor();
        mapService = container.get(ExplorationMapService.class);
        statue = new InteractiveObject(
            mapService.load(10540).get(200),
            new InteractiveObjectTemplate(1853, "Statue de classe", new int[] {183}, 0, 0, 0),
            executor
        );
        requestStack.clear();
    }

    @Override
    @AfterEach
    public void tearDown() throws fr.quatrevieux.araknemu.core.di.ContainerException {
        executor.shutdownNow();
        super.tearDown();
    }

    @Test
    void defaultMaxLevel() {
        assertEquals(15, container.get(GameConfiguration.class).player().incarnamMaxLevel());
    }

    @Test
    void startShouldTeleportToTheRaceStartPosition() throws Exception {
        player = player(1);
        ReturnToIncarnam skill = new ReturnToIncarnam(mapService, 15);

        assertEquals(183, skill.id());
        assertTrue(skill.instant());
        assertTrue(skill.start(player, statue));

        assertEquals(player.player().race().startPosition(), player.position());
        assertEquals(10300, player.map().id());
    }

    @Test
    void startWithMaxLevel() throws Exception {
        player = player(15);

        assertEquals(15, player.player().properties().experience().level());
        assertTrue(new ReturnToIncarnam(mapService, 15).start(player, statue));
        assertEquals(10300, player.map().id());
    }

    @Test
    void startWithTooHighLevelShouldBeRefused() throws Exception {
        player = player(16);

        assertEquals(16, player.player().properties().experience().level());
        assertFalse(new ReturnToIncarnam(mapService, 15).start(player, statue));
        assertEquals(10540, player.map().id());
        new SendingRequestStack((DummyChannel) session.channel()).assertLast(Error.incarnamNotAccessible());
    }

    @Test
    void maxLevelShouldBeConfigurable() throws Exception {
        player = player(16);

        assertTrue(new ReturnToIncarnam(mapService, 20).start(player, statue));
        assertEquals(10300, player.map().id());
    }

    /**
     * Create a player of the given level, on an Astrub map (i.e. not on its Incarnam start map)
     */
    private ExplorationPlayer player(int level) throws Exception {
        session = makeOtherPlayerSession(level);

        ExplorationPlayer player = makeExplorationPlayer(session.player());
        player.join(mapService.load(10540));
        ((DummyChannel) session.channel()).getMessages().clear();

        return player;
    }
}
