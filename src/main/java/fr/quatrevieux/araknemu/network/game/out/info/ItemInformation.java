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

package fr.quatrevieux.araknemu.network.game.out.info;

import org.checkerframework.checker.index.qual.Positive;

/**
 * Information messages about the items of the player inventory
 * The client displays the item name from the item template id
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Infos.as#L96
 */
public final class ItemInformation {
    private ItemInformation() {
    }

    /**
     * Items added to the inventory, like a quest reward
     *
     * @param quantity The quantity of items
     * @param itemTemplateId The item template id
     */
    public static Information obtained(@Positive int quantity, int itemTemplateId) {
        return new Information(21, quantity, itemTemplateId);
    }

    /**
     * Items removed from the inventory, like items brought to a npc
     *
     * @param quantity The quantity of items
     * @param itemTemplateId The item template id
     */
    public static Information lost(@Positive int quantity, int itemTemplateId) {
        return new Information(22, quantity, itemTemplateId);
    }

    /**
     * Experience earned by the player
     *
     * @param experience The earned experience
     */
    public static Information experienceEarned(long experience) {
        return new Information(8, experience);
    }
}
