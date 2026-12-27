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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.monster.group.generator;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupData;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.monster.archmonster.ArchmonsterService;
import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Generate a random monster group
 *
 * - A random group size will be choose
 * - For each monster, a random one is choose from group data
 * - All the monsters of the group have the alignment of the first one : the aligned guards (bontarian or brakmarian)
 *   of a group data are never mixed with each other or with the not aligned monsters
 * - Into a bontarian or brakmarian territory, the guards of the enemy alignment are not generated :
 *   the guards defend the owner of the territory
 */
public final class RandomMonsterListGenerator implements MonsterListGenerator {
    private static final int[][] SIZE_PROBABILITIES = new int[][] {
        {50, 50},
        {33, 34, 33},
        {22, 26, 26, 26},
        {15, 20, 25, 25, 15},
        {10, 15, 20, 20, 20, 15},
        {9, 11, 15, 20, 20, 16, 9},
        {9, 11, 13, 17, 17, 13, 11, 9},
    };

    private final MonsterService service;
    private final @Nullable ArchmonsterService archmonsters;
    private final RandomUtil random;

    public RandomMonsterListGenerator(MonsterService service) {
        this(service, null);
    }

    /**
     * @param service The monster service
     * @param archmonsters The archmonster service. If null, archmonsters and wanted monsters are handled as normal monsters
     */
    public RandomMonsterListGenerator(MonsterService service, @Nullable ArchmonsterService archmonsters) {
        this.service = service;
        this.archmonsters = archmonsters;
        this.random = new RandomUtil();
    }

    @Override
    public List<Monster> generate(MonsterGroupData data) {
        return generate(data, Alignment.NONE);
    }

    @Override
    public List<Monster> generate(MonsterGroupData data, Alignment territory) {
        final int size = groupSize(data.maxSize());
        final List<Monster> monsters = new ArrayList<>(size);

        final ArchmonsterService archmonsters = this.archmonsters;
        final List<MonsterGroupData.Monster> normal = new ArrayList<>();
        final List<MonsterGroupData.Monster> archis = new ArrayList<>();

        for (MonsterGroupData.Monster monsterData : data.monsters()) {
            if (archmonsters != null && service.load(monsterData.id()).all().get(0).unique()) {
                archis.add(monsterData);
            } else {
                normal.add(monsterData);
            }
        }

        // Only archmonsters : the group cannot be generated without them
        if (normal.isEmpty()) {
            normal.addAll(archis);
            archis.clear();
        }

        final Monster first = monster(territoryMonsters(normal, territory));
        final List<MonsterGroupData.Monster> candidates = sameAlignment(normal, first.alignment());
        final List<MonsterGroupData.Monster> archiCandidates = sameAlignment(archis, first.alignment());

        monsters.add(first);

        for (int i = size - 1; i > 0; --i) {
            monsters.add(monster(candidates));
        }

        if (archmonsters != null && !archiCandidates.isEmpty()) {
            addArchmonster(archmonsters, archiCandidates, monsters);
        }

        return monsters;
    }

    @Override
    public void release(List<Monster> monsters) {
        final ArchmonsterService archmonsters = this.archmonsters;

        if (archmonsters == null) {
            return;
        }

        for (Monster monster : monsters) {
            if (monster.unique()) {
                archmonsters.release(monster.id());
            }
        }
    }

    /**
     * Replace a random monster of the group by an available archmonster, with the configured chance
     * Only one archmonster can be added to the group
     */
    private void addArchmonster(ArchmonsterService archmonsters, List<MonsterGroupData.Monster> archis, List<Monster> monsters) {
        if (monsters.isEmpty() || random.rand(1, 100) > archmonsters.chance()) {
            return;
        }

        for (MonsterGroupData.Monster archi : random.shuffle(archis)) {
            if (archmonsters.spawn(archi.id())) {
                monsters.set(random.nextInt(monsters.size()), service.load(archi.id()).random(archi.level()));
                return;
            }
        }
    }

    /**
     * Remove the monsters of the enemy alignment of a bontarian or brakmarian territory
     * If all the monsters are removed, the monsters are kept as is
     */
    private List<MonsterGroupData.Monster> territoryMonsters(List<MonsterGroupData.Monster> monsters, Alignment territory) {
        if (territory != Alignment.BONTARIAN && territory != Alignment.BRAKMARIAN) {
            return monsters;
        }

        final Alignment enemy = territory == Alignment.BONTARIAN ? Alignment.BRAKMARIAN : Alignment.BONTARIAN;
        final List<MonsterGroupData.Monster> filtered = new ArrayList<>(monsters.size());

        for (MonsterGroupData.Monster monsterData : monsters) {
            if (service.load(monsterData.id()).all().get(0).alignment() != enemy) {
                filtered.add(monsterData);
            }
        }

        return filtered.isEmpty() ? monsters : filtered;
    }

    /**
     * Filter the monsters of the group data having the given alignment
     */
    private List<MonsterGroupData.Monster> sameAlignment(List<MonsterGroupData.Monster> monsters, Alignment alignment) {
        final List<MonsterGroupData.Monster> filtered = new ArrayList<>(monsters.size());

        for (MonsterGroupData.Monster monsterData : monsters) {
            if (service.load(monsterData.id()).all().get(0).alignment() == alignment) {
                filtered.add(monsterData);
            }
        }

        return filtered;
    }

    /**
     * Get a random group size from the maximal size
     */
    private @Positive int groupSize(@NonNegative int maxSize) {
        if (maxSize == 0) {
            maxSize = SIZE_PROBABILITIES.length + 2;
        } else if (maxSize == 1) {
            return 1;
        }

        // size - 2 because size 0 do not exists, and size 1 has no randomization
        final int[] probabilities = SIZE_PROBABILITIES[Math.min(maxSize - 2, SIZE_PROBABILITIES.length - 1)];

        int dice = random.rand(1, 100);

        for (int size = 1; size <= probabilities.length; ++size) {
            dice -= probabilities[size - 1];

            if (dice <= 0) {
                return size;
            }
        }

        throw new IllegalArgumentException("Invalid group size " + maxSize);
    }

    /**
     * Select a random monster from the group data, considering the rate
     */
    private Monster monster(List<MonsterGroupData.Monster> candidates) {
        int totalRate = 0;

        for (MonsterGroupData.Monster monsterData : candidates) {
            totalRate += monsterData.rate();
        }

        int value = random.nextInt(Asserter.assertPositive(totalRate));

        for (MonsterGroupData.Monster monsterData : candidates) {
            value -= monsterData.rate();

            if (value < 0) {
                return service.load(monsterData.id()).random(monsterData.level());
            }
        }

        throw new IllegalArgumentException("Invalid group monsters");
    }
}
