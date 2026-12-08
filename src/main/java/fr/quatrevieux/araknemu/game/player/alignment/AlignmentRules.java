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

package fr.quatrevieux.araknemu.game.player.alignment;

import fr.quatrevieux.araknemu.data.constant.Alignment;

/**
 * Rules between alignments, from the "at" (attack) and "jo" (join) tables of the alignment lang file
 */
public final class AlignmentRules {
    /**
     * Index by alignment ordinal: NONE, NEUTRAL, BONTARIAN, BRAKMARIAN, MERCENARY
     * The first index is the attacker, the second the target
     */
    private static final boolean[][] ATTACK = {
        {false, false, false, false, false},
        {false, false, false, false, false},
        {false, true,  false, true,  true},
        {false, true,  true,  false, true},
        {false, true,  true,  true,  true},
    };

    /**
     * Index by alignment ordinal: NONE, NEUTRAL, BONTARIAN, BRAKMARIAN, MERCENARY
     * The first index is the player who join, the second the team alignment
     */
    private static final boolean[][] JOIN = {
        {false, false, false, false, false},
        {false, true,  false, false, false},
        {false, true,  true,  false, true},
        {false, true,  false, true,  true},
        {false, true,  true,  true,  true},
    };

    private AlignmentRules() {
        // Static class
    }

    /**
     * Check if a player of the given alignment can attack (aggress) a player of the target alignment
     *
     * @param attacker The attacker alignment
     * @param target The target alignment
     */
    @SuppressWarnings("array.access.unsafe.high") // The tables are indexed by all the alignment values
    public static boolean canAttack(Alignment attacker, Alignment target) {
        return ATTACK[attacker.ordinal()][target.ordinal()];
    }

    /**
     * Check if a player of the given alignment can join a fight team of the given alignment
     * A team without alignment (i.e. {@link Alignment#NONE}) can be joined by any player
     *
     * @param player The alignment of the player who want to join the team
     * @param team The team alignment
     */
    @SuppressWarnings("array.access.unsafe.high") // The tables are indexed by all the alignment values
    public static boolean canJoin(Alignment player, Alignment team) {
        return team == Alignment.NONE || JOIN[player.ordinal()][team.ordinal()];
    }
}
