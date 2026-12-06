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
 * Progress and end of a repeated craft
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as
 */
public final class CraftRepeat {
    private final String data;

    private CraftRepeat(String data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "E" + data;
    }

    /**
     * A new craft of the repeat starts
     *
     * @param remaining Number of crafts which remains after this one
     */
    public static CraftRepeat progress(int remaining) {
        return new CraftRepeat("A" + remaining);
    }

    /**
     * All the items have been crafted
     */
    public static CraftRepeat finished() {
        return new CraftRepeat("a1");
    }

    /**
     * The repeat has been stopped by the player
     */
    public static CraftRepeat interrupted() {
        return new CraftRepeat("a2");
    }

    /**
     * There is not enough ingredients to continue the repeat
     */
    public static CraftRepeat missingIngredients() {
        return new CraftRepeat("a3");
    }

    /**
     * The ingredients do not match any recipe
     */
    public static CraftRepeat invalidRecipe() {
        return new CraftRepeat("a4");
    }
}
