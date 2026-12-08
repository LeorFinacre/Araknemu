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

import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.FightRewardsSheet;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardsGenerator;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.DropRewardAction;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Rewards of an aggression: honor points
 *
 * Only aligned players with the PvP mode enabled win or lose honor.
 * The won honor is 100 * (sum of losers grades) / (sum of winners grades) / (number of winners),
 * and is cancelled if the losers level is far lower than the winners one (same limits as the client warning).
 * Each loser loses the same amount of points, and a winner with dishonor redeems one dishonor point.
 */
public final class PvpRewardsGenerator implements RewardsGenerator {
    /**
     * Honor won for a fight between players of the same grade
     */
    public static final int BASE_HONOR = 100;

    /**
     * The losers level must not be lower than the winners level minus this value
     */
    public static final int LEVEL_LIMIT = 20;

    /**
     * The losers level must not be lower than this percent of the winners level
     */
    public static final int LEVEL_LIMIT_PERCENT = 20;

    private final List<DropRewardAction> winnerActions;
    private final List<DropRewardAction> loserActions;

    public PvpRewardsGenerator(List<DropRewardAction> winnerActions, List<DropRewardAction> loserActions) {
        this.winnerActions = winnerActions;
        this.loserActions = loserActions;
    }

    @Override
    public FightRewardsSheet generate(EndFightResults results) {
        final int points = points(new TeamHonour(results.winners()), new TeamHonour(results.loosers()));
        final List<DropReward> rewards = new ArrayList<>();

        for (Fighter fighter : results.winners()) {
            final DropReward reward = new DropReward(RewardType.WINNER, fighter, winnerActions);
            final PlayerAlignment alignment = honourAlignment(fighter);

            if (alignment != null && points > 0) {
                reward.setHonour(points, alignment.dishonor() > 0 ? -1 : 0);
            } else {
                reward.setHonour(0, 0);
            }

            rewards.add(reward);
        }

        for (Fighter fighter : results.loosers()) {
            final DropReward reward = new DropReward(RewardType.LOOSER, fighter, loserActions);
            final PlayerAlignment alignment = honourAlignment(fighter);

            reward.setHonour(alignment != null ? -Math.min(points, alignment.honor()) : 0, 0);
            rewards.add(reward);
        }

        return new FightRewardsSheet(results, FightRewardsSheet.Type.HONOUR, rewards);
    }

    @Override
    public boolean supports(Fighter fighter) {
        return !fighter.invoked();
    }

    /**
     * Compute the honor points won by each winner
     */
    private static int points(TeamHonour winners, TeamHonour losers) {
        if (winners.count == 0 || losers.count == 0) {
            return 0;
        }

        final int winnersLevel = winners.level / winners.count;
        final int losersLevel = losers.level / losers.count;

        if (winnersLevel - losersLevel > LEVEL_LIMIT || losersLevel * 100 < winnersLevel * (100 - LEVEL_LIMIT_PERCENT)) {
            return 0;
        }

        return BASE_HONOR * losers.grade / winners.grade / winners.count;
    }

    /**
     * Get the alignment of the fighter if it can win or lose honor
     */
    private static @Nullable PlayerAlignment honourAlignment(Fighter fighter) {
        if (!(fighter instanceof PlayerFighter playerFighter)) {
            return null;
        }

        final PlayerAlignment alignment = playerFighter.player().properties().alignment();

        return alignment.aligned() && alignment.pvpEnabled() ? alignment : null;
    }

    /**
     * Sum of the grades and levels of the fighters who can win or lose honor
     */
    private static final class TeamHonour {
        private int count = 0;
        private int grade = 0;
        private int level = 0;

        private TeamHonour(List<Fighter> fighters) {
            for (Fighter fighter : fighters) {
                final PlayerAlignment alignment = honourAlignment(fighter);

                if (alignment != null) {
                    ++count;
                    grade += alignment.grade();
                    level += fighter.level();
                }
            }
        }
    }
}
