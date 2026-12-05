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

package fr.quatrevieux.araknemu.data.world.entity.job;

/**
 * An item which can be used as tool for a job
 * When the tool is equipped in the weapon slot, the harvest and craft skills of the job can be used
 */
public final class JobTool {
    private final int jobId;
    private final int itemTemplateId;

    public JobTool(int jobId, int itemTemplateId) {
        this.jobId = jobId;
        this.itemTemplateId = itemTemplateId;
    }

    /**
     * The job id
     *
     * @see fr.quatrevieux.araknemu.data.constant.Job#id()
     */
    public int jobId() {
        return jobId;
    }

    /**
     * The item template id of the tool
     */
    public int itemTemplateId() {
        return itemTemplateId;
    }
}
