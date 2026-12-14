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

package fr.quatrevieux.araknemu.game.quest.listener;

import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.reward.FightReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.event.FightFinished;
import fr.quatrevieux.araknemu.game.quest.QuestSouls;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CaptureKralamoureSoulTest extends FightBaseCase {
    private QuestSouls souls;
    private CaptureKralamoureSoul listener;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        createPvmFight();

        souls = Mockito.mock(QuestSouls.class);
        listener = new CaptureKralamoureSoul(player.fighter(), souls);
    }

    @Test
    void event() {
        assertEquals(FightFinished.class, listener.event());
    }

    @Test
    void onLoose() {
        FightReward reward = Mockito.mock(FightReward.class);
        Mockito.when(reward.type()).thenReturn(RewardType.LOOSER);

        listener.on(new FightFinished(reward));

        Mockito.verifyNoInteractions(souls);
    }

    @Test
    void onWinShouldCaptureWithDefeatedMonsters() {
        FightReward reward = Mockito.mock(FightReward.class);
        Mockito.when(reward.type()).thenReturn(RewardType.WINNER);

        listener.on(new FightFinished(reward));

        Mockito.verify(souls).captureKralamoure(player, new HashSet<>(Arrays.asList(31, 34)));
    }
}
