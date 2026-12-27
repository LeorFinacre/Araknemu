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

package fr.quatrevieux.araknemu.network.game.out.alignment;

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Alignment bonus, multiplier and malus on experience, loot and harvest, displayed on the conquest window
 * Format: CB[bonus xp],[bonus loot],[bonus harvest];[multiplier xp],[multiplier loot],[multiplier harvest];[malus xp],[malus loot],[malus harvest]
 *
 * The same values are used for the experience, the loot and the harvest.
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Conquest.as#L72
 *
 * @param bonus The territory bonus of the alignment, in percent
 * @param rankMultiplier The multiplier of the bonus given by the alignment grade
 * @param malus The malus, in percent
 */
public record ConquestBonus(@NonNegative int bonus, @NonNegative int rankMultiplier, @NonNegative int malus) {
    /**
     * No bonus : used for the players which do not take part into the conquest
     */
    public static ConquestBonus none() {
        return new ConquestBonus(0, 0, 0);
    }

    @Override
    public String toString() {
        return "CB" + bonus + "," + bonus + "," + bonus + ";"
            + rankMultiplier + "," + rankMultiplier + "," + rankMultiplier + ";"
            + malus + "," + malus + "," + malus
        ;
    }
}
