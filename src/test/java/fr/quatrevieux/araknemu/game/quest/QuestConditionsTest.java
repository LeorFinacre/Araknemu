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

package fr.quatrevieux.araknemu.game.quest;

import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestConditionsTest extends GameBaseCase {
    private ConditionParser parser;
    private QuestService service;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        pushQuests();

        parser = container.get(ConditionParser.class);
        service = container.get(QuestService.class);
        player = gamePlayer(true);
    }

    @Test
    void notStarted() {
        assertTrue(parser.parse("QA=3").check(player));
        assertFalse(parser.parse("QA!3").check(player));
        assertFalse(parser.parse("QO=3").check(player));
        assertFalse(parser.parse("QF=3").check(player));
        assertFalse(parser.parse("QT=10").check(player));
        assertFalse(parser.parse("QV=100").check(player));
    }

    @Test
    void ongoing() {
        service.start(player, 3);

        assertFalse(parser.parse("QA=3").check(player));
        assertTrue(parser.parse("QO=3").check(player));
        assertFalse(parser.parse("QF=3").check(player));
        assertTrue(parser.parse("QT=10").check(player));
        assertFalse(parser.parse("QT=11").check(player));
        assertFalse(parser.parse("QV=100").check(player));

        service.validate(player, 100);

        assertTrue(parser.parse("QV=100").check(player));
        assertFalse(parser.parse("QV!100").check(player));
    }

    @Test
    void finished() {
        service.start(player, 3);
        service.validate(player, 100);
        service.validate(player, 101);
        service.validate(player, 104);
        service.validate(player, 102);

        assertFalse(parser.parse("QA=3").check(player));
        assertFalse(parser.parse("QO=3").check(player));
        assertTrue(parser.parse("QF=3").check(player));
        assertFalse(parser.parse("QT=11").check(player));
    }

    private void pushQuests() throws Exception {
        dataSet.pushQuest(new Quest(3, new int[] {10, 11}));
        dataSet.pushQuestStep(new QuestStep(10, new int[] {100, 101, 103, 104}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestStep(new QuestStep(11, new int[] {102}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(100, QuestObjective.TALK, new String[] {"472"}));
        dataSet.pushQuestObjective(new QuestObjective(101, QuestObjective.BRING_ITEM, new String[] {"472", "284", "3"}));
        dataSet.pushQuestObjective(new QuestObjective(102, QuestObjective.TALK_AGAIN, new String[] {"878"}));
        dataSet.pushQuestObjective(new QuestObjective(103, QuestObjective.TALK, new String[] {"473"}, "PG=404"));
        dataSet.pushQuestObjective(new QuestObjective(104, QuestObjective.TALK_AGAIN, new String[] {"472"}));
    }
}
