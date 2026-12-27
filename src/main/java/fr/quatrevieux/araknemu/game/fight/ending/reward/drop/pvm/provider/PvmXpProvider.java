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
import fr.quatrevieux.araknemu.game.fight.challenge.ChallengeBonus;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.Collection;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;

/**
 * Base formula for compute the Pvm experience
 */
public final class PvmXpProvider implements DropRewardProvider {
    private static final double[] LVL_DEV_BONUS = { 3.5, 1.0, 1.1, 1.3, 2.2, 2.5, 2.8, 3.1 };

    private final double rate;
    private final ToDoubleFunction<Fighter> bonus;

    public PvmXpProvider() {
        this(1.0);
    }

    public PvmXpProvider(double rate) {
        this(rate, fighter -> 1);
    }

    /**
     * @param rate Experience multiplier
     * @param bonus Additional multiplier of each winner, like the territory bonus of the conquest
     */
    public PvmXpProvider(double rate, ToDoubleFunction<Fighter> bonus) {
        this.rate = rate;
        this.bonus = bonus;
    }

    @Override
    public DropRewardProvider.Scope initialize(EndFightResults results) {
        return new Scope(
            totalXp(results),
            teamsLevelsRate(results),
            teamLevelDeviationBonus(results),
            levels(results.winners()).sum(),
            bonus
        );
    }

    /**
     * Compute the experience won by a participant which is not a fighter (e.g. a tax collector)
     * The same formula as winner players is used
     *
     * @param results The fight results
     * @param level The participant level
     * @param wisdom The participant wisdom
     *
     * @return The won experience
     */
    public @NonNegative long computeXp(EndFightResults results, int level, int wisdom) {
        return Math.max(((Scope) initialize(results)).computeXp(level, wisdom), 0);
    }

    private long totalXp(EndFightResults results) {
        return (long) (results.applyToLoosers(new ExtractXp()).get() * rate * MonsterGroupBonus.rate(results) * ChallengeBonus.experienceRate(results));
    }

    private double teamLevelDeviationBonus(EndFightResults results) {
        final int level = levels(results.winners()).max().orElse(0) / 3;

        int number = 0;

        for (Fighter winner : results.winners()) {
            if (!winner.invoked() && winner.level() > level) {
                ++number;
            }
        }

        return number >= LVL_DEV_BONUS.length ? LVL_DEV_BONUS[0] : LVL_DEV_BONUS[number];
    }

    private double teamsLevelsRate(EndFightResults results) {
        final double winnersLevel = levels(results.winners()).sum();
        final double loosersLevel = levels(results.loosers()).sum();

        return Math.min(
            1.3,
            1 + loosersLevel / winnersLevel
        );
    }

    private IntStream levels(Collection<Fighter> fighters) {
        return fighters.stream().filter(fighter -> !fighter.invoked()).mapToInt(Fighter::level);
    }

    private static class Scope implements DropRewardProvider.Scope {
        private final long totalXp;
        private final double teamsLevelsRate;
        private final double teamLevelDeviationBonus;
        private final double winnersLevel;
        private final ToDoubleFunction<Fighter> bonus;

        public Scope(long totalXp, double teamsLevelsRate, double teamLevelDeviationBonus, double winnersLevel, ToDoubleFunction<Fighter> bonus) {
            this.totalXp = totalXp;
            this.teamsLevelsRate = teamsLevelsRate;
            this.teamLevelDeviationBonus = teamLevelDeviationBonus;
            this.winnersLevel = winnersLevel;
            this.bonus = bonus;
        }

        @Override
        public void provide(DropReward reward) {
            reward.fighter().apply(new FighterOperation() {
                @Override
                public void onPlayer(PlayerFighter fighter) {
                    final long winXp = (long) (computeXp(fighter.level(), fighter.characteristics().get(Characteristic.WISDOM)) * bonus.applyAsDouble(fighter));

                    reward.setXp(Math.max(winXp, 0));
                }
            });
        }

        private long computeXp(int level, int wisdom) {
            return (long) (totalXp
                * teamsLevelsRate
                * teamLevelDeviationBonus
                * (1 + ((double) level / winnersLevel))
                * (1 + (double) wisdom / 100)
            );
        }
    }

    private static class ExtractXp implements FighterOperation {
        private @NonNegative long xp;

        @Override
        public void onMonster(MonsterFighter fighter) {
            xp += fighter.reward().experience();
        }

        public @NonNegative long get() {
            return xp;
        }
    }
}
