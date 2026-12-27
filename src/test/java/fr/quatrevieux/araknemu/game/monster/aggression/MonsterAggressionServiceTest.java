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

package fr.quatrevieux.araknemu.game.monster.aggression;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupPosition;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.listener.map.monster.LaunchAggressiveMonsterFight;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MonsterAggressionServiceTest extends GameBaseCase {
    private MonsterAggressionService service;
    private ExplorationPlayer player;
    private ExplorationMap map;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushMonsterTemplates()
            .pushMonsterSpells()
            .pushMonsterGroups()
            .pushMaps()
            .pushAreas()
            .pushSubAreas()
        ;

        service = new MonsterAggressionService();
        player = explorationPlayer();
    }

    @Test
    void aggressorNotAggressiveGroup() throws Exception {
        loadMap();

        assertNull(service.aggressor(player, map.get(123)));
        assertNull(service.aggressor(player, map.get(138)));
    }

    @Test
    void aggressorInsideAggressionArea() throws Exception {
        dataSet.setMonsterAggressionDistance(31, 2).setMonsterAggressionDistance(34, 2);
        loadMap();

        MonsterGroup group = service.aggressor(player, map.get(138));

        assertEquals(map.get(123), group.cell());
        assertEquals(2, group.aggressionDistance());
        assertSame(map, group.cell().map());
        assertSame(group, service.aggressor(player, map.get(152)));
        assertSame(group, service.aggressor(player, map.get(123)));
    }

    @Test
    void aggressorOutsideAggressionArea() throws Exception {
        dataSet.setMonsterAggressionDistance(31, 2).setMonsterAggressionDistance(34, 2);
        loadMap();

        assertNull(service.aggressor(player, map.get(166)));
        assertNull(service.aggressor(player, map.get(185)));
    }

    @Test
    void alignedGroupAttacksTheEnemyAlignment() throws Exception {
        dataSet
            .setMonsterAggressionDistance(31, 2).setMonsterAggressionDistance(34, 2)
            .setMonsterAlignment(31, 1).setMonsterAlignment(34, 1)
        ;
        loadMap();

        assertEquals(Alignment.BONTARIAN, map.get(123).map().creatures().stream().filter(c -> c instanceof MonsterGroup).map(c -> ((MonsterGroup) c).alignment()).findFirst().get());

        // Not aligned
        assertNull(service.aggressor(player, map.get(138)));

        player.player().properties().alignment().change(Alignment.NEUTRAL);
        assertNull(service.aggressor(player, map.get(138)));

        player.player().properties().alignment().change(Alignment.BONTARIAN);
        assertNull(service.aggressor(player, map.get(138)));

        player.player().properties().alignment().change(Alignment.BRAKMARIAN);
        assertEquals(map.get(123), service.aggressor(player, map.get(138)).cell());

        // Outside the aggression area
        assertNull(service.aggressor(player, map.get(185)));
    }

    @Test
    void neutralGroupAttacksAllThePlayers() throws Exception {
        dataSet
            .setMonsterAggressionDistance(31, 2).setMonsterAggressionDistance(34, 2)
            .setMonsterAlignment(31, 0).setMonsterAlignment(34, 0)
        ;
        loadMap();

        assertNotNull(service.aggressor(player, map.get(138)));

        player.player().properties().alignment().change(Alignment.BONTARIAN);
        assertNotNull(service.aggressor(player, map.get(138)));
    }

    @Test
    void ignoredPlayer() throws Exception {
        dataSet.setMonsterAggressionDistance(31, 2).setMonsterAggressionDistance(34, 2);
        loadMap();

        assertTrue(service.canBeAttacked(player.player()));

        service.setCanBeAttacked(player.player(), false);
        assertFalse(service.canBeAttacked(player.player()));
        assertNull(service.aggressor(player, map.get(138)));

        service.setCanBeAttacked(player.player(), true);
        assertTrue(service.canBeAttacked(player.player()));
        assertEquals(map.get(123), service.aggressor(player, map.get(138)).cell());
    }

    @Test
    void onMapLoadedShouldRegisterListener() throws Exception {
        loadMap();
        service.listeners()[0].on(new MapLoaded(map));

        assertTrue(map.dispatcher().has(LaunchAggressiveMonsterFight.class));
    }

    private void loadMap() throws Exception {
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, 123, 1));
        map = container.get(ExplorationMapService.class).load(10340);
    }
}
