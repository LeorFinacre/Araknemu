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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.reward;

import org.checkerframework.checker.index.qual.NonNegative;

import java.util.ArrayList;
import java.util.List;

/**
 * Amount of a reward depending on the player level
 *
 * Format : a fixed amount, like "500", or the amounts by level range followed by the size of the ranges,
 * like "100,200,300/20" : 100 for the levels 1 to 19, 200 for 20 to 39, and 300 from the level 40
 */
public final class ScaledAmount {
    private final List<@NonNegative Long> amounts;
    private final @NonNegative int levelStep;

    public ScaledAmount(List<@NonNegative Long> amounts, @NonNegative int levelStep) {
        if (amounts.isEmpty()) {
            throw new IllegalArgumentException("At least one amount is required");
        }

        this.amounts = amounts;
        this.levelStep = levelStep;
    }

    /**
     * Get the amount for the player level
     */
    public @NonNegative long get(int level) {
        if (levelStep == 0 || amounts.size() == 1) {
            return amounts.get(0);
        }

        return amounts.get(Math.max(0, Math.min(level / levelStep, amounts.size() - 1)));
    }

    /**
     * Parse the action arguments
     */
    public static ScaledAmount parse(String arguments) {
        final String[] parts = arguments.trim().split("/", 2);
        final List<@NonNegative Long> amounts = new ArrayList<>();

        for (String amount : parts[0].split(",")) {
            amounts.add(Math.max(0, Long.parseLong(amount.trim())));
        }

        return new ScaledAmount(amounts, parts.length > 1 ? Math.max(0, Integer.parseInt(parts[1].trim())) : 0);
    }
}
