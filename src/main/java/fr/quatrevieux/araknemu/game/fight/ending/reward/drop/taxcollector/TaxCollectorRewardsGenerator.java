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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop.taxcollector;

import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.FightRewardsSheet;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardsGenerator;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.AddLootedItems;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.DropRewardAction;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.taxcollector.TaxCollectorFighter;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.team.TaxCollectorTeam;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorLoot;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.util.Asserter;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Generate rewards for a tax collector attack
 *
 * When the attackers win, the loot of the tax collector is shared between them:
 * - kamas are equally shared
 * - items are distributed one by one, starting with the attacker with the highest discernment
 * - the experience is equally shared, and given to the guild of each attacker, according to its given experience percent
 *
 * The defenders do not win anything, and only keep their life
 */
public final class TaxCollectorRewardsGenerator implements RewardsGenerator {
    private final List<DropRewardAction> attackerWinnerActions;
    private final List<DropRewardAction> attackerLooserActions;
    private final List<DropRewardAction> defenderWinnerActions;
    private final List<DropRewardAction> defenderLooserActions;
    private final Logger logger;

    public TaxCollectorRewardsGenerator(List<DropRewardAction> attackerWinnerActions, List<DropRewardAction> attackerLooserActions, List<DropRewardAction> defenderWinnerActions, List<DropRewardAction> defenderLooserActions, Logger logger) {
        this.attackerWinnerActions = attackerWinnerActions;
        this.attackerLooserActions = attackerLooserActions;
        this.defenderWinnerActions = defenderWinnerActions;
        this.defenderLooserActions = defenderLooserActions;
        this.logger = logger;
    }

    @Override
    public FightRewardsSheet generate(EndFightResults results) {
        final List<DropReward> rewards = new ArrayList<>();
        final List<DropReward> attackersRewards = new ArrayList<>();

        results.winners().stream()
            .sorted(Comparator.comparingInt((Fighter fighter) -> fighter.characteristics().discernment()).reversed())
            .forEach(fighter -> {
                if (isDefender(fighter)) {
                    rewards.add(new DropReward(RewardType.WINNER, fighter, defenderWinnerActions));
                } else {
                    final DropReward reward = new DropReward(RewardType.WINNER, fighter, attackerWinnerActions);

                    rewards.add(reward);
                    attackersRewards.add(reward);
                }
            })
        ;

        for (Fighter fighter : results.loosers()) {
            rewards.add(new DropReward(RewardType.LOOSER, fighter, isDefender(fighter) ? defenderLooserActions : attackerLooserActions));
        }

        final TaxCollectorLoot loot = loot(results);

        if (loot != null && !attackersRewards.isEmpty()) {
            share(loot, attackersRewards);
        }

        return new FightRewardsSheet(results, FightRewardsSheet.Type.NORMAL, rewards);
    }

    @Override
    public boolean supports(Fighter fighter) {
        return !fighter.invoked() && !(fighter instanceof TaxCollectorFighter);
    }

    private void share(TaxCollectorLoot loot, List<DropReward> rewards) {
        final int count = Asserter.castPositive(rewards.size());
        final long kamasShare = loot.kamas() / count;
        final long kamasRemainder = loot.kamas() % count;
        final long experienceShare = loot.experience() / count;
        final List<Map<Item, @Positive Integer>> items = shareItems(loot, count);

        for (int i = 0; i < count; ++i) {
            final DropReward reward = rewards.get(i);
            final long kamas = kamasShare + (i == 0 ? kamasRemainder : 0);

            reward.setKamas(Asserter.castNonNegative((int) Math.min(kamas, Integer.MAX_VALUE)));
            reward.setGuildXp(guildExperience(reward.fighter(), experienceShare));

            final Map<Item, @Positive Integer> rewardItems = items.get(i);

            if (!rewardItems.isEmpty()) {
                rewardItems.forEach((item, quantity) -> reward.addItem(item.template().id(), quantity));
                reward.addAction(new AddLootedItems(rewardItems, logger));
            }
        }
    }

    private static List<Map<Item, @Positive Integer>> shareItems(TaxCollectorLoot loot, @Positive int count) {
        final List<Map<Item, @Positive Integer>> items = new ArrayList<>(count);

        for (int i = 0; i < count; ++i) {
            items.add(new LinkedHashMap<>());
        }

        int current = 0;

        for (Map.Entry<Item, @Positive Integer> entry : loot.items().entrySet()) {
            for (int q = 0; q < entry.getValue(); ++q) {
                items.get(current).merge(entry.getKey(), 1, (a, b) -> a + b);
                current = (current + 1) % count;
            }
        }

        return items;
    }

    private static @NonNegative long guildExperience(Fighter fighter, long experience) {
        if (experience <= 0) {
            return 0;
        }

        final GuildExperience operation = fighter.apply(new GuildExperience(experience));

        return Asserter.castNonNegative(operation.value);
    }

    private static @Nullable TaxCollectorLoot loot(EndFightResults results) {
        for (FightTeam team : results.fight().teams()) {
            if (team instanceof TaxCollectorTeam) {
                return ((TaxCollectorTeam) team).attack().loot();
            }
        }

        return null;
    }

    private static boolean isDefender(Fighter fighter) {
        return fighter.team() instanceof TaxCollectorTeam;
    }

    private static final class GuildExperience implements FighterOperation {
        private final long experience;
        private long value = 0;

        private GuildExperience(long experience) {
            this.experience = experience;
        }

        @Override
        public void onPlayer(PlayerFighter fighter) {
            final GameGuildMember member = fighter.player().guildMember();

            if (member != null) {
                value = experience * member.experiencePercent() / 100;
            }
        }
    }
}
