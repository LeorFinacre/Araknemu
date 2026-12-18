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
 * Display the craft result over the crafter, to the players of the map
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Infos.as#L314
 */
public final class CraftIcon {
    private final int playerId;
    private final String result;

    private CraftIcon(int playerId, String result) {
        this.playerId = playerId;
        this.result = result;
    }

    @Override
    public String toString() {
        return "IO" + playerId + "|" + result;
    }

    /**
     * The item has been crafted
     *
     * @param playerId The crafter id
     * @param itemTemplateId The crafted item template id
     */
    public static CraftIcon success(int playerId, int itemTemplateId) {
        return new CraftIcon(playerId, "+" + itemTemplateId);
    }

    /**
     * The craft of the item has failed
     *
     * @param playerId The crafter id
     * @param itemTemplateId The item template id of the recipe
     */
    public static CraftIcon failed(int playerId, int itemTemplateId) {
        return new CraftIcon(playerId, "-" + itemTemplateId);
    }

    /**
     * The ingredients do not match any recipe
     *
     * @param playerId The crafter id
     */
    public static CraftIcon invalidRecipe(int playerId) {
        return new CraftIcon(playerId, "-");
    }
}
