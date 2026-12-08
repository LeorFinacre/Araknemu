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

package fr.quatrevieux.araknemu.game.item.factory;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemType;
import fr.quatrevieux.araknemu.game.item.GameItemSet;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.SuperType;
import fr.quatrevieux.araknemu.game.item.effect.CharacteristicEffect;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.item.effect.mapping.EffectMapper;
import fr.quatrevieux.araknemu.game.item.type.Pet;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory for the pets
 *
 * The characteristics of the item template given as a range (ex: 1d80+0) are the maximum characteristics reachable by feeding the pet,
 * so they are not given to a new pet. The fixed characteristics (ex: 0d0+20) are given as is (pets which are not fed, like the game masters pets)
 */
public final class PetFactory implements ItemFactory {
    private final EffectMapper<CharacteristicEffect> characteristicMapper;
    private final EffectMapper<SpecialEffect> specialMapper;

    public PetFactory(EffectMapper<CharacteristicEffect> characteristicMapper, EffectMapper<SpecialEffect> specialMapper) {
        this.characteristicMapper = characteristicMapper;
        this.specialMapper = specialMapper;
    }

    @Override
    public Item create(ItemTemplate template, ItemType type, @Nullable GameItemSet set, boolean maximize) {
        final List<ItemTemplateEffectEntry> fixedEffects = new ArrayList<>();

        for (ItemTemplateEffectEntry effect : template.effects()) {
            if (effect.max() == 0 && effect.effect() != Effect.PET_LIFE) {
                fixedEffects.add(effect);
            }
        }

        final List<SpecialEffect> specials = new ArrayList<>();

        specials.add(Pet.lifeEffect(Pet.maxLife(template)));
        specials.addAll(specialMapper.create(fixedEffects, false));

        return new Pet(template, type, set, characteristicMapper.create(fixedEffects, false), specials);
    }

    @Override
    public Item retrieve(ItemTemplate template, ItemType type, @Nullable GameItemSet set, List<ItemTemplateEffectEntry> effects) {
        return new Pet(
            template,
            type,
            set,
            characteristicMapper.create(effects, false),
            specialMapper.create(effects, false)
        );
    }

    @Override
    public SuperType type() {
        return SuperType.PET;
    }
}
