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
 * A resource protector : monster which can attack the harvesters of a resource
 * The protector drops a bag, which gives a quantity of the resource when used
 */
public final class ResourceProtector {
    private final int monsterId;
    private final int resourceItemId;
    private final int bagItemId;
    private final int quantity;

    public ResourceProtector(int monsterId, int resourceItemId, int bagItemId, int quantity) {
        this.monsterId = monsterId;
        this.resourceItemId = resourceItemId;
        this.bagItemId = bagItemId;
        this.quantity = quantity;
    }

    /**
     * The protector monster template
     */
    public int monsterId() {
        return monsterId;
    }

    /**
     * The protected resource (harvested item template)
     */
    public int resourceItemId() {
        return resourceItemId;
    }

    /**
     * The bag item template, dropped by the protector
     */
    public int bagItemId() {
        return bagItemId;
    }

    /**
     * Quantity of resources given by the bag
     */
    public int quantity() {
        return quantity;
    }
}
