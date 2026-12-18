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

package fr.quatrevieux.araknemu.data.constant;

/**
 * Category of an item effect, used to select how the effect is applied
 *
 * @see fr.quatrevieux.araknemu.data.world.entity.item.ItemEffectTemplate#type()
 */
public enum EffectType {
    /**
     * Gives a characteristic when the item is equipped
     */
    CHARACTERISTIC,

    /**
     * Effect applied on the target when the weapon is used in fight
     */
    WEAPON,

    /**
     * Effect applied when the item is used (consumables, potions...)
     */
    USE,

    /**
     * Effect with a dedicated handling (pets, mounts, spell modifiers...)
     */
    SPECIAL,

    /**
     * Effect known by the client only: ignored by the server
     */
    NONE
}
