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

import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.dataflow.qual.Pure;

import java.util.Map;

/**
 * Recipe of an item, crafted with a job skill
 */
public final class CraftRecipe {
    private final int skillId;
    private final int itemTemplateId;
    private final Map<Integer, @Positive Integer> ingredients;

    public CraftRecipe(int skillId, int itemTemplateId, Map<Integer, @Positive Integer> ingredients) {
        this.skillId = skillId;
        this.itemTemplateId = itemTemplateId;
        this.ingredients = ingredients;
    }

    /**
     * The craft skill used to create the item
     */
    @Pure
    public int skillId() {
        return skillId;
    }

    /**
     * The created item template id
     */
    @Pure
    public int itemTemplateId() {
        return itemTemplateId;
    }

    /**
     * The ingredients of the recipe
     * The key is the ingredient item template id, and the value the required quantity
     */
    @Pure
    public Map<Integer, @Positive Integer> ingredients() {
        return ingredients;
    }
}
