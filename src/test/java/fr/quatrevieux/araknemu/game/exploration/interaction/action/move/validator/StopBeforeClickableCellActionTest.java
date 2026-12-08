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
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.world.entity.environment.MapTrigger;
import fr.quatrevieux.araknemu.data.world.repository.environment.MapTriggerRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionQueue;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.Move;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.Adjacency;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.MapTriggerService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellActionFactory;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.guild.GuildCreationPedestal;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildCreationDialog;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

class StopBeforeClickableCellActionTest extends GameBaseCase {
    private StopBeforeClickableCellAction validator;
    private ExplorationPlayer player;
    private ExplorationMap map;
    private ExplorationMapCell object;
    private ExplorationMapCell front;
    private ExplorationMapCell start;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
        ;
        dataSet
            .pushMaps()
            .pushAreas()
            .pushSubAreas()
        ;

        map = container.get(ExplorationMapService.class).load(10340);

        // Find a non-walkable cell, with a walkable cell at east, which also has a walkable cell at east
        for (int cell = 0; cell < map.size() - 2; ++cell) {
            if (!map.get(cell).walkable() && map.get(cell + 1).walkable() && map.get(cell + 2).walkable() && Adjacency.adjacent(map.get(cell), map.get(cell + 1))) {
                object = map.get(cell);
                front = map.get(cell + 1);
                start = map.get(cell + 2);
                break;
            }
        }

        dataSet.pushTrigger(new MapTrigger(10340, object.id(), GuildCreationPedestal.ACTION_ID, "", "-1"));

        player = explorationPlayer();
        player.changeMap(map, start.id());

        // The triggers of the map are already loaded (without the pedestal) : use a new service
        validator = new StopBeforeClickableCellAction(new MapTriggerService(container.get(MapTriggerRepository.class), container.get(CellActionFactory.class)));
        requestStack.clear();
    }

    private Path<ExplorationMapCell> path(ExplorationMapCell... cells) {
        PathStep<ExplorationMapCell>[] steps = new PathStep[cells.length];

        for (int i = 0; i < cells.length; ++i) {
            steps[i] = new PathStep<>(cells[i], Direction.WEST);
        }

        return new Path<>(new Decoder<>(map), Arrays.asList(steps));
    }

    @Test
    void objectCellIsNotWalkable() {
        assertFalse(map.get(object.id()).walkable());
    }

    @Test
    void moveOnStandardCell() {
        Path<ExplorationMapCell> path = path(start, front);
        Move move = new Move(player, path, new PathValidator[] {validator});

        assertSame(path, validator.validate(move, path));
    }

    @Test
    void clickOnObjectStopsBeforeAndPerformsOnArrival() {
        Move move = new Move(player, path(start, front, object), new PathValidator[] {validator, new ValidateWalkable()});
        move.start(new ActionQueue());

        requestStack.assertNotContainsPrefix("Im");

        move.end();

        assertEquals(front, player.cell());
        requestStack.assertLast(new Error(GuildCreationDialog.MISSING_ITEM_ERROR));
    }

    @Test
    void clickOnObjectWhenAlreadyInFront() {
        player.leave();
        player.changeMap(map, front.id());
        requestStack.clear();

        Move move = new Move(player, path(front, object), new PathValidator[] {validator, new ValidateWalkable()});
        move.start(new ActionQueue());

        assertEquals(front, player.cell());
        requestStack.assertLast(new Error(GuildCreationDialog.MISSING_ITEM_ERROR));
    }

    @Test
    void moveNextToTheObjectDoesNotPerform() {
        Move move = new Move(player, path(start, front), new PathValidator[] {validator, new ValidateWalkable()});
        move.start(new ActionQueue());
        move.end();

        assertEquals(front, player.cell());
        requestStack.assertNotContainsPrefix("Im");
    }

    @Test
    void stoppedBeforeTheObjectDoesNotPerform() {
        Move move = new Move(player, path(start, front, object), new PathValidator[] {validator, new ValidateWalkable()});
        move.start(new ActionQueue());
        move.cancel(String.valueOf(start.id()));

        requestStack.assertNotContainsPrefix("Im");
    }
}
