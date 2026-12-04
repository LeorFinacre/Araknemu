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

package fr.quatrevieux.araknemu.game.fight.ending.reward;

/**
 * Reward which is not given to a fighter, but displayed on the end fight panel
 * For example, the part of the loot collected by a tax collector
 */
public interface AdditionalReward {
    /**
     * Apply the reward
     */
    public void apply();

    /**
     * Render the reward line for the end fight packet
     *
     * @see fr.quatrevieux.araknemu.network.game.out.fight.FightEnd
     */
    public String render();
}
