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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.monster.group;

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.maps.path.Decoder;
import fr.arakne.utils.maps.path.Path;
import fr.arakne.utils.maps.path.PathStep;
import fr.arakne.utils.value.Interval;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupData;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.Action;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionQueue;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.BlockingAction;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.event.CreatureMoving;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.type.PvmType;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.monster.environment.LivingMonsterGroupPosition;
import fr.quatrevieux.araknemu.game.monster.environment.MonsterEnvironmentService;
import fr.quatrevieux.araknemu.game.monster.environment.RandomCellSelector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MonsterGroupTest extends GameBaseCase {
    private MonsterGroup group;
    private LivingMonsterGroupPosition handler;
    private ExplorationMap map;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushMonsterSpells()
            .pushMonsterTemplates()
            .pushMaps()
            .pushAreas()
            .pushSubAreas()
            .setMonsterAggressionDistance(34, 3)
            .setMonsterAggressionDistance(36, 1)
        ;

        MonsterService service = container.get(MonsterService.class);

        map = container.get(ExplorationMapService.class).load(10340);
        group = new MonsterGroup(
            handler = new LivingMonsterGroupPosition(
                container.get(MonsterGroupFactory.class),
                container.get(MonsterEnvironmentService.class),
                container.get(FightService.class),
                new MonsterGroupData(3, Duration.ofMillis(60000), 4, 3, Arrays.asList(new MonsterGroupData.Monster(31, new Interval(1, 100), 1), new MonsterGroupData.Monster(34, new Interval(1, 100), 1), new MonsterGroupData.Monster(36, new Interval(1, 100), 1)), "", new Position(0, 0), false),
                new RandomCellSelector(), false
            ),
            5,
            Arrays.asList(
                service.load(31).all().get(2),
                service.load(34).all().get(3),
                service.load(36).all().get(1),
                service.load(36).all().get(5)
            ),
            Direction.WEST,
            map.get(123),
            new Position(10340, 125)
        );

        handler.populate(map);
        map.add(group);
    }

    @Test
    void values() {
        assertEquals(map.get(123), group.cell());
        assertEquals(Direction.WEST, group.orientation());
        assertCount(4, group.monsters());
        assertSame(handler, group.handler());
        assertEquals(new Position(10340, 125), group.winFightTeleportPosition());
    }

    @Test
    void bonus() {
        assertEquals(0, group.bonus());
        assertEquals(100, withSpawn(Instant.now().minus(Duration.ofHours(50))).bonus());
        assertEquals(15, new MonsterGroup(group.handler(), 7, group.monsters(), Direction.WEST, map.get(123), new Position(10340, 125), Instant.now().minus(Duration.ofHours(5)), 3, 200).bonus());
        assertEquals(10, new MonsterGroup(group.handler(), 8, group.monsters(), Direction.WEST, map.get(123), new Position(10340, 125), Instant.now().minus(Duration.ofHours(50)), 3, 10).bonus());
        assertEquals(200, withSpawn(Instant.now().minus(Duration.ofHours(300))).bonus());
        assertEquals(0, withSpawn(Instant.now().plus(Duration.ofHours(3))).bonus());
    }

    @Test
    void accelerateBonus() {
        // 10 hours at 2% per hour : 20%
        MonsterGroup group = withSpawn(Instant.now().minus(Duration.ofHours(10)).minus(Duration.ofMinutes(30)));
        assertEquals(20, group.bonus());
        assertEquals(1, group.bonusRate());

        group.accelerateBonus(2);

        // The current bonus is kept
        assertEquals(2, group.bonusRate());
        assertEquals(20, group.bonus());

        // Winning another fight does not cumulate the rate
        group.accelerateBonus(2);
        assertEquals(2, group.bonusRate());
        assertEquals(20, group.bonus());
    }

    @Test
    void accelerateBonusShouldIncreaseTwiceFaster() {
        MonsterGroup normal = withSpawn(Instant.now().minus(Duration.ofHours(5)));
        MonsterGroup accelerated = withSpawn(Instant.now().minus(Duration.ofHours(5)));

        accelerated.accelerateBonus(2);

        // setBonus rounds up to a whole number of hours : 2% per hour normally, 4% per hour after a won fight
        assertEquals(22, normal.setBonus(21));
        assertEquals(24, accelerated.setBonus(21));
    }

    @Test
    void accelerateBonusShouldNotExceedTheMaximum() {
        MonsterGroup group = withSpawn(Instant.now().minus(Duration.ofHours(300)));

        group.accelerateBonus(2);

        assertEquals(200, group.bonus());
    }

    private MonsterGroup withSpawn(Instant spawnedAt) {
        return new MonsterGroup(group.handler(), 6, group.monsters(), Direction.WEST, map.get(123), new Position(10340, 125), spawnedAt);
    }

    @Test
    void sprite() {
        assertSame(group.sprite(), group.sprite());
        assertInstanceOf(MonsterGroupSprite.class, group.sprite());
        assertEquals("123;4;0;-503;31,34,36,36;-3;1563^100,1568^100,1566^100,1566^100;4,9,2,6;-1,-1,-1;0,0,0,0;-1,-1,-1;0,0,0,0;-1,-1,-1;0,0,0,0;-1,-1,-1;0,0,0,0;", group.sprite().toString());
    }

    @Test
    void id() {
        assertEquals(-503, group.id());
    }

    @Test
    void apply() {
        Object o = new Object();
        Operation<Object> operation = Mockito.mock(Operation.class);
        Mockito.when(operation.onMonsterGroup(group)).thenReturn(o);

        assertSame(o, group.apply(operation));

        Mockito.verify(operation).onMonsterGroup(group);
    }

    @Test
    void aggressionDistanceShouldBeTheHighestMonsterDistance() {
        assertEquals(3, group.aggressionDistance());
        assertEquals(0, group.monsters().get(0).aggressionDistance());
        assertEquals(3, group.monsters().get(1).aggressionDistance());
        assertEquals(1, group.monsters().get(2).aggressionDistance());
    }

    @Test
    void startFight() throws SQLException {
        ExplorationPlayer player = explorationPlayer();
        player.changeMap(map, 123);

        Fight fight = group.startFight(player);

        assertFalse(map.creatures().contains(group));
        assertFalse(map.creatures().contains(player));

        assertCount(5, fight.fighters().all());
        assertContainsType(MonsterFighter.class, fight.fighters().all());
        assertContains(player.player().fighter(), fight.fighters().all());
        assertInstanceOf(PvmType.class, fight.type());
    }

    @Test
    void startFightShouldStopThePlayerActions() throws SQLException {
        ExplorationPlayer player = explorationPlayer();
        player.changeMap(map, 123);

        // The player joins the fight later, in the fight thread
        LivingMonsterGroupPosition handler = Mockito.mock(LivingMonsterGroupPosition.class);
        MonsterGroup group = new MonsterGroup(handler, 9, this.group.monsters(), Direction.WEST, map.get(123), new Position(10340, 125));
        Mockito.when(handler.startFight(group, player)).thenReturn(Mockito.mock(Fight.class));

        BlockingAction current = Mockito.mock(BlockingAction.class);
        Action next = Mockito.mock(Action.class);
        Mockito.doAnswer(invocation -> { invocation.<ActionQueue>getArgument(0).setPending(current); return null; }).when(current).start(Mockito.any());

        player.interactions().push(current);
        player.interactions().push(next);

        assertNotNull(group.startFight(player));
        Mockito.verify(current).cancel(null);
        assertFalse(player.interactions().busy());

        player.interactions().push(Mockito.mock(Action.class));
        Mockito.verify(next, Mockito.never()).start(Mockito.any());
    }

    @Test
    void startFightNotOnMap() throws SQLException {
        ExplorationPlayer player = explorationPlayer();
        player.changeMap(map, 123);

        map.remove(group);

        assertNull(group.startFight(player));
    }

    @Test
    void startFightAlreadyInFightShouldBeNull() throws SQLException {
        ExplorationPlayer player = explorationPlayer();
        player.changeMap(map, 123);

        assertNotNull(group.startFight(player));
        assertNull(group.startFight(player));
    }

    @Test
    void move() {
        AtomicReference<CreatureMoving> ref = new AtomicReference<>();
        map.dispatcher().add(CreatureMoving.class, ref::set);

        Path<ExplorationMapCell> path = new Path<>(
            new Decoder<>(map),
            Arrays.asList(
                new PathStep<>(map.get(123), Direction.EAST),
                new PathStep<>(map.get(138), Direction.SOUTH_EAST)
            )
        );

        group.move(path);
        assertEquals(map.get(138), group.cell());
        assertSame(group, ref.get().creature());
        assertSame(path, ref.get().path());
    }
}
