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

package fr.quatrevieux.araknemu.game.item.type;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemType;
import fr.quatrevieux.araknemu.game.item.GameItemSet;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.effect.CharacteristicEffect;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffect;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.MutableCharacteristics;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Item placed on a buff slot of the player : boost food (candies), blessing or curse
 *
 * Its characteristics are given to the player while the item is on its slot, and are displayed on the "boost" column of the stats
 * The item may have a remaining fights counter (effect {@link Effect#REMAINING_TURNS}) : it is decreased at the end of each fight, and the item is destroyed at 0
 * Without this counter, the item never expires
 */
public final class BuffItem implements Item {
    private final ItemTemplate template;
    private final ItemType type;
    private final List<CharacteristicEffect> characteristics;
    private final List<SpecialEffect> specials;

    public BuffItem(ItemTemplate template, ItemType type, List<CharacteristicEffect> characteristics, List<SpecialEffect> specials) {
        this.template = template;
        this.type = type;
        this.characteristics = characteristics;
        this.specials = specials;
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
        final List<ItemEffect> effects = new ArrayList<>(characteristics);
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

    /**
     * The characteristics given by the item
     */
    public List<CharacteristicEffect> characteristics() {
        return characteristics;
    }

    /**
     * Add the item characteristics to the given ones
     */
    public void apply(MutableCharacteristics characteristics) {
        for (CharacteristicEffect effect : this.characteristics) {
            characteristics.add(effect.characteristic(), effect.boost());
        }
    }

    /**
     * Get the number of remaining fights before the item expires
     *
     * @return The remaining fights, or an empty value if the item never expires
     */
    public OptionalInt remainingFights() {
        for (SpecialEffect effect : specials) {
            if (effect.effect() == Effect.REMAINING_TURNS) {
                return OptionalInt.of(effect.arguments()[0]);
            }
        }

        return OptionalInt.empty();
    }

    /**
     * Create the remaining fights effect entry
     *
     * @param fights The number of remaining fights
     */
    public static ItemTemplateEffectEntry remainingFightsEffect(@NonNegative int fights) {
        return new ItemTemplateEffectEntry(Effect.REMAINING_TURNS, fights, 0, 0, "0d0+" + fights);
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        final BuffItem other = (BuffItem) obj;

        return template.equals(other.template)
            && characteristics.equals(other.characteristics)
            && specials.equals(other.specials)
        ;
    }

    @Override
    public int hashCode() {
        return Objects.hash(template, characteristics, specials);
    }
}
