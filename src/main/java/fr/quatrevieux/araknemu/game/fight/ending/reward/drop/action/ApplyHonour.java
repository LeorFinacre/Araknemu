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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action;

import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.util.Asserter;

/**
 * Add or remove the honor and dishonor points of the reward
 * The player is informed of the dishonor points won or redeemed
 */
public final class ApplyHonour implements DropRewardAction {
    @Override
    public void apply(DropReward reward, Fighter fighter) {
        if (!(fighter instanceof PlayerFighter playerFighter)) {
            return;
        }

        final PlayerAlignment alignment = playerFighter.player().properties().alignment();
        final int honor = reward.honor();
        final int dishonor = reward.dishonor();

        if (honor > 0) {
            alignment.addHonor(honor);
        } else if (honor < 0) {
            alignment.removeHonor(Asserter.castNonNegative(-honor));
        }

        final int before = alignment.dishonor();

        if (dishonor > 0) {
            alignment.addDishonor(dishonor);
        } else if (dishonor < 0) {
            alignment.removeDishonor(Asserter.castNonNegative(-dishonor));
        }

        final int change = alignment.dishonor() - before;

        if (change > 0) {
            playerFighter.player().send(Information.dishonorableFight(change));
        } else if (change < 0) {
            playerFighter.player().send(Information.dishonorRedeemed(-change));
        }
    }
}
