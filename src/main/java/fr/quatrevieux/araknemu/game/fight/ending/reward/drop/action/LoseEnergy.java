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
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;

import java.util.function.Supplier;

/**
 * Remove energy points of the losers
 * The lost points are: level * pointsPerLevel * rate
 */
public final class LoseEnergy implements DropRewardAction, FighterOperation {
    /**
     * Lost points per level for a lost PvM fight (i.e. 1250 at level 200)
     */
    public static final double PVM = 6.25;

    /**
     * Lost points per level for a fight lost against a tax collector (i.e. 4000 at level 200)
     */
    public static final double TAX_COLLECTOR = 20;

    private final Supplier<EnergyService> service;
    private final double pointsPerLevel;
    private final double rate;

    /**
     * @param service The energy service (lazy loaded to avoid circular dependencies)
     * @param pointsPerLevel Lost points for each level of the fighter
     * @param rate The configured loss rate
     */
    public LoseEnergy(Supplier<EnergyService> service, double pointsPerLevel, double rate) {
        this.service = service;
        this.pointsPerLevel = pointsPerLevel;
        this.rate = rate;
    }

    @Override
    public void apply(DropReward reward, Fighter fighter) {
        fighter.apply(this);
    }

    @Override
    public void onPlayer(PlayerFighter fighter) {
        final int points = (int) Math.round(fighter.level() * pointsPerLevel * rate);

        if (points > 0) {
            service.get().lose(fighter.player(), points);
        }
    }
}
