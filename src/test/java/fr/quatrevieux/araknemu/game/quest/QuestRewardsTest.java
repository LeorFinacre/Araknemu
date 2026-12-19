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

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.spell.SpellService;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QuestRewardsTest extends GameBaseCase {
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = gamePlayer(true);
        requestStack.clear();
    }

    @Test
    void experienceWithDefaultRate() {
        long xp = player.properties().experience().current();

        rewards(1.0).give(player, step(1000));

        assertEquals(xp + 1000, player.properties().experience().current());
        requestStack.assertLast(ItemInformation.experienceEarned(1000));
    }

    @Test
    void experienceShouldBeMultipliedByTheRate() {
        long xp = player.properties().experience().current();

        rewards(2.5).give(player, step(1000));

        assertEquals(xp + 2500, player.properties().experience().current());
        requestStack.assertLast(ItemInformation.experienceEarned(2500));
    }

    @Test
    void noExperienceShouldNotSendMessage() {
        long xp = player.properties().experience().current();

        rewards(2.0).give(player, step(0));

        assertEquals(xp, player.properties().experience().current());
        requestStack.assertEmpty();
    }

    @Test
    void finishAlignmentQuestShouldAddAlignmentLevel() {
        player.properties().alignment().change(Alignment.BONTARIAN);
        player.properties().alignment().setLevel(19);

        rewards(1.0).finish(player, new Quest(1, new int[0], -1, 1));

        assertEquals(20, player.properties().alignment().level());
    }

    @Test
    void finishAlignmentQuestShouldNotExceedTheMaximalLevel() {
        player.properties().alignment().change(Alignment.BONTARIAN);
        player.properties().alignment().setLevel(100);

        rewards(1.0).finish(player, new Quest(1, new int[0], -1, 1));

        assertEquals(100, player.properties().alignment().level());
    }

    @Test
    void finishAlignmentQuestWithoutAlignmentShouldDoNothing() {
        rewards(1.0).finish(player, new Quest(1, new int[0], -1, 1));

        assertEquals(0, player.properties().alignment().level());
        requestStack.assertEmpty();
    }

    @Test
    void finishQuestWithoutAlignmentLevel() {
        player.properties().alignment().change(Alignment.BRAKMARIAN);
        player.properties().alignment().setLevel(5);
        requestStack.clear();

        rewards(1.0).finish(player, new Quest(1, new int[0]));

        assertEquals(5, player.properties().alignment().level());
        requestStack.assertEmpty();
    }

    private QuestRewards rewards(double xpRate) {
        return new QuestRewards(
            container.get(ItemService.class),
            container.get(SpellService.class),
            container.get(JobService.class),
            xpRate
        );
    }

    private QuestStep step(long experience) {
        return new QuestStep(1, new int[0], experience, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]);
    }
}
