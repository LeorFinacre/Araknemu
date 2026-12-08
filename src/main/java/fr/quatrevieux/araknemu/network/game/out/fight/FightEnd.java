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

package fr.quatrevieux.araknemu.network.game.out.fight;

import fr.quatrevieux.araknemu.game.fight.ending.reward.AdditionalReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.FightRewardsSheet;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.MonsterGroupBonus;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;

import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The fight is terminated
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L1240
 */
public final class FightEnd {
    private final FightRewardsSheet rewardsSheet;

    public FightEnd(FightRewardsSheet rewardsSheet) {
        this.rewardsSheet = rewardsSheet;
    }

    @Override
    public String toString() {
        // See: https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L1419
        // this id is used to wait for animation termination
        final Fighter lastFighter = rewardsSheet.results().fight().turnList().currentFighter();
        // The bonus (stars) of the defeated monster group is displayed by the client, separated from the duration by ";"
        final int bonus = MonsterGroupBonus.percent(rewardsSheet.results());

        return "GE" +
            rewardsSheet.results().fight().duration() + (bonus > 0 ? ";" + bonus : "") + "|" +
            (lastFighter == null ? 0 : lastFighter.id()) + "|" +
            rewardsSheet.type().ordinal() + "|" +
            Stream.concat(
                rewardsSheet.rewards().stream().map(DropReward::render),
                rewardsSheet.additionalRewards().stream().map(AdditionalReward::render)
            ).collect(Collectors.joining("|"))
        ;
    }
}
