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

package fr.quatrevieux.araknemu.data.world.entity.quest;

/**
 * A quest, made of ordered steps
 * The quest names are stored in the client lang files
 */
public final class Quest {
    private final int id;
    private final int[] steps;

    public Quest(int id, int[] steps) {
        this.id = id;
        this.steps = steps;
    }

    public int id() {
        return id;
    }

    /**
     * The quest steps ids, in the order of completion
     */
    public int[] steps() {
        return steps;
    }
}
