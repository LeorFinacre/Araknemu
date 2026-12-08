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
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.data.world.repository.environment.InteractiveObjectTemplateRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.Move;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObjectService;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Skill;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class StopBeforeInteractiveObjectTest extends GameBaseCase {
    private StopBeforeInteractiveObject validator;
    private ExplorationPlayer player;
    private ExplorationMap map;
    private ScheduledExecutorService executor;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        dataSet.pushInteractiveObject(new InteractiveObjectTemplate(3801, "Puits", new int[] {102}, 1500, 120000, 4));

        map = container.get(ExplorationMapService.class).load(10300);
        player = explorationPlayer();
        executor = Executors.newSingleThreadScheduledExecutor();

        validator = new StopBeforeInteractiveObject(
            new InteractiveObjectService(container.get(InteractiveObjectTemplateRepository.class), executor, new Skill[0])
        );
    }

    @Override
    @AfterEach
    public void tearDown() throws fr.quatrevieux.araknemu.core.di.ContainerException {
        executor.shutdownNow();
        super.tearDown();
    }

    @Test
    void pathWithoutInteractiveObject() {
        Path<ExplorationMapCell> path = path(253, 268, 282);

        assertSame(path, validator.validate(move(path), path));
    }

    @Test
    void emptyPath() {
        Path<ExplorationMapCell> path = path(267);

        assertSame(path, validator.validate(move(path), path));
    }

    @Test
    void shouldStopBeforeTheObject() {
        Path<ExplorationMapCell> path = path(253, 252, 267);
        Path<ExplorationMapCell> validated = validator.validate(move(path), path);

        assertEquals(2, validated.size());
        assertEquals(map.get(252), validated.target());
    }

    private Move move(Path<ExplorationMapCell> path) {
        return new Move(player, path, new PathValidator[0]);
    }

    private Path<ExplorationMapCell> path(int... cells) {
        PathStep<ExplorationMapCell>[] steps = new PathStep[cells.length];

        for (int i = 0; i < cells.length; ++i) {
            steps[i] = new PathStep<>(map.get(cells[i]), Direction.WEST);
        }

        return new Path<>(new Decoder<>(map), Arrays.asList(steps));
    }
}
