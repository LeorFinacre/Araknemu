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

import java.time.LocalDateTime;

/**
 * Date when the item has been received (e.g. the dopeul certificates)
 *
 * The template effect has no date (all parameters at 0) : the current date is set when the item is generated.
 * An item already dated (i.e. loaded from the inventory) keeps its date.
 *
 * Parameters : year, month * 100 + day (month from 0), hour * 100 + minute
 */
public final class ReceivedDateEffect implements SpecialEffectHandler {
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
        if (entry.min() > 0) {
            return new SpecialEffect(this, entry.effect(), new int[] {entry.min(), entry.max(), entry.special()}, entry.text());
        }

        final LocalDateTime now = LocalDateTime.now();

        return new SpecialEffect(
            this,
            entry.effect(),
            new int[] {
                nonNegative(now.getYear()),
                nonNegative((now.getMonthValue() - 1) * 100 + now.getDayOfMonth()),
                nonNegative(now.getHour() * 100 + now.getMinute()),
            },
            entry.text()
        );
    }

    private static @NonNegative int nonNegative(int value) {
        return Math.max(value, 0);
    }
}
