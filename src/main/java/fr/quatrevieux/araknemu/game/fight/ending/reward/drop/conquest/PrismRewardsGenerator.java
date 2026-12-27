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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop.conquest;

import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.FightRewardsSheet;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardsGenerator;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.DropRewardAction;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.team.PrismTeam;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Honour rewards of a prism attack
 *
 * - The winners of the attack win {@link PrismRewardsGenerator#ATTACK_HONOR} points
 * - The winners of the defense win {@link PrismRewardsGenerator#DEFENSE_HONOR} points
 * - The losers lose {@link PrismRewardsGenerator#LOST_HONOR_PERCENT}% of their honour points
 *
 * Only the aligned players with PvP enabled are concerned
 */
public final class PrismRewardsGenerator implements RewardsGenerator {
    public static final int ATTACK_HONOR = 250;
    public static final int DEFENSE_HONOR = 100;
    public static final int LOST_HONOR_PERCENT = 1;

    private final List<DropRewardAction> winnerActions;
    private final List<DropRewardAction> loserActions;

    public PrismRewardsGenerator(List<DropRewardAction> winnerActions, List<DropRewardAction> loserActions) {
        this.winnerActions = winnerActions;
        this.loserActions = loserActions;
    }

    @Override
    public FightRewardsSheet generate(EndFightResults results) {
        final boolean defenseWon = results.winners().stream().anyMatch(fighter -> fighter.team() instanceof PrismTeam);
        final int winnerHonor = defenseWon ? DEFENSE_HONOR : ATTACK_HONOR;
        final List<DropReward> rewards = new ArrayList<>();

        for (Fighter fighter : results.winners()) {
            final DropReward reward = new DropReward(RewardType.WINNER, fighter, winnerActions);
            final PlayerAlignment alignment = honourAlignment(fighter);

            reward.setHonour(alignment != null ? winnerHonor : 0, alignment != null && alignment.dishonor() > 0 ? -1 : 0);
            rewards.add(reward);
        }

        for (Fighter fighter : results.loosers()) {
            final DropReward reward = new DropReward(RewardType.LOOSER, fighter, loserActions);
            final PlayerAlignment alignment = honourAlignment(fighter);

            reward.setHonour(alignment != null ? -lostHonor(alignment.honor()) : 0, 0);
            rewards.add(reward);
        }

        return new FightRewardsSheet(results, FightRewardsSheet.Type.HONOUR, rewards);
    }

    @Override
    public boolean supports(Fighter fighter) {
        return !fighter.invoked();
    }

    /**
     * Compute the honour points lost on a defeat
     *
     * @param honor The current honour points of the player
     */
    public static @NonNegative int lostHonor(@NonNegative int honor) {
        return honor * LOST_HONOR_PERCENT / 100;
    }

    private static @Nullable PlayerAlignment honourAlignment(Fighter fighter) {
        if (!(fighter instanceof PlayerFighter playerFighter)) {
            return null;
        }

        final PlayerAlignment alignment = playerFighter.player().properties().alignment();

        return alignment.aligned() && alignment.pvpEnabled() ? alignment : null;
    }
}
