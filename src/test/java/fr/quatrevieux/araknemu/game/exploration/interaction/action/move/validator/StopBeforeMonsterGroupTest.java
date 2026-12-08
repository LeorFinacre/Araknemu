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

package fr.quatrevieux.araknemu.game.exploration.interaction.action.move.validator;

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.maps.path.Decoder;
import fr.arakne.utils.maps.path.Path;
import fr.arakne.utils.maps.path.PathStep;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupPosition;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionQueue;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.Move;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StopBeforeMonsterGroupTest extends GameBaseCase {
    private StopBeforeMonsterGroup validator;
    private ExplorationPlayer player;
    private ExplorationMap map;
    private MonsterGroup group;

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

        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, 123, 1));
        map = container.get(ExplorationMapService.class).load(10340);
        player = explorationPlayer();
        player.changeMap(map, 181);

        group = map.apply(new Operation<MonsterGroup>() {
            @Override
            public MonsterGroup onMonsterGroup(MonsterGroup monsterGroup) {
                return monsterGroup;
            }
        });

        validator = new StopBeforeMonsterGroup();
    }

    @Test
    void pathWithoutMonsterGroup() {
        Path<ExplorationMapCell> path = validator.validate(move(181, 166, 167), path(181, 166, 167));

        assertEquals(3, path.size());
        assertEquals(map.get(167), path.target());
    }

    @Test
    void shouldStopBeforeTheGroupAndStartFightOnArrival() {
        Move move = new Move(player, path(181, 166, 152, group.cell().id()), new PathValidator[] {validator});

        move.start(new ActionQueue());
        assertFalse(player.player().isFighting());

        move.end();

        assertEquals(152, player.player().position().cell());
        assertTrue(player.player().isFighting());
    }

    @Test
    void alreadyNextToTheGroupShouldStartFightImmediately() {
        player.move(map.get(152), Direction.WEST);

        new Move(player, path(152, group.cell().id()), new PathValidator[] {validator}).start(new ActionQueue());

        assertEquals(152, player.player().position().cell());
        assertTrue(player.player().isFighting());
    }

    @Test
    void groupMovedShouldNotStartFight() {
        Move move = new Move(player, path(181, 166, 152, group.cell().id()), new PathValidator[] {validator});

        move.start(new ActionQueue());
        group.move(new Path<>(new Decoder<>(map), Arrays.asList(new PathStep<>(group.cell(), Direction.WEST), new PathStep<>(map.get(300), Direction.WEST))));
        move.end();

        assertEquals(152, player.player().position().cell());
        assertFalse(player.player().isFighting());
    }

    @Test
    void cancelledMoveShouldNotStartFight() {
        Move move = new Move(player, path(181, 166, 152, group.cell().id()), new PathValidator[] {validator});

        move.start(new ActionQueue());
        move.cancel("166");

        assertFalse(player.player().isFighting());
    }

    private Move move(int... cells) {
        return new Move(player, path(cells), new PathValidator[0]);
    }

    private Path<ExplorationMapCell> path(int... cells) {
        PathStep<ExplorationMapCell>[] steps = new PathStep[cells.length];

        for (int i = 0; i < cells.length; ++i) {
            steps[i] = new PathStep<>(map.get(cells[i]), Direction.WEST);
        }

        return new Path<>(new Decoder<>(map), Arrays.asList(steps));
    }
}
