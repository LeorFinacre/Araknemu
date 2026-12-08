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

package fr.quatrevieux.araknemu.network.game.out.game;

import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Change the displayed frame of the layer 2 object of a cell (i.e. well state, opened passage...)
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L1030
 */
public final class ObjectFrame {
    private final int cell;
    private final int frame;
    private final @Nullable Boolean interactive;

    /**
     * @param cell The cell which contains the object
     * @param frame The frame to display
     * @param interactive Change the interactive state of the object. If null, the interactive state is not modified
     */
    public ObjectFrame(int cell, int frame, @Nullable Boolean interactive) {
        this.cell = cell;
        this.frame = frame;
        this.interactive = interactive;
    }

    /**
     * Change the frame without changing the interactive state
     *
     * @param cell The cell which contains the object
     * @param frame The frame to display
     */
    public ObjectFrame(int cell, int frame) {
        this(cell, frame, null);
    }

    @Override
    public String toString() {
        final String packet = "GDF|" + cell + ";" + frame;

        if (interactive == null) {
            return packet;
        }

        return packet + ";" + (interactive ? "1" : "0");
    }
}
