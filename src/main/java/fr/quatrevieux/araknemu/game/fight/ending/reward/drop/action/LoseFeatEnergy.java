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
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.player.alignment.order.AlignmentFeat;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;

import java.util.function.Supplier;

/**
 * The losers of a PvP fight lose energy points when a winner has the feat "Affaiblissement" or "Perte d'énergie supplémentaire"
 * The lost points are the highest feat value of the players of the other teams
 */
public final class LoseFeatEnergy implements DropRewardAction {
    private final Supplier<EnergyService> service;

    /**
     * @param service The energy service (lazy loaded to avoid circular dependencies)
     */
    public LoseFeatEnergy(Supplier<EnergyService> service) {
        this.service = service;
    }

    @Override
    public void apply(DropReward reward, Fighter fighter) {
        if (!(fighter instanceof PlayerFighter loser)) {
            return;
        }

        int points = 0;

        for (FightTeam team : fighter.fight().teams()) {
            if (team.equals(fighter.team())) {
                continue;
            }

            for (Fighter opponent : team.fighters()) {
                if (opponent instanceof PlayerFighter winner) {
                    points = Math.max(points, extraEnergyLoss(winner));
                }
            }
        }

        if (points > 0) {
            service.get().lose(loser.player(), points);
        }
    }

    /**
     * The highest extra energy loss given by the feats of the winner
     */
    private static int extraEnergyLoss(PlayerFighter winner) {
        int points = 0;

        for (AlignmentFeat feat : winner.player().properties().alignment().feats()) {
            points = Math.max(points, feat.extraEnergyLoss());
        }

        return points;
    }
}
