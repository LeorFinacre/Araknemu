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

import fr.quatrevieux.araknemu.data.world.repository.monster.MonsterGroupDataRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.monster.archmonster.ArchmonsterService;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupData;
import fr.arakne.utils.value.Interval;
import fr.quatrevieux.araknemu.data.value.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FixedMonsterListGeneratorTest extends GameBaseCase {
    private FixedMonsterListGenerator generator;
    private MonsterGroupDataRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushMonsterTemplates()
            .pushMonsterGroups()
            .pushMonsterSpells()
        ;

        repository = container.get(MonsterGroupDataRepository.class);
        generator = new FixedMonsterListGenerator(container.get(MonsterService.class));
    }

    @Test
    void generate() {
        List<Monster> monsters = generator.generate(repository.get(1));

        assertCount(2, monsters);
        assertArrayEquals(new int[] {31, 34}, monsters.stream().mapToInt(Monster::id).toArray());
        assertBetween(2, 6, monsters.get(0).level());
        assertEquals(10, monsters.get(1).level());
    }

    @Test
    void generateShouldUseRateAsMultiplier() {
        List<Monster> monsters = generator.generate(repository.get(4));

        assertCount(6, monsters);
        assertArrayEquals(new int[] {31, 31, 34, 34, 34, 34}, monsters.stream().mapToInt(Monster::id).toArray());
    }

    @Test
    void archmonsterShouldBeUniqueAndReleased() throws Exception {
        dataSet.pushArchmonster();
        ArchmonsterService archmonsters = new ArchmonsterService(100, Duration.ZERO, Duration.ZERO);
        generator = new FixedMonsterListGenerator(container.get(MonsterService.class), archmonsters);

        List<Monster> first = generator.generate(withArchmonster());

        assertArrayEquals(new int[] {31, 2343}, first.stream().mapToInt(Monster::id).toArray());
        assertFalse(archmonsters.available(2343));

        List<Monster> second = generator.generate(withArchmonster());

        assertArrayEquals(new int[] {31}, second.stream().mapToInt(Monster::id).toArray());

        generator.release(first);

        assertTrue(archmonsters.available(2343));
        assertArrayEquals(new int[] {31, 2343}, generator.generate(withArchmonster()).stream().mapToInt(Monster::id).toArray());
    }

    @Test
    void onlyArchmonsterAlreadyAliveShouldBeGenerated() throws Exception {
        dataSet.pushArchmonster();
        ArchmonsterService archmonsters = new ArchmonsterService(100, Duration.ZERO, Duration.ZERO);
        generator = new FixedMonsterListGenerator(container.get(MonsterService.class), archmonsters);

        MonsterGroupData data = new MonsterGroupData(1, Duration.ZERO, 0, 1, Arrays.asList(new MonsterGroupData.Monster(2343, new Interval(1, 100), 1)), "", new Position(0, 0), false);

        assertEquals(1, generator.generate(data).size());
        assertEquals(1, generator.generate(data).size());
    }

    private MonsterGroupData withArchmonster() {
        return new MonsterGroupData(1, Duration.ZERO, 0, 1, Arrays.asList(new MonsterGroupData.Monster(31, new Interval(1, 100), 1), new MonsterGroupData.Monster(2343, new Interval(1, 100), 1)), "", new Position(0, 0), false);
    }
}
