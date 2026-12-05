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

package fr.quatrevieux.araknemu.network.game.out.info;

import fr.quatrevieux.araknemu.game.player.energy.Phoenix;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * Highlight the phoenix statues on the world map
 * An empty list removes the highlights
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Infos.as#L46
 */
public final class PhoenixPositions {
    /**
     * Highlight type of the phoenix statues
     */
    public static final int TYPE = 1;

    private final Collection<Phoenix> phoenixes;

    public PhoenixPositions(Collection<Phoenix> phoenixes) {
        this.phoenixes = phoenixes;
    }

    @Override
    public String toString() {
        return "IH" + phoenixes.stream()
            .map(phoenix -> phoenix.x() + ";" + phoenix.y() + ";" + phoenix.mapId() + ";" + TYPE + ";0;")
            .collect(Collectors.joining("|"))
        ;
    }
}
