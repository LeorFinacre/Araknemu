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

package fr.quatrevieux.araknemu.game.listener.map.monster;

import fr.quatrevieux.araknemu.data.world.entity.environment.MapTrigger;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupPosition;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.event.PlayerMoveFinished;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.type.PvmType;
import fr.quatrevieux.araknemu.game.monster.aggression.MonsterAggressionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LaunchAggressiveMonsterFightTest extends GameBaseCase {
    private LaunchAggressiveMonsterFight listener;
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
            .setMonsterAggressionDistance(31, 2)
            .setMonsterAggressionDistance(34, 2)
        ;

        dataSet.pushTrigger(new MapTrigger(10340, 152, 0, "10300,123", ""));
        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, 123, 1));
        map = container.get(ExplorationMapService.class).load(10340);

        listener = new LaunchAggressiveMonsterFight(service = new MonsterAggressionService());
        player = explorationPlayer();
    }

    @Test
    void outsideAggressionArea() {
        player.changeMap(map, 166);
        listener.on(new PlayerMoveFinished(player, map.get(166)));

        assertTrue(map.creatures().contains(player));
        assertFalse(player.player().isFighting());
    }

    @Test
    void insideAggressionAreaShouldStartFight() {
        player.changeMap(map, 138);
        listener.on(new PlayerMoveFinished(player, map.get(138)));

        assertFalse(map.creatures().contains(player));
        assertTrue(player.player().isFighting());
        assertInstanceOf(PvmType.class, player.player().fighter().fight().type());
    }

    @Test
    void ignoredPlayer() {
        service.setCanBeAttacked(player.player(), false);
        player.changeMap(map, 138);
        listener.on(new PlayerMoveFinished(player, map.get(138)));

        assertTrue(map.creatures().contains(player));
        assertFalse(player.player().isFighting());
    }

    @Test
    void onTriggerCellShouldBeIgnored() {
        player.changeMap(map, 152);
        listener.on(new PlayerMoveFinished(player, map.get(152)));

        assertFalse(player.player().isFighting());
    }

    @Test
    void playerNotOnMapShouldBeIgnored() throws Exception {
        // The player is on the map 10300
        listener.on(new PlayerMoveFinished(player, map.get(138)));

        assertFalse(player.player().isFighting());
    }
}
