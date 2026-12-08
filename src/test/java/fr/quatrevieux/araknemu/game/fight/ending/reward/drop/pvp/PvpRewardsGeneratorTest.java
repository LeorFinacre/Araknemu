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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvp;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.FightRewardsSheet;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.ApplyHonour;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PvpRewardsGeneratorTest extends FightBaseCase {
    private PvpRewardsGenerator generator;
    private Fight fight;
    private Fighter winner;
    private Fighter loser;
    private PlayerAlignment winnerAlignment;
    private PlayerAlignment loserAlignment;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        other.properties().experience().add(5350000); // Level 50
        fight = createFight();

        winner = player.fighter();
        loser = other.fighter();
        winnerAlignment = player.properties().alignment();
        loserAlignment = other.properties().alignment();

        winnerAlignment.change(Alignment.BONTARIAN);
        winnerAlignment.addHonor(1500); // Grade 3
        winnerAlignment.enablePvp();
        loserAlignment.change(Alignment.BRAKMARIAN);
        loserAlignment.addHonor(600); // Grade 2
        loserAlignment.enablePvp();

        generator = new PvpRewardsGenerator(Collections.singletonList(new ApplyHonour()), Collections.singletonList(new ApplyHonour()));
    }

    private FightRewardsSheet generate() {
        return generator.generate(new EndFightResults(fight, Collections.singletonList(winner), Collections.singletonList(loser)));
    }

    @Test
    void supports() {
        assertTrue(generator.supports(winner));
    }

    @Test
    void honourBetweenAlignedPlayers() {
        FightRewardsSheet sheet = generate();

        assertSame(FightRewardsSheet.Type.HONOUR, sheet.type());
        assertEquals(2, sheet.rewards().size());

        DropReward winnerReward = sheet.rewards().get(0);
        DropReward loserReward = sheet.rewards().get(1);

        assertEquals(RewardType.WINNER, winnerReward.type());
        assertEquals(66, winnerReward.honor());
        assertEquals(0, winnerReward.dishonor());
        assertEquals(RewardType.LOOSER, loserReward.type());
        assertEquals(-66, loserReward.honor());

        assertEquals("2;1;Bob;50;0;1500;1500;3000;66;3;0;0;;;5350000;5481459;5860000;", winnerReward.render());

        sheet.apply();

        assertEquals(1566, winnerAlignment.honor());
        assertEquals(534, loserAlignment.honor());
    }

    @Test
    void loserCannotHaveNegativeHonor() {
        loserAlignment.removeHonor(590);

        FightRewardsSheet sheet = generate();

        assertEquals(33, sheet.rewards().get(0).honor());
        assertEquals(-10, sheet.rewards().get(1).honor());

        sheet.apply();
        assertEquals(0, loserAlignment.honor());
    }

    @Test
    void winnerWithDishonorRedeemsOnePoint() {
        winnerAlignment.addDishonor(3);

        FightRewardsSheet sheet = generate();

        assertEquals(-1, sheet.rewards().get(0).dishonor());

        sheet.apply();
        assertEquals(2, winnerAlignment.dishonor());
    }

    @Test
    void noHonourAgainstNeutralOrWithoutPvp() {
        loserAlignment.disablePvp();

        FightRewardsSheet sheet = generate();

        assertEquals(0, sheet.rewards().get(0).honor());
        assertEquals(0, sheet.rewards().get(1).honor());
        assertFalse(sheet.rewards().get(1).render().isEmpty());
    }

    @Test
    void noHonourAgainstFarLowerLevel() throws Exception {
        GamePlayer lowLevel = makeSimpleGamePlayer(10);
        lowLevel.properties().alignment().change(Alignment.BRAKMARIAN);
        lowLevel.properties().alignment().addHonor(600);
        lowLevel.properties().alignment().enablePvp();

        fight.team(1).join(loser = makePlayerFighter(lowLevel));

        assertTrue(lowLevel.properties().experience().level() < 30);

        FightRewardsSheet sheet = generator.generate(new EndFightResults(fight, Collections.singletonList(winner), Collections.singletonList(loser)));

        assertEquals(0, sheet.rewards().get(0).honor());
        assertEquals(0, sheet.rewards().get(1).honor());
    }
}
