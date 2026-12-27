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

package fr.quatrevieux.araknemu.game.fight.type;

import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardsGenerator;

import java.time.Duration;

/**
 * Attack of a conquest prism
 * The placement lasts the preparation of the attack, then the defenders are teleported into the fight
 */
public final class PrismType implements FightType {
    public static final Duration DEFENDERS_JOIN_DELAY = Duration.ofSeconds(2);

    private final RewardsGenerator rewardsGenerator;
    private final GameConfiguration.FightConfiguration fightConfiguration;
    private final GameConfiguration.ConquestConfiguration conquestConfiguration;

    public PrismType(RewardsGenerator rewardsGenerator, GameConfiguration.FightConfiguration fightConfiguration, GameConfiguration.ConquestConfiguration conquestConfiguration) {
        this.rewardsGenerator = rewardsGenerator;
        this.fightConfiguration = fightConfiguration;
        this.conquestConfiguration = conquestConfiguration;
    }

    @Override
    public int id() {
        return 2;
    }

    @Override
    public boolean canCancel() {
        return false;
    }

    @Override
    public boolean hasPlacementTimeLimit() {
        return true;
    }

    @Override
    public Duration placementDuration() {
        return conquestConfiguration.prismAttackPreparation()
            .plus(DEFENDERS_JOIN_DELAY)
            .plus(conquestConfiguration.prismDefendersPlacement())
        ;
    }

    @Override
    public Duration turnDuration() {
        return fightConfiguration.turnDuration();
    }

    @Override
    public RewardsGenerator rewards() {
        return rewardsGenerator;
    }
}
