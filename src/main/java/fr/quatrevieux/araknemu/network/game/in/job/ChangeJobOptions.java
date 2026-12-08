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

package fr.quatrevieux.araknemu.network.game.in.job;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Change the crafter options of a job
 *
 * Format : JO[job index]|[options]|[min slots]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Job.as#L19
 */
public final class ChangeJobOptions implements Packet {
    private final int index;
    private final int options;
    private final int minSlots;

    public ChangeJobOptions(int index, int options, int minSlots) {
        this.index = index;
        this.options = options;
        this.minSlots = minSlots;
    }

    /**
     * The index of the job in the list of the player
     */
    public int index() {
        return index;
    }

    public int options() {
        return options;
    }

    public int minSlots() {
        return minSlots;
    }

    public static final class Parser implements SinglePacketParser<ChangeJobOptions> {
        @Override
        public ChangeJobOptions parse(String input) throws ParsePacketException {
            final String[] parts = input.split("\\|", 3);

            if (parts.length != 3) {
                throw new ParsePacketException(code() + input, "Invalid job options");
            }

            try {
                return new ChangeJobOptions(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid job options", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "JO";
        }
    }
}
