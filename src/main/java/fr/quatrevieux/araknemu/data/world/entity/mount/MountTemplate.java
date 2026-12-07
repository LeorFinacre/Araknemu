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

package fr.quatrevieux.araknemu.data.world.entity.mount;

import org.checkerframework.checker.index.qual.NonNegative;

/**
 * A mount model (i.e. a dragoturkey color)
 * The characteristics given by the mount are the effects of its certificate item, at level 100
 */
public final class MountTemplate {
    private final @NonNegative int id;
    private final String name;
    private final @NonNegative int certificateId;

    public MountTemplate(@NonNegative int id, String name, @NonNegative int certificateId) {
        this.id = id;
        this.name = name;
        this.certificateId = certificateId;
    }

    /**
     * The model id. Used by the client to display the mount
     */
    public @NonNegative int id() {
        return id;
    }

    public String name() {
        return name;
    }

    /**
     * The item template id of the certificate of the mount
     */
    public @NonNegative int certificateId() {
        return certificateId;
    }
}
