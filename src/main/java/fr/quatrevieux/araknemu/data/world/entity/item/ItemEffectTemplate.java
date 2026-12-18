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

package fr.quatrevieux.araknemu.data.world.entity.item;

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.constant.EffectType;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.dataflow.qual.Pure;

/**
 * Data of an item effect, stored into the ITEM_EFFECT table
 *
 * The descriptions come from the client lang (effects_fr), the other values are used by the server
 */
public final class ItemEffectTemplate {
    private final int id;
    private final EffectType type;
    private final @Nullable Characteristic characteristic;
    private final int multiplier;
    private final String description;

    public ItemEffectTemplate(int id, EffectType type, @Nullable Characteristic characteristic, int multiplier, String description) {
        if (type == EffectType.CHARACTERISTIC && (characteristic == null || Math.abs(multiplier) != 1)) {
            throw new IllegalArgumentException("The characteristic effect " + id + " must have a characteristic and a multiplier of 1 or -1");
        }

        this.id = id;
        this.type = type;
        this.characteristic = characteristic;
        this.multiplier = multiplier;
        this.description = description;
    }

    /**
     * The effect id
     * This is the primary key, and the key of the `E` object of the client lang
     *
     * @see fr.quatrevieux.araknemu.data.constant.Effect#id()
     */
    @Pure
    public int id() {
        return id;
    }

    /**
     * How the effect is handled by the server
     */
    @Pure
    public EffectType type() {
        return type;
    }

    /**
     * The modified characteristic, for {@link EffectType#CHARACTERISTIC} effects
     */
    @Pure
    public @Nullable Characteristic characteristic() {
        return characteristic;
    }

    /**
     * The characteristic multiplier: 1 to add the effect value, -1 to remove it
     * Zero for the effects which do not modify a characteristic
     */
    @Pure
    public int multiplier() {
        return multiplier;
    }

    /**
     * Effect description, as given by the client
     * Not used internally
     */
    @Pure
    public String description() {
        return description;
    }
}
