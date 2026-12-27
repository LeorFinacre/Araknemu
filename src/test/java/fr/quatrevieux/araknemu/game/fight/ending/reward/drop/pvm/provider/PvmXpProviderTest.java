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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider;

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.invocation.DoubleFighter;
import fr.quatrevieux.araknemu.game.fight.team.MonsterGroupTeam;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PvmXpProviderTest extends FightBaseCase {
    private PvmXpProvider formula;
    private Fight fight;
    private List<Fighter> monsterFighters;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMonsterTemplates();

        formula = new PvmXpProvider();
        fight = createPvmFight();

        monsterFighters = new ArrayList<>(fight.team(1).fighters());
    }

    @Test
    void withOneMonster() {
        EndFightResults results = new EndFightResults(
            fight,
            Collections.singletonList(player.fighter()),
            Collections.singletonList(monsterFighters.get(0))
        );

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        formula.initialize(results).provide(reward);

        assertEquals(25, reward.xp());
    }

    @Test
    void bonusOfTheWinner() {
        EndFightResults results = new EndFightResults(
            fight,
            Collections.singletonList(player.fighter()),
            Collections.singletonList(monsterFighters.get(0))
        );

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        new PvmXpProvider(1.0, fighter -> fighter == player.fighter() ? 1.2 : 1).initialize(results).provide(reward);

        assertEquals(30, reward.xp());

        // The bonus is not applied on the experience of the other participants, like the tax collectors
        assertEquals(25, new PvmXpProvider(1.0, fighter -> 1.2).computeXp(results, player.fighter().level(), 0));
    }

    @Test
    void withGroupBonus() throws Exception {
        Field field = MonsterGroup.class.getDeclaredField("bonusSince");
        field.setAccessible(true);
        field.set(((MonsterGroupTeam) fight.team(1)).group(), Instant.now().minus(Duration.ofHours(50)));

        EndFightResults results = new EndFightResults(
            fight,
            Collections.singletonList(player.fighter()),
            Collections.singletonList(monsterFighters.get(0))
        );

        assertEquals(1.0, MonsterGroupBonus.rate(results));

        results = new EndFightResults(
            fight,
            Collections.singletonList(player.fighter()),
            new ArrayList<>(fight.team(1).fighters())
        );

        assertEquals(2.0, MonsterGroupBonus.rate(results));

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        DropReward rewardWithoutBonus = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        formula.initialize(results).provide(reward);

        field.set(((MonsterGroupTeam) fight.team(1)).group(), Instant.now());
        formula.initialize(results).provide(rewardWithoutBonus);

        assertEquals(rewardWithoutBonus.xp() * 2, reward.xp(), 1);
    }

    @Test
    void computeXpShouldUseTheSameFormulaAsPlayers() {
        player.properties().characteristics().base().add(Characteristic.WISDOM, 100);

        EndFightResults results = new EndFightResults(
            fight,
            Collections.singletonList(player.fighter()),
            Collections.singletonList(monsterFighters.get(0))
        );

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        formula.initialize(results).provide(reward);

        assertEquals(reward.xp(), formula.computeXp(results, player.fighter().level(), player.fighter().characteristics().get(Characteristic.WISDOM)));
        assertEquals(25, formula.computeXp(results, player.fighter().level(), 0));
    }

    @Test
    void shouldIgnoreInvocations() {
        final DoubleFighter invoc = new DoubleFighter(-10, player.fighter());

        EndFightResults results = new EndFightResults(
            fight,
            Arrays.asList(player.fighter(), invoc),
            Arrays.asList(monsterFighters.get(0), new DoubleFighter(-11, monsterFighters.get(0)))
        );

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        formula.initialize(results).provide(reward);
        assertEquals(25, reward.xp());


        DropReward invocReward = new DropReward(RewardType.WINNER, invoc, Collections.emptyList());
        formula.initialize(results).provide(invocReward);
        assertEquals(0, invocReward.xp());
    }

    @Test
    void withoutMonster() {
        EndFightResults results = new EndFightResults(
            fight,
            Collections.singletonList(player.fighter()),
            Collections.emptyList()
        );

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        formula.initialize(results).provide(reward);

        assertEquals(0, reward.xp());
    }

    @Test
    void withTwoMonsters() {
        EndFightResults results = new EndFightResults(
            fight,
            Collections.singletonList(player.fighter()),
            monsterFighters
        );


        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        formula.initialize(results).provide(reward);

        assertEquals(241, reward.xp());
    }

    @Test
    void rate() {
        EndFightResults results = new EndFightResults(
            fight,
            Collections.singletonList(player.fighter()),
            monsterFighters
        );

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        new PvmXpProvider(2.5).initialize(results).provide(reward);

        assertEquals(604, reward.xp());
    }

    @Test
    void withMultipleWinners() {
        assertEquals(20, xpForMultipleWinners(2));
        assertEquals(21, xpForMultipleWinners(3));
        assertEquals(33, xpForMultipleWinners(4));
        assertEquals(36, xpForMultipleWinners(5));
        assertEquals(39, xpForMultipleWinners(6));
        assertEquals(43, xpForMultipleWinners(7));
        assertEquals(47, xpForMultipleWinners(8));
    }

    @Test
    void withMultipleMonsters() {
        assertEquals(55, xpForMultipleMonsters(2));
        assertEquals(89, xpForMultipleMonsters(3));
        assertEquals(124, xpForMultipleMonsters(4));
        assertEquals(156, xpForMultipleMonsters(5));
        assertEquals(187, xpForMultipleMonsters(6));
        assertEquals(218, xpForMultipleMonsters(7));
        assertEquals(249, xpForMultipleMonsters(8));
        assertEquals(249, xpForMultipleMonsters(8));
    }

    @Test
    void wisdomBonus() {
        player.properties().characteristics().base().add(Characteristic.WISDOM, 100);

        EndFightResults results = new EndFightResults(
            fight,
            Collections.singletonList(player.fighter()),
            Collections.singletonList(monsterFighters.get(0))
        );

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        formula.initialize(results).provide(reward);

        assertEquals(51, reward.xp());
    }

    private long xpForMultipleWinners(int nbWinners) {
        List<Fighter> winners = new ArrayList<>(nbWinners);

        for (; nbWinners > 0; --nbWinners) {
            winners.add(player.fighter());
        }

        EndFightResults results = new EndFightResults(
            fight,
            winners,
            Collections.singletonList(monsterFighters.get(0))
        );

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        formula.initialize(results).provide(reward);

        return reward.xp();
    }

    private long xpForMultipleMonsters(int nbMonsters) {
        List<Fighter> monsters = new ArrayList<>(nbMonsters);

        for (; nbMonsters > 0; --nbMonsters) {
            monsters.add(monsterFighters.get(0));
        }

        EndFightResults results = new EndFightResults(
            fight,
            Collections.singletonList(player.fighter()),
            monsters
        );

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        formula.initialize(results).provide(reward);

        return reward.xp();
    }
}
