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
import fr.quatrevieux.araknemu.network.game.out.job.JobRemoved;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ForgetJobEffectTest extends GameBaseCase {
    private ForgetJobEffect effect;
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
        effect = new ForgetJobEffect(() -> service);
        player = explorationPlayer();

        service.learn(player.player(), Job.LUMBERJACK);
        requestStack.clear();
    }

    @Test
    void checkNotLearned() {
        assertFalse(effect.check(new UseEffect(effect, Effect.FORGOT_JOB, new int[] {0, 0, 24}), player));
        requestStack.assertLast(JobError.cantForget(24));
    }

    @Test
    void checkInvalidJob() {
        assertFalse(effect.check(new UseEffect(effect, Effect.FORGOT_JOB, new int[] {0, 0, 404}), player));
        requestStack.assertLast(JobError.cantForget(404));
    }

    @Test
    void checkOk() {
        assertTrue(effect.check(new UseEffect(effect, Effect.FORGOT_JOB, new int[] {0, 0, 2}), player));
        assertTrue(effect.check(new UseEffect(effect, Effect.FORGOT_JOB, new int[] {2, 0, 0}), player));
        requestStack.assertEmpty();
    }

    @Test
    void checkTarget() {
        assertFalse(effect.checkTarget(new UseEffect(effect, Effect.FORGOT_JOB, new int[] {0, 0, 2}), player, null, null));
    }

    @Test
    void apply() {
        effect.apply(new UseEffect(effect, Effect.FORGOT_JOB, new int[] {0, 0, 2}), player);

        assertFalse(player.player().jobs().has(Job.LUMBERJACK));
        requestStack.assertOne(new JobRemoved(Job.LUMBERJACK));
    }
}
