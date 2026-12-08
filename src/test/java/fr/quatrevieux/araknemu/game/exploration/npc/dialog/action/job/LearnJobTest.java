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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.job;

import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.dialog.NpcDialog;
import fr.quatrevieux.araknemu.game.exploration.npc.NpcService;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.DialogService;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.job.JobError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LearnJobTest extends GameBaseCase {
    private LearnJob.Factory factory;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushNpcs();

        player = explorationPlayer();
        player.interactions().start(new NpcDialog(player, container.get(NpcService.class).get(472)));

        factory = new LearnJob.Factory(container.get(JobService.class), container.get(DialogService.class));
        requestStack.clear();
    }

    @Test
    void factory() {
        assertEquals("LEARNJOB", factory.type());
        assertInstanceOf(LearnJob.class, factory.create(new ResponseAction(1, "LEARNJOB", "2")));
        assertInstanceOf(LearnJob.class, factory.create(new ResponseAction(1, "LEARNJOB", "2,3786,3786")));
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "LEARNJOB", "1")));
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "LEARNJOB", "")));
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "LEARNJOB", "2,foo")));
    }

    @Test
    void apply() {
        Action action = factory.create(new ResponseAction(1, "LEARNJOB", "24"));

        assertTrue(action.check(player));
        action.apply(player);

        assertTrue(player.player().jobs().has(Job.MINER));
        requestStack.assertLast(Information.jobLearned(24));
    }

    @Test
    void applyError() {
        Action action = factory.create(new ResponseAction(1, "LEARNJOB", "24"));

        action.apply(player);
        requestStack.clear();
        action.apply(player);

        requestStack.assertLast(JobError.alreadyLearned());
    }

    @Test
    void applyWithSuccessQuestion() {
        factory.create(new ResponseAction(1, "LEARNJOB", "24,3786,3596")).apply(player);

        assertTrue(player.player().jobs().has(Job.MINER));
        player.interactions().get(NpcDialog.class).forQuestion(3786);
    }

    @Test
    void applyWithFailureQuestion() {
        Action action = factory.create(new ResponseAction(1, "LEARNJOB", "24,3596,3786"));

        container.get(JobService.class).learn(player.player(), Job.MINER);
        requestStack.clear();
        action.apply(player);

        requestStack.assertContains(JobError.alreadyLearned().getClass());
        player.interactions().get(NpcDialog.class).forQuestion(3786);
    }
}
