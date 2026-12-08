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

package fr.quatrevieux.araknemu.network.game.out.job;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Public mode of the crafters
 *
 * - "EW+" or "EW-" : the public mode of the current player is enabled or disabled
 * - "EW+[player id]|[skill;skill]" : the player can craft for the other players with the given skills (sent to the map)
 * - "EW-[player id]" : the player can no longer craft for the other players
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L1273
 */
public final class CraftPublicMode {
    private final String data;

    private CraftPublicMode(String data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "EW" + data;
    }

    /**
     * The public mode of the current player is enabled
     */
    public static CraftPublicMode enabled() {
        return new CraftPublicMode("+");
    }

    /**
     * The public mode of the current player is disabled
     */
    public static CraftPublicMode disabled() {
        return new CraftPublicMode("-");
    }

    /**
     * The player can craft for the other players
     *
     * @param playerId The crafter
     * @param skills The craft skills available on the map
     */
    public static CraftPublicMode crafter(int playerId, List<Integer> skills) {
        return new CraftPublicMode("+" + playerId + "|" + skills.stream().map(String::valueOf).collect(Collectors.joining(";")));
    }

    /**
     * The player can no longer craft for the other players
     */
    public static CraftPublicMode notCrafter(int playerId) {
        return new CraftPublicMode("-" + playerId);
    }
}
