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

import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupData;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.monster.archmonster.ArchmonsterService;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Generate a fixed monster group
 * The only randomization is the monster level
 * All monsters of the data will be generated, excepted the archmonsters which are already alive:
 * only one archmonster of each species can be alive on the server
 */
public final class FixedMonsterListGenerator implements MonsterListGenerator {
    private final MonsterService service;
    private final @Nullable ArchmonsterService archmonsters;

    /**
     * @param service The monster service
     * @param archmonsters The archmonster service. If null, archmonsters are handled as normal monsters
     */
    public FixedMonsterListGenerator(MonsterService service, @Nullable ArchmonsterService archmonsters) {
        this.service = service;
        this.archmonsters = archmonsters;
    }

    public FixedMonsterListGenerator(MonsterService service) {
        this(service, null);
    }

    @Override
    public List<Monster> generate(MonsterGroupData data) {
        final List<Monster> monsters = new ArrayList<>(data.monsters().size());
        final List<Monster> unavailableArchmonsters = new ArrayList<>();

        for (MonsterGroupData.Monster monster : data.monsters()) {
            for (int i = 0; i < monster.rate(); ++i) {
                final Monster generated = service.load(monster.id()).random(monster.level());

                if (available(generated)) {
                    monsters.add(generated);
                } else {
                    unavailableArchmonsters.add(generated);
                }
            }
        }

        // Only archmonsters : the group cannot be generated without them
        if (monsters.isEmpty()) {
            return unavailableArchmonsters;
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
            if (monster.archmonster()) {
                archmonsters.release(monster.id());
            }
        }
    }

    /**
     * Check if the monster can be added to the group, and mark the archmonster as alive
     */
    private boolean available(Monster monster) {
        final ArchmonsterService archmonsters = this.archmonsters;

        return archmonsters == null || !monster.archmonster() || archmonsters.spawn(monster.id());
    }
}
