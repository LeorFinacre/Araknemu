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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.item.type;

import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemType;
import fr.quatrevieux.araknemu.game.item.GameItemSet;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.effect.DisplayEffect;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffect;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Simple resource item
 *
 * The resource may have effects of its template only displayed by the client, like the characteristic of a rune.
 * They are not part of the item state : they are always the effects of the template, so they are ignored by the equality.
 */
public final class Resource implements Item {
    private final ItemTemplate template;
    private final ItemType type;
    private final List<SpecialEffect> specials;
    private final List<DisplayEffect> displayed;

    public Resource(ItemTemplate template, ItemType type, List<SpecialEffect> specials) {
        this(template, type, specials, Collections.emptyList());
    }

    /**
     * @param displayed The effects of the template only displayed by the client
     */
    public Resource(ItemTemplate template, ItemType type, List<SpecialEffect> specials, List<DisplayEffect> displayed) {
        this.template = template;
        this.type = type;
        this.specials = specials;
        this.displayed = displayed;
    }

    @Override
    public ItemTemplate template() {
        return template;
    }

    @Override
    public Optional<GameItemSet> set() {
        return Optional.empty();
    }

    @Override
    public List<? extends ItemEffect> effects() {
        if (displayed.isEmpty()) {
            return specials;
        }

        final List<ItemEffect> effects = new ArrayList<>(displayed);

        effects.addAll(specials);

        return effects;
    }

    @Override
    public List<SpecialEffect> specials() {
        return specials;
    }

    @Override
    public ItemType type() {
        return type;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || obj.getClass() != getClass()) {
            return false;
        }

        final Resource item = (Resource) obj;

        return template.equals(item.template)
            && specials.equals(item.specials)
        ;
    }

    @Override
    public int hashCode() {
        return Objects.hash(template, specials);
    }
}
