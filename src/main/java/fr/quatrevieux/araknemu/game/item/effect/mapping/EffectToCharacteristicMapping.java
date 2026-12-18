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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.item.effect.mapping;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.constant.EffectType;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemEffectTemplate;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffectTemplates;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.item.effect.CharacteristicEffect;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/**
 * Map item effect to characteristic
 */
public final class EffectToCharacteristicMapping implements EffectMapper<CharacteristicEffect> {
    private final ItemEffectTemplates templates;
    private volatile @MonotonicNonNull Map<Effect, MappedCharacteristic> map;

    private final RandomUtil random = new RandomUtil();

    public EffectToCharacteristicMapping(ItemEffectTemplates templates) {
        this.templates = templates;
    }

    @Override
    public CharacteristicEffect create(ItemTemplateEffectEntry effect, boolean maximize) {
        return maximize ? createMaximize(effect) : createRandom(effect);
    }

    @Override
    public List<CharacteristicEffect> create(List<ItemTemplateEffectEntry> effects, boolean maximize) {
        return effects
            .stream()
            .filter(effect -> map().containsKey(effect.effect()))
            .map(effect -> create(effect, maximize))
            .collect(Collectors.toList())
        ;
    }

    /**
     * Check if the effect is a negative effect
     *
     * @throws NoSuchElementException When effect is not registered
     */
    public boolean isNegative(Effect effect) {
        return get(effect).multiplier < 0;
    }

    /**
     * Create a new characteristic effect
     *
     * @param effect The effect
     * @param value The effect value
     *
     * @throws NoSuchElementException When effect is not registered
     */
    public CharacteristicEffect create(Effect effect, @NonNegative int value) {
        final MappedCharacteristic mapped = get(effect);

        return new CharacteristicEffect(effect, value, mapped.multiplier, mapped.characteristic);
    }

    /**
     * Create new characteristic effect with random value
     */
    public CharacteristicEffect createRandom(ItemTemplateEffectEntry entry) {
        int value = entry.min();

        if (entry.max() > value) {
            value = random.rand(value, entry.max());
        }

        return create(entry.effect(), value);
    }

    /**
     * Create new characteristic effect with maximal value
     */
    public CharacteristicEffect createMaximize(ItemTemplateEffectEntry entry) {
        final int value;

        if (isNegative(entry.effect())) {
            value = entry.min();
        } else {
            value = Math.max(entry.min(), entry.max());
        }

        return create(entry.effect(), value);
    }

    private MappedCharacteristic get(Effect effect) {
        final MappedCharacteristic mapped = map().get(effect);

        if (mapped == null) {
            throw new NoSuchElementException("Characteristic effect " + effect + " is not found");
        }

        return mapped;
    }

    /**
     * Build the mapping from the effects data, on the first use
     */
    private Map<Effect, MappedCharacteristic> map() {
        Map<Effect, MappedCharacteristic> map = this.map;

        if (map != null) {
            return map;
        }

        synchronized (this) {
            map = this.map;

            if (map == null) {
                map = new EnumMap<>(Effect.class);

                for (ItemEffectTemplate template : templates.byType(EffectType.CHARACTERISTIC)) {
                    final Characteristic characteristic = template.characteristic();

                    if (characteristic != null) {
                        map.put(Effect.byId(template.id()), new MappedCharacteristic(template.multiplier(), characteristic));
                    }
                }

                this.map = map;
            }

            return map;
        }
    }

    private static class MappedCharacteristic {
        private final int multiplier;
        private final Characteristic characteristic;

        public MappedCharacteristic(int multiplier, Characteristic characteristic) {
            this.multiplier = multiplier;
            this.characteristic = characteristic;
        }
    }
}
