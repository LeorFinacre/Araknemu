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

package fr.quatrevieux.araknemu.game.monster.group.generator;

import fr.arakne.utils.value.Interval;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupData;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.monster.archmonster.ArchmonsterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomMonsterListGeneratorTest  extends GameBaseCase {
    private RandomMonsterListGenerator generator;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushMonsterTemplates()
            .pushMonsterGroups()
            .pushMonsterSpells()
        ;

        generator = new RandomMonsterListGenerator(container.get(MonsterService.class));
    }

    @Test
    void archmonsterShouldNotBeDrawnWithoutChance() throws Exception {
        dataSet.pushArchmonster();
        generator = new RandomMonsterListGenerator(container.get(MonsterService.class), new ArchmonsterService(0, Duration.ZERO, Duration.ZERO));

        for (int i = 0; i < 100; ++i) {
            assertTrue(generator.generate(withArchmonster()).stream().noneMatch(Monster::archmonster));
        }
    }

    @Test
    void archmonsterShouldBeUniqueAndReleased() throws Exception {
        dataSet.pushArchmonster();
        ArchmonsterService archmonsters = new ArchmonsterService(100, Duration.ZERO, Duration.ZERO);
        generator = new RandomMonsterListGenerator(container.get(MonsterService.class), archmonsters);

        List<Monster> monsters = generator.generate(withArchmonster());

        assertEquals(1, monsters.stream().filter(Monster::archmonster).count());
        assertFalse(archmonsters.available(2343));

        for (int i = 0; i < 50; ++i) {
            assertTrue(generator.generate(withArchmonster()).stream().noneMatch(Monster::archmonster));
        }

        generator.release(monsters);

        assertTrue(archmonsters.available(2343));
        assertEquals(1, generator.generate(withArchmonster()).stream().filter(Monster::archmonster).count());
    }

    @Test
    void wantedMonsterShouldBeUnique() throws Exception {
        dataSet.pushWantedMonster();
        ArchmonsterService archmonsters = new ArchmonsterService(100, Duration.ZERO, Duration.ZERO);
        generator = new RandomMonsterListGenerator(container.get(MonsterService.class), archmonsters);

        List<Monster> monsters = generator.generate(withArchmonster());

        assertEquals(1, monsters.stream().filter(Monster::unique).count());
        assertTrue(monsters.stream().noneMatch(Monster::archmonster));
        assertTrue(generator.generate(withArchmonster()).stream().noneMatch(Monster::unique));

        generator.release(monsters);
        assertTrue(archmonsters.available(2343));
    }

    private MonsterGroupData withArchmonster() {
        return new MonsterGroupData(1, Duration.ZERO, 8, 1, Arrays.asList(new MonsterGroupData.Monster(31, new Interval(1, 100), 1), new MonsterGroupData.Monster(2343, new Interval(1, 100), 1)), "", new Position(0, 0), false);
    }

    @Test
    void monstersOfASingleAlignment() throws Exception {
        dataSet.setMonsterAlignment(31, 1).setMonsterAlignment(34, 2);

        MonsterGroupData data = new MonsterGroupData(1, Duration.ZERO, 8, 1, Arrays.asList(
            new MonsterGroupData.Monster(31, new Interval(1, 100), 1),
            new MonsterGroupData.Monster(34, new Interval(1, 100), 1),
            new MonsterGroupData.Monster(36, new Interval(1, 100), 1)
        ), "", new Position(0, 0), false);

        Set<Alignment> alignments = new HashSet<>();

        for (int i = 0; i < 200; ++i) {
            List<Monster> monsters = generator.generate(data);
            Alignment alignment = monsters.get(0).alignment();

            assertTrue(monsters.stream().allMatch(monster -> monster.alignment() == alignment));
            alignments.add(alignment);
        }

        assertEquals(EnumSet.of(Alignment.NONE, Alignment.BONTARIAN, Alignment.BRAKMARIAN), alignments);
    }

    @Test
    void guardsOfTheTerritoryOwner() throws Exception {
        dataSet.setMonsterAlignment(31, 1).setMonsterAlignment(34, 2);

        MonsterGroupData data = new MonsterGroupData(1, Duration.ZERO, 8, 1, Arrays.asList(
            new MonsterGroupData.Monster(31, new Interval(1, 100), 1),
            new MonsterGroupData.Monster(34, new Interval(1, 100), 1),
            new MonsterGroupData.Monster(36, new Interval(1, 100), 1)
        ), "", new Position(0, 0), false);

        Set<Alignment> bontarian = new HashSet<>();
        Set<Alignment> brakmarian = new HashSet<>();
        Set<Alignment> neutral = new HashSet<>();

        for (int i = 0; i < 200; ++i) {
            generator.generate(data, Alignment.BONTARIAN).forEach(monster -> bontarian.add(monster.alignment()));
            generator.generate(data, Alignment.BRAKMARIAN).forEach(monster -> brakmarian.add(monster.alignment()));
            generator.generate(data, Alignment.NEUTRAL).forEach(monster -> neutral.add(monster.alignment()));
        }

        assertEquals(EnumSet.of(Alignment.NONE, Alignment.BONTARIAN), bontarian);
        assertEquals(EnumSet.of(Alignment.NONE, Alignment.BRAKMARIAN), brakmarian);
        assertEquals(EnumSet.of(Alignment.NONE, Alignment.BONTARIAN, Alignment.BRAKMARIAN), neutral);

        // Only enemy guards : kept
        MonsterGroupData onlyEnemies = new MonsterGroupData(1, Duration.ZERO, 8, 1, Arrays.asList(new MonsterGroupData.Monster(34, new Interval(1, 100), 1)), "", new Position(0, 0), false);
        assertTrue(generator.generate(onlyEnemies, Alignment.BONTARIAN).stream().allMatch(monster -> monster.alignment() == Alignment.BRAKMARIAN));
    }

    @Test
    void groupSize1() {
        MonsterGroupData data = new MonsterGroupData(1, Duration.ZERO, 1, 1, Arrays.asList(new MonsterGroupData.Monster(31, new Interval(3, 3), 1)), "", new Position(0, 0), false);

        assertCount(1, generator.generate(data));
    }

    @Test
    void groupSize2() {
        Map<Integer, Integer> counts = countsForMaxSize(2);

        assertBetween(480, 520, counts.get(1));
        assertBetween(480, 520, counts.get(2));
    }

    @Test
    void groupSize3() {
        Map<Integer, Integer> counts = countsForMaxSize(3);

        assertBetween(320, 345, counts.get(1));
        assertBetween(320, 345, counts.get(2));
        assertBetween(320, 345, counts.get(3));
    }

    @Test
    void groupSize4() {
        Map<Integer, Integer> counts = countsForMaxSize(4);

        assertBetween(210, 230, counts.get(1));
        assertBetween(250, 270, counts.get(2));
        assertBetween(250, 270, counts.get(3));
        assertBetween(250, 270, counts.get(4));
    }

    @Test
    void groupSize5() {
        Map<Integer, Integer> counts = countsForMaxSize(5);

        assertBetween(140, 170, counts.get(1));
        assertBetween(190, 210, counts.get(2));
        assertBetween(240, 260, counts.get(3));
        assertBetween(240, 260, counts.get(4));
        assertBetween(140, 160, counts.get(5));
    }

    @Test
    void groupSize6() {
        Map<Integer, Integer> counts = countsForMaxSize(6);

        assertBetween(90, 110, counts.get(1));
        assertBetween(140, 160, counts.get(2));
        assertBetween(190, 215, counts.get(3));
        assertBetween(190, 215, counts.get(4));
        assertBetween(190, 215, counts.get(5));
        assertBetween(140, 160, counts.get(6));
    }

    @Test
    void groupSize7() {
        Map<Integer, Integer> counts = countsForMaxSize(7);

        assertBetween(80, 105, counts.get(1));
        assertBetween(100, 120, counts.get(2));
        assertBetween(120, 160, counts.get(3));
        assertBetween(190, 215, counts.get(4));
        assertBetween(190, 215, counts.get(5));
        assertBetween(150, 175, counts.get(6));
        assertBetween(80, 100, counts.get(7));
    }

    @Test
    void groupSize8() {
        Map<Integer, Integer> counts = countsForMaxSize(8);

        assertBetween(80, 100, counts.get(1));
        assertBetween(100, 120, counts.get(2));
        assertBetween(120, 140, counts.get(3));
        assertBetween(160, 180, counts.get(4));
        assertBetween(160, 180, counts.get(5));
        assertBetween(120, 140, counts.get(6));
        assertBetween(100, 125, counts.get(7));
        assertBetween(80, 100, counts.get(8));
    }

    @Test
    void groupSize0() {
        Map<Integer, Integer> counts = countsForMaxSize(0);

        assertBetween(80, 100, counts.get(1));
        assertBetween(100, 120, counts.get(2));
        assertBetween(120, 140, counts.get(3));
        assertBetween(160, 180, counts.get(4));
        assertBetween(160, 180, counts.get(5));
        assertBetween(120, 140, counts.get(6));
        assertBetween(100, 125, counts.get(7));
        assertBetween(80, 100, counts.get(8));
    }

    @Test
    void rate() {
        MonsterGroupData data = new MonsterGroupData(1, Duration.ZERO, 1, 1, Arrays.asList(new MonsterGroupData.Monster(31, new Interval(0, 100), 2), new MonsterGroupData.Monster(34, new Interval(0, 100), 1)), "", new Position(0, 0), false);

        Map<Integer, Integer> idsCounts = new HashMap<>();

        for (int i = 0; i < 100; ++i) {
            int id = generator.generate(data).get(0).id();

            idsCounts.put(id, idsCounts.getOrDefault(id, 0) + 1);
        }

        assertBetween(56, 76, idsCounts.get(31));
        assertBetween(23, 43, idsCounts.get(34));
    }

    private Map<Integer, Integer> countsForMaxSize(int maxSize) {
        MonsterGroupData data = new MonsterGroupData(1, Duration.ZERO, maxSize, 1, Arrays.asList(new MonsterGroupData.Monster(31, new Interval(3, 3), 1)), "", new Position(0, 0), false);

        Map<Integer, Integer> counts = new HashMap<>();

        for (int i = 0; i < 1000; ++i) {
            int count = generator.generate(data).size();

            counts.put(count, counts.getOrDefault(count, 0) + 1);
        }

        return counts;
    }
}
