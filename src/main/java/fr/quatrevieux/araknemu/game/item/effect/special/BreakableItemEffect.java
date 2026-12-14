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

package fr.quatrevieux.araknemu.game.item.effect.special;

import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Durability of a breakable item, like the ethereal weapons (effect 812)
 *
 * The arguments of the effect are : maximum durability, current durability, maximum durability
 * The client displays "Resistance : current / maximum"
 *
 * On the item template, the maximum durability is the first argument (ex: 32c#a#0#0#0d0+10)
 * So when the item is generated, the current durability is set to the maximum
 */
public final class BreakableItemEffect implements SpecialEffectHandler {
    @Override
    public void apply(SpecialEffect effect, GamePlayer player) {
        // No op
    }

    @Override
    public void relieve(SpecialEffect effect, GamePlayer player) {
        // No op
    }

    @Override
    public SpecialEffect create(ItemTemplateEffectEntry entry, boolean maximize) {
        // Already generated item : max#current#max
        if (entry.max() > 0 && entry.special() > 0) {
            return create(entry, entry.max(), entry.special());
        }

        // Item template : the max durability is the first argument (some templates are malformed, so take the highest value)
        final int max = Math.max(entry.min(), Math.max(entry.max(), entry.special()));

        return create(entry, max, max);
    }

    /**
     * Create the effect with a new durability
     *
     * @param entry The effect entry
     * @param current The current durability
     * @param max The maximum durability
     */
    private SpecialEffect create(ItemTemplateEffectEntry entry, @NonNegative int current, @NonNegative int max) {
        return new SpecialEffect(this, entry.effect(), new int[] {max, current, max}, entry.text());
    }

    /**
     * Get the current durability of the item
     *
     * @param effect The breakable effect
     */
    public static @NonNegative int durability(SpecialEffect effect) {
        return effect.arguments()[1];
    }

    /**
     * Get the effect entry with a new durability
     *
     * @param effect The breakable effect
     * @param durability The new durability
     */
    public static ItemTemplateEffectEntry withDurability(SpecialEffect effect, @NonNegative int durability) {
        final int max = effect.arguments()[2];

        return new ItemTemplateEffectEntry(effect.effect(), max, durability, max, effect.text());
    }
}
