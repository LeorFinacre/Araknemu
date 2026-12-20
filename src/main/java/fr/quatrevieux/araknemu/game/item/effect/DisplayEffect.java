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

package fr.quatrevieux.araknemu.game.item.effect;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Objects;

/**
 * Effect of the item template, only displayed by the client, without any action on the server
 * Ex: the characteristic of a smithmagic rune ("+1 en force" of the "Rune Fo")
 */
public final class DisplayEffect implements ItemEffect {
    private final ItemTemplateEffectEntry entry;

    public DisplayEffect(ItemTemplateEffectEntry entry) {
        this.entry = entry;
    }

    @Override
    public Effect effect() {
        return entry.effect();
    }

    @Override
    public ItemTemplateEffectEntry toTemplate() {
        return entry;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ItemTemplateEffectEntry other = ((DisplayEffect) o).entry;

        return entry.effect() == other.effect()
            && entry.min() == other.min()
            && entry.max() == other.max()
            && entry.special() == other.special()
            && entry.text().equals(other.text())
        ;
    }

    @Override
    public int hashCode() {
        return Objects.hash(entry.effect(), entry.min(), entry.max(), entry.special(), entry.text());
    }

    @Override
    public String toString() {
        return "DisplayEffect{" + entry.effect() + ":" + entry.min() + "," + entry.max() + "," + entry.special() + ", '" + entry.text() + "'}";
    }
}
