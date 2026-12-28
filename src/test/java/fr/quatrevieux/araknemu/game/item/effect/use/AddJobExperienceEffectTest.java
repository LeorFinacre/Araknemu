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

package fr.quatrevieux.araknemu.game.item.effect.use;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.entity.job.JobTool;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.item.effect.UseEffect;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.network.game.out.job.JobError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddJobExperienceEffectTest extends GameBaseCase {
    private AddJobExperienceEffect effect;
    private JobService service;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushJobSkill(new JobSkill(6, 2, 303, 1));
        dataSet.pushJobTool(new JobTool(2, 2416));
        dataSet.pushItemTemplates().pushItemSets();

        service = container.get(JobService.class);
        effect = new AddJobExperienceEffect(() -> service);
        player = explorationPlayer();

        service.learn(player.player(), Job.LUMBERJACK);
        requestStack.clear();
    }

    @Test
    void checkNotLearned() {
        assertFalse(effect.check(new UseEffect(effect, Effect.ADD_JOB_XP, new int[] {0, 24, 100}), player));
        requestStack.assertLast(JobError.notPracticed(24));
    }

    @Test
    void checkInvalidJob() {
        assertFalse(effect.check(new UseEffect(effect, Effect.ADD_JOB_XP, new int[] {0, 404, 100}), player));
        requestStack.assertLast(JobError.notPracticed(404));
    }

    @Test
    void checkOk() {
        assertTrue(effect.check(new UseEffect(effect, Effect.ADD_JOB_XP, new int[] {0, 2, 100}), player));
        requestStack.assertEmpty();
    }

    @Test
    void checkTarget() {
        assertFalse(effect.checkTarget(new UseEffect(effect, Effect.ADD_JOB_XP, new int[] {0, 2, 100}), player, null, null));
    }

    @Test
    void apply() {
        effect.apply(new UseEffect(effect, Effect.ADD_JOB_XP, new int[] {0, 2, 10}), player);

        assertEquals(10, player.player().jobs().get(Job.LUMBERJACK).experience());
        requestStack.assertOne("JX|2;1;0;10;50");
    }

    @Test
    void applyLevelUp() {
        effect.apply(new UseEffect(effect, Effect.ADD_JOB_XP, new int[] {0, 2, 1000}), player);

        assertTrue(player.player().jobs().get(Job.LUMBERJACK).level() > 1);
        requestStack.assertOne(new fr.quatrevieux.araknemu.network.game.out.job.JobLevelUp(player.player().jobs().get(Job.LUMBERJACK)));
    }
}
