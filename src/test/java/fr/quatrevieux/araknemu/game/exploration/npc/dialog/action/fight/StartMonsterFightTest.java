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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.fight;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.dialog.NpcDialog;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.type.PvmType;
import fr.quatrevieux.araknemu.game.monster.GradeSet;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroupFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartMonsterFightTest extends GameBaseCase {
    private ExplorationPlayer player;
    private StartMonsterFight.Factory factory;
    private MonsterService monsterService;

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
        ;

        monsterService = container.get(MonsterService.class);
        factory = new StartMonsterFight.Factory(monsterService, container.get(MonsterGroupFactory.class), container.get(FightService.class));
        player = explorationPlayer();
        player.changeMap(container.get(ExplorationMapService.class).load(10340), 123);

        requestStack.clear();
    }

    @Test
    void factory() {
        assertEquals("FIGHT", factory.type());
        assertInstanceOf(StartMonsterFight.class, factory.create(new ResponseAction(1, "FIGHT", "36")));
        assertInstanceOf(StartMonsterFight.class, factory.create(new ResponseAction(1, "FIGHT", "36,2; 31")));
    }

    @Test
    void check() {
        assertTrue(factory.create(new ResponseAction(1, "FIGHT", "36")).check(player));

        player.player().properties().energy().remove(10000);

        assertFalse(factory.create(new ResponseAction(1, "FIGHT", "36")).check(player));
    }

    @Test
    void gradeWithFixedGrade() {
        GradeSet grades = monsterService.load(36);

        assertSame(grades.all().get(1), StartMonsterFight.grade(grades, 2, 1));
        assertSame(grades.all().get(grades.all().size() - 1), StartMonsterFight.grade(grades, 100, 1));
    }

    @Test
    void gradeFromPlayerLevel() {
        GradeSet grades = monsterService.load(36);
        int last = grades.all().size() - 1;

        assertSame(grades.all().get(0), StartMonsterFight.grade(grades, 0, 1));
        assertSame(grades.all().get(last), StartMonsterFight.grade(grades, 0, 200));
        assertSame(grades.all().get(2), StartMonsterFight.grade(grades, 0, grades.all().get(2).level()));
        assertSame(grades.all().get(2), StartMonsterFight.grade(grades, 0, grades.all().get(3).level() - 1));
    }

    @Test
    void applyShouldStartTheFightAndCloseTheDialog() {
        NpcDialog dialog = Mockito.mock(NpcDialog.class);
        Mockito.when(dialog.start()).thenReturn(dialog);
        player.interactions().start(dialog);

        factory.create(new ResponseAction(1, "FIGHT", "36,2;31")).apply(player);

        Mockito.verify(dialog).stop();
        assertFalse(player.interactions().interacting());

        Fight fight = container.get(FightService.class).fightsByMap(10340).iterator().next();

        assertInstanceOf(PvmType.class, fight.type());
        assertEquals(3, fight.fighters().all().size());

        List<Integer> monsters = fight.fighters().all().stream()
            .filter(MonsterFighter.class::isInstance)
            .map(fighter -> ((MonsterFighter) fighter).monster().id())
            .sorted()
            .collect(Collectors.toList());

        assertEquals(List.of(31, 36), monsters);
    }
}
