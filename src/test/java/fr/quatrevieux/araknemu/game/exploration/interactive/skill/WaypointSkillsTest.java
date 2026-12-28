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

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerWaypoint;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.waypoint.ZaapDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.waypoint.ZaapiDialog;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.waypoint.WaypointService;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaypointSkillsTest extends GameBaseCase {
    private ScheduledExecutorService executor;
    private WaypointService service;
    private ExplorationMapService mapService;
    private ExplorationPlayer player;
    private InteractiveObject object;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushWaypoints().use(PlayerWaypoint.class);

        executor = Executors.newSingleThreadScheduledExecutor();
        service = container.get(WaypointService.class);
        mapService = container.get(ExplorationMapService.class);
        player = explorationPlayer();
        object = new InteractiveObject(
            player.map().get(267),
            new InteractiveObjectTemplate(3801, "Zaap", new int[] {114, 44, 157}, 0, 0, 0),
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
    void openZaap() {
        OpenZaap skill = new OpenZaap(service, mapService);

        assertEquals(114, skill.id());
        assertTrue(skill.instant());
        assertTrue(skill.start(player, object));
        assertTrue(player.interactions().is(ZaapDialog.class));
        assertTrue(service.knows(player.player(), service.zaap(10300)));
    }

    @Test
    void openZaapWithDishonor() {
        player.player().properties().alignment().change(Alignment.BONTARIAN);
        player.player().properties().alignment().addDishonor(3);
        requestStack.clear();

        OpenZaap skill = new OpenZaap(service, mapService);

        assertFalse(skill.start(player, object));
        assertFalse(player.interactions().interacting());
        requestStack.assertLast(Error.dishonored());
    }

    @Test
    void openZaapWithDishonorBelowTheSanction() {
        player.player().properties().alignment().change(Alignment.BONTARIAN);
        player.player().properties().alignment().addDishonor(2);

        OpenZaap skill = new OpenZaap(service, mapService);

        assertTrue(skill.start(player, object));
        assertTrue(player.interactions().is(ZaapDialog.class));
    }

    @Test
    void openZaapAlreadyBusy() {
        OpenZaap skill = new OpenZaap(service, mapService);

        assertTrue(skill.start(player, object));
        assertFalse(skill.start(player, object));
    }

    @Test
    void openZaapWithoutZaapOnMap() throws Exception {
        player.changeMap(mapService.load(10342), 200);

        OpenZaap skill = new OpenZaap(service, mapService);
        InteractiveObject other = new InteractiveObject(player.map().get(200), object.template(), executor);

        assertFalse(skill.start(player, other));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void openZaapi() throws Exception {
        player.changeMap(mapService.load(10340), 123);

        OpenZaapi skill = new OpenZaapi(service, mapService);
        InteractiveObject zaapi = new InteractiveObject(player.map().get(123), object.template(), executor);

        assertEquals(157, skill.id());
        assertTrue(skill.instant());
        assertTrue(skill.start(player, zaapi));
        assertTrue(player.interactions().is(ZaapiDialog.class));
        assertFalse(skill.start(player, zaapi));
    }

    @Test
    void openZaapiWithoutZaapiOnMap() {
        OpenZaapi skill = new OpenZaapi(service, mapService);

        assertFalse(skill.start(player, object));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void saveZaapPosition() {
        SaveZaapPosition skill = new SaveZaapPosition(service);
        player.player().setSavedPosition(new Position(10540, 123));

        assertEquals(44, skill.id());
        assertTrue(skill.instant());
        assertTrue(skill.start(player, object));
        assertEquals(new Position(10300, 279), player.player().savedPosition());
        requestStack.assertLast(Information.positionSaved());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void saveZaapPositionWithoutZaapOnMap() throws Exception {
        player.changeMap(mapService.load(10342), 200);
        player.player().setSavedPosition(new Position(10540, 123));

        SaveZaapPosition skill = new SaveZaapPosition(service);
        InteractiveObject other = new InteractiveObject(player.map().get(200), object.template(), executor);

        assertFalse(skill.start(player, other));
        assertEquals(new Position(10540, 123), player.player().savedPosition());
    }

    @Test
    void openZaapiWithDishonor() throws Exception {
        player.changeMap(mapService.load(10340), 123);
        player.player().properties().alignment().change(Alignment.BONTARIAN);
        player.player().properties().alignment().addDishonor(2);
        requestStack.clear();

        OpenZaapi skill = new OpenZaapi(service, mapService);
        InteractiveObject zaapi = new InteractiveObject(player.map().get(123), object.template(), executor);

        assertFalse(skill.start(player, zaapi));
        assertFalse(player.interactions().interacting());
        requestStack.assertLast(Error.dishonored());
    }
}
