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

/**
 * Result of a craft, sent to the crafter
 *
 * The client displays itself the failure messages
 */
public final class CraftResult {
    private final String result;

    private CraftResult(String result) {
        this.result = result;
    }

    @Override
    public String toString() {
        return "Ec" + result;
    }

    /**
     * The item has been crafted
     *
     * @param itemTemplateId The crafted item template id
     */
    public static CraftResult success(int itemTemplateId) {
        return new CraftResult("K;" + itemTemplateId);
    }

    /**
     * The recipe is valid, but the craft has failed
     */
    public static CraftResult failed() {
        return new CraftResult("EF");
    }

    /**
     * The ingredients do not match any recipe of the skill
     */
    public static CraftResult invalidRecipe() {
        return new CraftResult("EI");
    }
}
