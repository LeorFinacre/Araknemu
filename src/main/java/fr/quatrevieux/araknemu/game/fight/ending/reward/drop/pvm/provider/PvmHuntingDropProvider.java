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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterRewardItem;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.condition.PlayerCondition;
import fr.quatrevieux.araknemu.game.fight.challenge.ChallengeBonus;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToDoubleFunction;

/**
 * Provider of the hunting drops : the meats of the monsters, dropped only to the hunters with a hunting weapon
 *
 * A hunting drop is a monster reward with the condition "Ph=1" (hunting weapon equipped), and usually "PJ=41,level".
 * Unlike the other drops, the hunting drops are not shared between the winners : each winner checking the conditions
 * tries each hunting drop of each defeated monster, in addition to the other drops.
 *
 * @see PvmItemDropProvider The other drops, which ignore the hunting drops
 */
public final class PvmHuntingDropProvider implements DropRewardProvider {
    /**
     * The condition term of the hunting drops
     */
    public static final String HUNTING_CONDITION = "Ph=1";

    private final double rate;
    private final ConditionParser conditionParser;
    private final ToDoubleFunction<Fighter> bonus;
    private final Map<String, PlayerCondition> conditions = new ConcurrentHashMap<>();
    private final RandomUtil random = new RandomUtil();

    /**
     * @param rate Drop chance multiplier. Should be a positive value.
     * @param conditionParser Parser of the drop conditions
     * @param bonus Additional drop chance multiplier of each winner, like the territory bonus of the conquest
     */
    public PvmHuntingDropProvider(double rate, ConditionParser conditionParser, ToDoubleFunction<Fighter> bonus) {
        this.rate = rate;
        this.conditionParser = conditionParser;
        this.bonus = bonus;
    }

    @Override
    public DropRewardProvider.Scope initialize(EndFightResults results) {
        final ExtractHuntingDrops operation = new ExtractHuntingDrops();

        results.applyToLoosers(operation);

        if (operation.drops.isEmpty()) {
            return DropRewardProvider.Scope.NOOP;
        }

        final double dropRate = rate * MonsterGroupBonus.rate(results) * ChallengeBonus.dropRate(results);

        return reward -> provide(reward, operation.drops, dropRate);
    }

    /**
     * Check if the monster reward is a hunting drop
     */
    public static boolean isHunting(MonsterRewardItem drop) {
        for (String alternative : drop.conditions().split("\\|")) {
            for (String term : alternative.split("&")) {
                if (HUNTING_CONDITION.equals(term.trim())) {
                    return true;
                }
            }
        }

        return false;
    }

    private void provide(DropReward reward, List<MonsterRewardItem> drops, double dropRate) {
        final Fighter fighter = reward.fighter();

        if (!(fighter instanceof PlayerFighter)) {
            return;
        }

        final double fighterDropRate = dropRate * bonus.applyAsDouble(fighter);

        for (MonsterRewardItem drop : drops) {
            if (!conditions.computeIfAbsent(drop.conditions(), conditionParser::parse).check(((PlayerFighter) fighter).player())) {
                continue;
            }

            for (int i = 0; i < drop.quantity(); ++i) {
                if (random.decimal(100) <= drop.rate() * fighterDropRate) {
                    reward.addItem(drop.itemTemplateId());
                }
            }
        }
    }

    private static class ExtractHuntingDrops implements FighterOperation {
        private final List<MonsterRewardItem> drops = new ArrayList<>();

        @Override
        public void onMonster(MonsterFighter fighter) {
            for (MonsterRewardItem item : fighter.reward().items()) {
                if (isHunting(item)) {
                    drops.add(item);
                }
            }
        }
    }
}
