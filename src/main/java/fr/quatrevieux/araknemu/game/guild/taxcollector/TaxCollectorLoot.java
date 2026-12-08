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

package fr.quatrevieux.araknemu.game.guild.taxcollector;

import fr.quatrevieux.araknemu.game.item.Item;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

import java.util.Map;

/**
 * Loot of a defeated tax collector
 * The loot is shared between the winner attackers
 */
public final class TaxCollectorLoot {
    private final Map<Item, @Positive Integer> items;
    private final @NonNegative long kamas;
    private final @NonNegative long experience;

    public TaxCollectorLoot(Map<Item, @Positive Integer> items, @NonNegative long kamas, @NonNegative long experience) {
        this.items = items;
        this.kamas = kamas;
        this.experience = experience;
    }

    /**
     * The looted items, with their quantity
     */
    public Map<Item, @Positive Integer> items() {
        return items;
    }

    /**
     * The looted kamas
     */
    public @NonNegative long kamas() {
        return kamas;
    }

    /**
     * The experience collected by the tax collector
     */
    public @NonNegative long experience() {
        return experience;
    }
}
