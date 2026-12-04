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

import java.time.Duration;

/**
 * The guild cannot hire a tax collector on the sub area yet,
 * because one of its tax collectors has been recently removed or lost on this sub area
 */
public final class TaxCollectorRestingException extends RuntimeException {
    private final Duration remaining;

    public TaxCollectorRestingException(Duration remaining) {
        super("The tax collector must rest for " + remaining);
        this.remaining = remaining;
    }

    /**
     * The remaining rest time
     */
    public Duration remaining() {
        return remaining;
    }

    /**
     * The remaining rest time, in minutes, rounded up
     */
    public long remainingMinutes() {
        return Math.max(1, (remaining.getSeconds() + 59) / 60);
    }
}
