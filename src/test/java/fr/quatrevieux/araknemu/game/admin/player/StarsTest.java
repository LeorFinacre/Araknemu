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

package fr.quatrevieux.araknemu.game.admin.player;

import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupPosition;
import fr.quatrevieux.araknemu.game.admin.CommandTestCase;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import fr.quatrevieux.araknemu.network.game.out.game.ReplaceSprite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StarsTest extends CommandTestCase {
    private ExplorationMap map;
    private MonsterGroup group;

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
        ;

        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, 123, 1));
        map = container.get(ExplorationMapService.class).load(10340);
        explorationPlayer().changeMap(map, 200);

        group = map.apply(new Operation<MonsterGroup>() {
            @Override
            public MonsterGroup onMonsterGroup(MonsterGroup monsterGroup) {
                return monsterGroup;
            }
        });

        command = new Stars(gamePlayer(true));
    }

    @Test
    void display() throws Exception {
        execute("stars");

        assertOutputContains("Group " + group.id() + " on cell " + group.cell().id() + ": 0%");
    }

    @Test
    void change() throws Exception {
        requestStack.clear();
        execute("stars", "100");

        assertOutputContains("Group " + group.id() + " on cell " + group.cell().id() + ": 100%");
        assertEquals(100, group.bonus());
        requestStack.assertOne(new ReplaceSprite(group.sprite()));
    }

    @Test
    void shouldBeRoundedUpAndCapped() throws Exception {
        execute("stars", "51");
        assertEquals(52, group.bonus());

        execute("stars", "1000");
        assertEquals(200, group.bonus());

        execute("stars", "0");
        assertEquals(0, group.bonus());
    }

    @Test
    void notExploring() throws Exception {
        session.setExploration(null);

        execute("stars", "100");

        assertOutput("The player must be exploring");
    }

    @Test
    void noMonsterGroup() throws Exception {
        explorationPlayer().changeMap(container.get(ExplorationMapService.class).load(10540), 200);

        execute("stars", "100");

        assertOutput("There is no monster group on the map 10540");
    }
}
