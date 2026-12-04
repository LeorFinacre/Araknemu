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
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.Move;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.monster.aggression.MonsterAggressionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StopOnAggressiveMonstersTest extends GameBaseCase {
    private StopOnAggressiveMonsters validator;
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

        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, 123, 1));
        map = container.get(ExplorationMapService.class).load(10340);
        player = explorationPlayer();
        player.changeMap(map, 181);

        validator = new StopOnAggressiveMonsters(service = new MonsterAggressionService());
    }

    @Test
    void shouldStopOnFirstCellInsideAggressionArea() {
        Path<ExplorationMapCell> path = validator.validate(move(181, 166, 152, 138), path(181, 166, 152, 138));

        assertEquals(3, path.size());
        assertEquals(map.get(152), path.target());
    }

    @Test
    void pathOutsideAggressionArea() {
        Path<ExplorationMapCell> path = validator.validate(move(181, 166, 167), path(181, 166, 167));

        assertEquals(3, path.size());
        assertEquals(map.get(167), path.target());
    }

    @Test
    void shouldIgnoreTheFirstCell() {
        player.move(map.get(152), Direction.WEST);

        Path<ExplorationMapCell> path = validator.validate(move(152, 166, 181), path(152, 166, 181));

        assertEquals(3, path.size());
    }

    @Test
    void ignoredPlayer() {
        service.setCanBeAttacked(player.player(), false);

        Path<ExplorationMapCell> path = validator.validate(move(181, 166, 152, 138), path(181, 166, 152, 138));

        assertEquals(4, path.size());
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
