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

import fr.quatrevieux.araknemu.game.job.GameJob;

/**
 * The crafter options of a job
 *
 * Format : JO[job index]|[options]|[min slots]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Job.as#L94
 */
public final class JobOptions {
    private final int index;
    private final GameJob job;

    /**
     * @param index The index of the job in the list of the player
     * @param job The job
     */
    public JobOptions(int index, GameJob job) {
        this.index = index;
        this.job = job;
    }

    @Override
    public String toString() {
        return "JO" + index + "|" + job.options() + "|" + job.minSlots();
    }
}
