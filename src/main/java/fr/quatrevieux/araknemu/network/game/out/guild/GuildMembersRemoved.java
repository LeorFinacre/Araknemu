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

package fr.quatrevieux.araknemu.network.game.out.guild;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Remove members from the guild members list
 *
 * Format: gIM-[id]|[id]...
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L183
 */
public final class GuildMembersRemoved {
    private final int[] ids;

    public GuildMembersRemoved(int... ids) {
        this.ids = ids;
    }

    @Override
    public String toString() {
        return "gIM-" + Arrays.stream(ids).mapToObj(Integer::toString).collect(Collectors.joining("|"));
    }
}
