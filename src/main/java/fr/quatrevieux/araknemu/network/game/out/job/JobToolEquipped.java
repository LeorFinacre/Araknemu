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
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Send the job of the equipped tool
 * When a tool is equipped, the client allows to use the skills of the job on the interactive objects
 *
 * Format: OT[job id], or OT without job id if no tool is equipped
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Items.as#L210
 */
public final class JobToolEquipped {
    private final @Nullable GameJob job;

    /**
     * @param job The job of the equipped tool, or null if no tool is equipped
     */
    public JobToolEquipped(@Nullable GameJob job) {
        this.job = job;
    }

    @Override
    public String toString() {
        return job == null ? "OT" : "OT" + job.job().id();
    }
}
