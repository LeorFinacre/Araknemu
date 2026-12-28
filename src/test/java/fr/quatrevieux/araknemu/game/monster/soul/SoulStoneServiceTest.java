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

package fr.quatrevieux.araknemu.game.monster.soul;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.monster.environment.MonsterEnvironmentService;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroupFactory;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SoulStoneServiceTest extends GameBaseCase {
    private SoulStoneService service;
    private ExplorationPlayer player;
    private List<Monster> monsters;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushMonsterSpells()
            .pushMonsterTemplates()
            .pushItemTemplate(new ItemTemplate(7010, 85, "Pierre d'âme pleine", 1, Collections.emptyList(), 1, "", 0, "", 10))
        ;

        dataSet.pushItemTemplate(new ItemTemplate(10228, 85, "Gemme Spirituelle de Bouftou Royal", 1, Arrays.asList(
                new ItemTemplateEffectEntry(Effect.SOUL_STONE_MONSTER, 3, 10, 31, ""),
                new ItemTemplateEffectEntry(Effect.SOUL_STONE_MONSTER, 1, 10, 34, "")
            ), 1, "", 0, "", 10));

        player = explorationPlayer();
        player.changeMap(container.get(ExplorationMapService.class).load(10340), 123);
        service = new SoulStoneService(
            container.get(ItemService.class),
            container.get(MonsterService.class),
            container.get(MonsterGroupFactory.class),
            container.get(MonsterEnvironmentService.class),
            container.get(FightService.class),
            Collections.singleton(player.map().id())
        );

        MonsterService monsterService = container.get(MonsterService.class);
        monsters = Arrays.asList(monsterService.load(31).get(3), monsterService.load(34).get(4));
        requestStack.clear();
    }

    private List<MonsterGroup> groups() {
        return player.map().creatures().stream()
            .filter(MonsterGroup.class::isInstance)
            .map(MonsterGroup.class::cast)
            .collect(Collectors.toList())
        ;
    }

    @Test
    void defaultArenas() {
        assertEquals(8, SoulStoneService.ARENAS.size());
        assertTrue(SoulStoneService.ARENAS.contains(10131));
        assertTrue(SoulStoneService.ARENAS.contains(10138));
    }

    @Test
    void fillAndMonsters() {
        Item stone = service.fill(monsters);

        assertTrue(service.isFullStone(stone));
        assertFalse(service.isFullStone(container.get(ItemService.class).create(39)));
        assertEquals(monsters, service.monsters(stone));
        assertEquals(Effect.SOUL_STONE_MONSTER, stone.specials().get(0).effect());
        assertArrayEquals(new int[] {3, monsters.get(0).level(), 31}, stone.specials().get(0).arguments());
    }

    @Test
    void monstersShouldIgnoreUnknownMonster() {
        Item stone = container.get(ItemService.class).retrieve(7010, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.SOUL_STONE_MONSTER, 3, 10, 31, ""),
            new ItemTemplateEffectEntry(Effect.SOUL_STONE_MONSTER, 1, 10, 404, ""),
            new ItemTemplateEffectEntry(Effect.SOUL_STONE_MONSTER, 15, 10, 34, "")
        ));

        assertEquals(Collections.singletonList(monsters.get(0)), service.monsters(stone));
    }

    @Test
    void releaseOutsideArena() throws Exception {
        SoulStoneService service = new SoulStoneService(
            container.get(ItemService.class),
            container.get(MonsterService.class),
            container.get(MonsterGroupFactory.class),
            container.get(MonsterEnvironmentService.class),
            container.get(FightService.class)
        );

        assertFalse(service.release(player, service.fill(monsters)));
        assertTrue(groups().isEmpty());
        requestStack.assertLast(new Error(SoulStoneService.CONDITIONS_NOT_SATISFIED));
    }

    @Test
    void releaseOnMapWithoutFightPlaces() throws Exception {
        ExplorationPlayer other = makeOtherExplorationPlayer();
        other.changeMap(container.get(ExplorationMapService.class).load(10300), 200);

        SoulStoneService service = new SoulStoneService(
            container.get(ItemService.class),
            container.get(MonsterService.class),
            container.get(MonsterGroupFactory.class),
            container.get(MonsterEnvironmentService.class),
            container.get(FightService.class),
            Collections.singleton(10300)
        );

        assertEquals(10300, other.map().id());
        assertFalse(service.release(other, service.fill(monsters)));
        assertTrue(other.map().creatures().stream().noneMatch(MonsterGroup.class::isInstance));
    }

    @Test
    void releaseShouldPlaceTheGroupAroundThePlayerIfTheCellInFrontIsNotFree() throws Exception {
        int front = 123 + player.orientation().nextCellIncrement(player.map().dimensions().width());

        assertTrue(service.release(player, service.fill(monsters)));
        assertTrue(service.release(player, service.fill(monsters)));

        List<MonsterGroup> groups = groups();

        assertEquals(2, groups.size());
        assertEquals(front, groups.get(0).cell().id());
        assertTrue(groups.get(1).cell().id() != front);
        assertTrue(player.map().get(123).coordinate().distance(groups.get(1).cell()) <= 2);
    }

    @Test
    void releaseEmptyStone() {
        assertFalse(service.release(player, service.fill(Collections.emptyList())));
        assertTrue(groups().isEmpty());
    }

    @Test
    void release() throws Exception {
        assertTrue(service.release(player, service.fill(monsters)));

        List<MonsterGroup> groups = groups();

        assertEquals(1, groups.size());
        assertEquals(monsters, groups.get(0).monsters());
        assertEquals(123 + player.orientation().nextCellIncrement(player.map().dimensions().width()), groups.get(0).cell().id()); // In front of the player
        assertFalse(groups.get(0).capturable());
        assertTrue(groups.get(0).canBeAttackedBy(player));
        assertFalse(groups.get(0).canBeAttackedBy(makeOtherExplorationPlayer()));
    }

    @Test
    void fightReleasedGroup() throws Exception {
        assertTrue(service.release(player, service.fill(monsters)));

        MonsterGroup group = groups().get(0);
        fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap map = player.map();
        ExplorationPlayer other = makeOtherExplorationPlayer();
        other.changeMap(player.map(), 200);

        // Only the owner can attack the group
        assertNull(group.startFight(other));

        Fight fight = group.startFight(player);

        assertNotNull(fight);
        assertSame(group, fight.attachment(MonsterGroup.class));
        assertTrue(map.creatures().stream().noneMatch(MonsterGroup.class::isInstance));
    }

    @Test
    void spiritualGem() throws Exception {
        Item gem = container.get(ItemService.class).create(10228);

        assertTrue(service.isFullStone(gem));
        assertEquals(2, service.monsters(gem).size());
        assertEquals(31, service.monsters(gem).get(0).id());
        assertEquals(3, service.monsters(gem).get(0).gradeNumber());
        assertEquals(34, service.monsters(gem).get(1).id());
        assertEquals(1, service.monsters(gem).get(1).gradeNumber());

        assertTrue(service.release(player, gem));
        assertEquals(2, groups().get(0).monsters().size());
    }
}
