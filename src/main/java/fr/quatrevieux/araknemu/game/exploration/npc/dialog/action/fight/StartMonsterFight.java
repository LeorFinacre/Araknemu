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
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.builder.PvmBuilder;
import fr.quatrevieux.araknemu.game.monster.GradeSet;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroupFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Start a fight against monsters (like the dopeuls of the class temples, or a quest monster)
 * The dialog is closed by the fight : this action must be the last one of the response
 *
 * Arguments : the monsters separated by ";", each one is "monsterId" or "monsterId,grade"
 * Without grade, the highest grade whose level is lower or equal to the player level is used (the first grade if none)
 *
 * Example : "160" for the feca dopeul at the player level, "160,2;161,2" for two monsters at the grade 2
 */
public final class StartMonsterFight implements Action {
    private final MonsterService monsterService;
    private final MonsterGroupFactory groupFactory;
    private final FightService fightService;
    private final List<Opponent> monsters;

    public StartMonsterFight(MonsterService monsterService, MonsterGroupFactory groupFactory, FightService fightService, List<Opponent> monsters) {
        this.monsterService = monsterService;
        this.groupFactory = groupFactory;
        this.fightService = fightService;
        this.monsters = monsters;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        // Dead players (tomb or ghost) cannot fight
        return player.map() != null && player.player().properties().energy().alive();
    }

    @Override
    public void apply(ExplorationPlayer player) {
        final ExplorationMap map = player.map();

        if (map == null) {
            return;
        }

        final int level = player.player().properties().experience().level();
        final List<Monster> fighters = new ArrayList<>(monsters.size());

        for (Opponent monster : monsters) {
            fighters.add(grade(monsterService.load(monster.id), monster.grade, level));
        }

        final MonsterGroup group = groupFactory.createStandalone(fighters, player.cell());

        fightService.handler(PvmBuilder.class).start(
            builder -> builder
                .map(map)
                .initiator(player.player())
                .monsterGroup(group)
        );

        // Close the dialog, and stop the other actions : the player joins the fight in the fight thread
        player.interactions().stop();
    }

    /**
     * Get the monster grade
     *
     * @param grades All the monster grades
     * @param grade The grade number, or 0 to choose the grade from the player level
     * @param level The player level
     */
    public static Monster grade(GradeSet grades, int grade, int level) {
        final List<Monster> all = grades.all();

        if (grade > 0) {
            return all.get(Math.min(grade, all.size()) - 1);
        }

        Monster selected = all.get(0);

        for (Monster monster : all) {
            if (monster.level() <= level && monster.level() >= selected.level()) {
                selected = monster;
            }
        }

        return selected;
    }

    /**
     * Monster to fight
     */
    public static final class Opponent {
        private final int id;
        private final int grade;

        /**
         * @param id The monster id
         * @param grade The grade number, or 0 to choose the grade from the player level
         */
        public Opponent(int id, int grade) {
            this.id = id;
            this.grade = grade;
        }
    }

    public static final class Factory implements ActionFactory {
        private final MonsterService monsterService;
        private final MonsterGroupFactory groupFactory;
        private final FightService fightService;

        public Factory(MonsterService monsterService, MonsterGroupFactory groupFactory, FightService fightService) {
            this.monsterService = monsterService;
            this.groupFactory = groupFactory;
            this.fightService = fightService;
        }

        @Override
        public String type() {
            return "FIGHT";
        }

        @Override
        public Action create(ResponseAction entity) {
            final List<Opponent> monsters = new ArrayList<>();

            for (String part : entity.arguments().trim().split(";")) {
                final String[] monster = part.trim().split(",", 2);

                monsters.add(new Opponent(
                    Integer.parseInt(monster[0].trim()),
                    monster.length > 1 ? Integer.parseInt(monster[1].trim()) : 0
                ));
            }

            return new StartMonsterFight(monsterService, groupFactory, fightService, monsters);
        }
    }
}
