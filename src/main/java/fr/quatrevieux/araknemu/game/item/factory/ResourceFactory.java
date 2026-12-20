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

package fr.quatrevieux.araknemu.game.item.factory;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemType;
import fr.quatrevieux.araknemu.game.item.GameItemSet;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.SuperType;
import fr.quatrevieux.araknemu.game.item.effect.DisplayEffect;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.item.effect.mapping.EffectMapper;
import fr.quatrevieux.araknemu.game.item.type.Resource;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Factory for resources.
 * Will be used as default factory
 *
 * The special effects are kept on the item. The other effects of the template (like the characteristic of a rune)
 * are only displayed by the client : they are always taken from the template, so the items stored without them get them back.
 */
public final class ResourceFactory implements ItemFactory {
    private final SuperType type;
    private final EffectMapper<SpecialEffect> specialEffectEffectMapper;

    public ResourceFactory(EffectMapper<SpecialEffect> specialEffectEffectMapper) {
        this(SuperType.RESOURCE, specialEffectEffectMapper);
    }

    /**
     * @param type The handled super type : the items without characteristics nor use, like the resources or the quest items
     */
    public ResourceFactory(SuperType type, EffectMapper<SpecialEffect> specialEffectEffectMapper) {
        this.type = type;
        this.specialEffectEffectMapper = specialEffectEffectMapper;
    }

    @Override
    public Item create(ItemTemplate template, ItemType type, @Nullable GameItemSet set, boolean maximize) {
        return create(template, type, template.effects(), maximize);
    }

    @Override
    public Item retrieve(ItemTemplate template, ItemType type, @Nullable GameItemSet set, List<ItemTemplateEffectEntry> effects) {
        return create(template, type, effects, false);
    }

    @Override
    public SuperType type() {
        return type;
    }

    private Item create(ItemTemplate template, ItemType type, List<ItemTemplateEffectEntry> effects, boolean maximize) {
        return new Resource(
            template,
            type,
            specialEffectEffectMapper.create(effects, maximize),
            displayed(template)
        );
    }

    /**
     * Get the effects of the template which are not special effects
     */
    private List<DisplayEffect> displayed(ItemTemplate template) {
        if (template.effects().isEmpty()) {
            return Collections.emptyList();
        }

        final Set<Effect> specials = EnumSet.noneOf(Effect.class);

        for (SpecialEffect special : specialEffectEffectMapper.create(template.effects(), false)) {
            specials.add(special.effect());
        }

        return template.effects().stream()
            .filter(effect -> !specials.contains(effect.effect()))
            .map(DisplayEffect::new)
            .collect(Collectors.toList())
        ;
    }
}
