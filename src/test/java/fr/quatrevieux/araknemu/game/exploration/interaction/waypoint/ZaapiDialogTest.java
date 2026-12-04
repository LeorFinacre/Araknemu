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

import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.waypoint.WaypointService;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapiClosed;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapiList;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapiUseError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZaapiDialogTest extends GameBaseCase {
    private WaypointService service;
    private ExplorationPlayer player;
    private ZaapiDialog dialog;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushWaypoints();

        service = container.get(WaypointService.class);
        player = explorationPlayer();
        dialog = new ZaapiDialog(player, service.zaapi(10340), service, container.get(ExplorationMapService.class));
        requestStack.clear();
    }

    @Test
    void startShouldListOtherZaapisOfTheCity() {
        player.interactions().start(dialog);

        requestStack.assertOne(new ZaapiList(10340, Collections.singletonMap(10342, 20L)));
        assertTrue(player.interactions().is(ZaapiDialog.class));
    }

    @Test
    void stop() {
        player.interactions().start(dialog);
        requestStack.clear();

        player.interactions().stop();

        requestStack.assertLast(new ZaapiClosed());
    }

    @Test
    void travelInvalidZaapi() {
        player.interactions().start(dialog);
        requestStack.clear();

        dialog.travel(10340); // Current zaapi
        requestStack.assertLast(new ZaapiUseError());

        dialog.travel(10300); // Not a zaapi
        requestStack.assertLast(new ZaapiUseError());

        assertTrue(player.interactions().is(ZaapiDialog.class));
        assertEquals(new Position(10300, 279), player.position());
    }

    @Test
    void travelNotEnoughKamas() {
        player.inventory().removeKamas(player.inventory().kamas() - 19);
        player.interactions().start(dialog);
        requestStack.clear();

        dialog.travel(10342);

        requestStack.assertLast(new ZaapiUseError());
        assertEquals(19, player.inventory().kamas());
    }

    @Test
    void travelSuccess() {
        long kamas = player.inventory().kamas();
        player.interactions().start(dialog);
        requestStack.clear();

        dialog.travel(10342);

        assertEquals(kamas - 20, player.inventory().kamas());
        assertEquals(new Position(10342, 200), player.position());
        assertFalse(player.interactions().interacting());
    }
}
