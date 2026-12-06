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

package fr.quatrevieux.araknemu.game.handler.exchange.craft;

import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.job.craft.CraftService;
import fr.quatrevieux.araknemu.network.game.in.exchange.craft.RepeatCraftRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.craft.ReplayCraftRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.craft.StopRepeatCraftRequest;
import fr.quatrevieux.araknemu.network.game.out.job.CraftRepeat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CraftHandlersTest extends GameBaseCase {
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        player = explorationPlayer();
        requestStack.clear();
    }

    @Test
    void notOnCraftTable() {
        assertThrows(IllegalArgumentException.class, () -> handlePacket(new RepeatCraftRequest(2)));
        assertThrows(IllegalArgumentException.class, () -> handlePacket(new StopRepeatCraftRequest()));
        assertThrows(IllegalArgumentException.class, () -> handlePacket(new ReplayCraftRequest()));
    }

    @Test
    void handlers() throws Exception {
        GameJob job = container.get(JobService.class).learn(player.player(), Job.LUMBERJACK);
        container.get(CraftService.class).open(player, job, new JobSkill(101, 2, 0, 1));
        requestStack.clear();

        handlePacket(new ReplayCraftRequest());
        handlePacket(new StopRepeatCraftRequest());
        requestStack.assertEmpty();

        // No previous craft
        handlePacket(new RepeatCraftRequest(2));
        requestStack.assertAll(CraftRepeat.invalidRecipe());
    }

    @Test
    void packets() {
        assertEquals(RepeatCraftRequest.class, new RepeatCraft().packet());
        assertEquals(StopRepeatCraftRequest.class, new StopRepeatCraft().packet());
        assertEquals(ReplayCraftRequest.class, new ReplayCraft().packet());
    }
}
