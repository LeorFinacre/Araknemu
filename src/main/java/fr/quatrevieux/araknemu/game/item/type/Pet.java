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
import fr.quatrevieux.araknemu.game.item.effect.CharacteristicEffect;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.item.effect.special.NullEffectHandler;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Pet item ("Familier")
 *
 * The pet characteristics are given by its meals, and it has life points (effect {@link Effect#PET_LIFE})
 * which are lost when its owner loses a fight
 */
public final class Pet extends AbstractEquipment {
    /**
     * Life points of a new pet, when not given by the item template
     */
    public static final int DEFAULT_LIFE = 10;

    public Pet(ItemTemplate template, ItemType type, @Nullable GameItemSet set, List<CharacteristicEffect> characteristics, List<SpecialEffect> specials) {
        super(template, type, set, characteristics, specials);
    }

    /**
     * Get the current life points of the pet
     */
    public @NonNegative int life() {
        for (SpecialEffect effect : specials()) {
            if (effect.effect() == Effect.PET_LIFE) {
                return effect.arguments()[2];
            }
        }

        return 0;
    }

    /**
     * Create a copy of the pet with the given life points
     */
    public Pet withLife(@NonNegative int life) {
        final List<SpecialEffect> specials = new ArrayList<>();

        specials.add(lifeEffect(life));

        for (SpecialEffect effect : specials()) {
            if (effect.effect() != Effect.PET_LIFE) {
                specials.add(effect);
            }
        }

        return new Pet(template(), type(), set().orElse(null), characteristics(), specials);
    }

    /**
     * Get the maximal life points of a pet: given by the item template, or {@link Pet#DEFAULT_LIFE}
     */
    public static @NonNegative int maxLife(ItemTemplate template) {
        for (ItemTemplateEffectEntry effect : template.effects()) {
            if (effect.effect() == Effect.PET_LIFE) {
                return Math.max(Math.max(effect.min(), effect.special()), 1);
            }
        }

        return DEFAULT_LIFE;
    }

    /**
     * Create the life points effect of a pet
     */
    public static SpecialEffect lifeEffect(@NonNegative int life) {
        return new SpecialEffect(NullEffectHandler.INSTANCE, Effect.PET_LIFE, new int[] {0, 0, life}, "");
    }
}
