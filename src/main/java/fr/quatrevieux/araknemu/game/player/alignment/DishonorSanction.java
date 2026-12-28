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

import org.checkerframework.checker.index.qual.Positive;

/**
 * Sanctions of the dishonor points, each one applied from a number of points
 * The list comes from the client texts "DISGRACE_SANCTION_X", displayed on the alignment panel :
 *
 * 1. The bank refuses to serve the player, the alignment channel and the prisms are forbidden
 * 2. The zaapis
 * 3. The zaaps
 * 4. The merchant mode
 * 5. The marketplaces and the mount sheds
 * 6 to 9. Flavour texts without effect
 */
public enum DishonorSanction {
    BANK(1),
    ALIGNMENT_CHANNEL(1),
    PRISM(1),
    ZAAPI(2),
    ZAAP(3),
    MERCHANT_MODE(4),
    MARKETPLACE(5),
    MOUNT_SHED(5),
    ;

    private final @Positive int points;

    DishonorSanction(@Positive int points) {
        this.points = points;
    }

    /**
     * The number of dishonor points from which the sanction is applied
     */
    public @Positive int points() {
        return points;
    }

    /**
     * Check if the sanction is applied for the given dishonor points
     */
    public boolean appliesTo(int dishonor) {
        return dishonor >= points;
    }
}
