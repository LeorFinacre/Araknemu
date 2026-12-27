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
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.Move;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.Passage;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.PassageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ValidateWalkableWithPassagesTest extends GameBaseCase {
    private PassageService service;
    private ValidateWalkableWithPassages validator;
    private ExplorationPlayer player;
    private ExplorationMap map;
    private Move move;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        player = explorationPlayer();
        map = player.map();
        service = new PassageService(Executors.newSingleThreadScheduledExecutor());
        validator = new ValidateWalkableWithPassages(service);

        move = new Move(player, new Decoder<>(map).decode("bftdgl", map.get(279)), new PathValidator[0]);
    }

    @Test
    void withoutPassage() {
        Path<ExplorationMapCell> path = validator.validate(move, move.path());

        assertEquals(move.path().size(), path.size());
    }

    @Test
    void withoutPassageOnNonWalkableCell() {
        Move move = nonWalkableMove();

        Path<ExplorationMapCell> path = validator.validate(move, move.path());

        assertEquals(1, path.size());
    }

    @Test
    void withClosedPassageOnPath() {
        service.register(map.id(), 1, new int[0], new int[] {move.path().get(2).cell().id()}, Duration.ofSeconds(10));

        Path<ExplorationMapCell> path = validator.validate(move, move.path());

        assertEquals(2, path.size());
    }

    @Test
    void withOneWayPassageFromAnAllowedCell() {
        final int playerCell = player.cell().id();
        Passage passage = service.register(map.id(), 1, new int[0], new int[] {move.path().get(2).cell().id()}, Duration.ofSeconds(10)).oneWay(from -> from.id() == playerCell);
        passage.open(map);

        assertEquals(move.path().size(), validator.validate(move, move.path()).size());

        passage.close(map);
    }

    @Test
    void withOneWayPassageFromAForbiddenCell() {
        final int playerCell = player.cell().id();
        Passage passage = service.register(map.id(), 1, new int[0], new int[] {move.path().get(2).cell().id()}, Duration.ofSeconds(10)).oneWay(from -> from.id() != playerCell);
        passage.open(map);

        // Stopped before the passage
        assertEquals(2, validator.validate(move, move.path()).size());

        passage.close(map);
    }

    @Test
    void withOpenedPassageOnPath() {
        Passage passage = service.register(map.id(), 1, new int[0], new int[] {move.path().get(2).cell().id()}, Duration.ofSeconds(10));
        passage.open(map);

        Path<ExplorationMapCell> path = validator.validate(move, move.path());

        assertEquals(move.path().size(), path.size());
        passage.close(map);
    }

    @Test
    void withOpenedPassageShouldMakeNonWalkableCellWalkable() {
        Move move = nonWalkableMove();
        assertFalse(map.get(278).walkable());

        Passage passage = service.register(map.id(), 1, new int[0], new int[] {278}, Duration.ofSeconds(10));
        passage.open(map);

        Path<ExplorationMapCell> path = validator.validate(move, move.path());

        assertEquals(2, path.size());
        passage.close(map);
    }

    @Test
    void withClosedPassageOnOtherMap() {
        service.register(10340, 1, new int[0], new int[] {move.path().get(2).cell().id()}, Duration.ofSeconds(10));

        Path<ExplorationMapCell> path = validator.validate(move, move.path());

        assertEquals(move.path().size(), path.size());
    }

    private Move nonWalkableMove() {
        return new Move(
            player,
            new Path<ExplorationMapCell>(
                new Decoder<>(map),
                Arrays.asList(
                    new PathStep<>(map.get(279), Direction.WEST),
                    new PathStep<>(map.get(278), Direction.WEST)
                )
            ),
            new PathValidator[0]
        );
    }
}
