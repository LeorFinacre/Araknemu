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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.ApplyHonour;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApplyHonourTest extends FightBaseCase {
    private ApplyHonour action;
    private PlayerFighter fighter;
    private PlayerAlignment alignment;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        action = new ApplyHonour();
        Fight fight = createPvmFight();
        fight.nextState();

        fighter = player.fighter();
        alignment = player.properties().alignment();
        alignment.change(Alignment.BONTARIAN);
        requestStack.clear();
    }

    @Test
    void applyHonorWithoutDishonor() {
        DropReward reward = new DropReward(RewardType.WINNER, fighter, Collections.emptyList());
        reward.setHonour(100, 0);

        action.apply(reward, fighter);

        assertEquals(100, alignment.honor());
        assertEquals(0, alignment.dishonor());
        requestStack.assertNotContainsPrefix("Im084");
        requestStack.assertNotContainsPrefix("Im085");
    }

    @Test
    void redeemDishonor() {
        alignment.addDishonor(3);
        requestStack.clear();

        DropReward reward = new DropReward(RewardType.WINNER, fighter, Collections.emptyList());
        reward.setHonour(100, -1);

        action.apply(reward, fighter);

        assertEquals(2, alignment.dishonor());
        requestStack.assertOne(Information.dishonorRedeemed(1));
    }

    @Test
    void redeemWithoutDishonorShouldNotSendMessage() {
        DropReward reward = new DropReward(RewardType.WINNER, fighter, Collections.emptyList());
        reward.setHonour(100, -1);

        action.apply(reward, fighter);

        assertEquals(0, alignment.dishonor());
        requestStack.assertNotContainsPrefix("Im084");
        requestStack.assertNotContainsPrefix("Im085");
    }

    @Test
    void addDishonor() {
        DropReward reward = new DropReward(RewardType.LOOSER, fighter, Collections.emptyList());
        reward.setHonour(0, 2);

        action.apply(reward, fighter);

        assertEquals(2, alignment.dishonor());
        requestStack.assertOne(Information.dishonorableFight(2));
    }
}
