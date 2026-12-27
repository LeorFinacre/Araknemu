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

package fr.quatrevieux.araknemu.game.exploration.interaction.waypoint;

import fr.quatrevieux.araknemu.data.living.entity.player.PlayerWaypoint;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.waypoint.WaypointService;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapClosed;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapList;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapUseError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZaapDialogTest extends GameBaseCase {
    private WaypointService service;
    private ExplorationPlayer player;
    private ZaapDialog dialog;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushWaypoints().use(PlayerWaypoint.class);

        service = container.get(WaypointService.class);
        player = explorationPlayer();
        player.player().setSavedPosition(new Position(10540, 123));
        dialog = new ZaapDialog(player, service.zaap(10300), service, container.get(ExplorationMapService.class));
        requestStack.clear();
    }

    @Test
    void startShouldMemorizeTheZaap() {
        player.interactions().start(dialog);

        Map<Integer, Long> destinations = new LinkedHashMap<>();
        destinations.put(10300, 0L);

        requestStack.assertAll(
            Information.newZaap(),
            new ZaapList(10540, destinations)
        );
        assertTrue(service.knows(player.player(), service.zaap(10300)));
        assertTrue(player.interactions().is(ZaapDialog.class));
    }

    @Test
    void startWithKnownZaaps() {
        service.memorize(player.player(), service.zaap(10300));
        service.memorize(player.player(), service.zaap(10340));
        requestStack.clear();

        player.interactions().start(dialog);

        requestStack.assertOne(new ZaapList(10540, destinations(10300, 0L, 10340, 90L)));
    }

    @Test
    void stop() {
        player.interactions().start(dialog);
        requestStack.clear();

        player.interactions().stop();

        requestStack.assertLast(new ZaapClosed());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void travelNotKnown() {
        player.interactions().start(dialog);
        requestStack.clear();

        dialog.travel(10340);

        requestStack.assertLast(new ZaapUseError());
        assertTrue(player.interactions().is(ZaapDialog.class));
        assertEquals(new Position(10300, 279), player.position());
    }

    @Test
    void travelToAttackedEnemyZone() throws Exception {
        final fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea subArea = container.get(ExplorationMapService.class).load(10340).subArea();

        service.memorize(player.player(), service.zaap(10340));
        player.player().properties().alignment().change(fr.quatrevieux.araknemu.data.constant.Alignment.BONTARIAN);
        subArea.setConqueror(fr.quatrevieux.araknemu.data.constant.Alignment.BRAKMARIAN);
        subArea.setAttacked(true);
        player.interactions().start(dialog);
        requestStack.clear();

        dialog.travel(10340);

        requestStack.assertLast(new ZaapUseError());
        assertEquals(new Position(10300, 279), player.position());

        // Allowed to an allied zone under attack
        subArea.setConqueror(fr.quatrevieux.araknemu.data.constant.Alignment.BONTARIAN);
        dialog.travel(10340);

        assertEquals(10340, player.position().map());

        subArea.setConqueror(null);
        subArea.setAttacked(false);
    }

    @Test
    void travelNotFound() {
        player.interactions().start(dialog);
        requestStack.clear();

        dialog.travel(404);

        requestStack.assertLast(new ZaapUseError());
        assertTrue(player.interactions().is(ZaapDialog.class));
    }

    @Test
    void travelNotEnoughKamas() {
        service.memorize(player.player(), service.zaap(10340));
        player.inventory().removeKamas(player.inventory().kamas() - 89);
        player.interactions().start(dialog);
        requestStack.clear();

        dialog.travel(10340);

        requestStack.assertLast(new ZaapUseError());
        assertEquals(89, player.inventory().kamas());
        assertEquals(new Position(10300, 279), player.position());
    }

    @Test
    void travelSuccess() {
        service.memorize(player.player(), service.zaap(10340));
        long kamas = player.inventory().kamas();
        player.interactions().start(dialog);
        requestStack.clear();

        dialog.travel(10340);

        assertEquals(kamas - 90, player.inventory().kamas());
        assertEquals(new Position(10340, 123), player.position());
        assertFalse(player.interactions().interacting());
        requestStack.assertNotContains(ZaapUseError.class);
    }

    private static Map<Integer, Long> destinations(int map1, long cost1, int map2, long cost2) {
        Map<Integer, Long> destinations = new LinkedHashMap<>();
        destinations.put(map1, cost1);
        destinations.put(map2, cost2);

        return destinations;
    }
}
