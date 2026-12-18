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

package fr.quatrevieux.araknemu.game.job.smithmagic;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.constant.EffectType;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffectTemplates;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Effects of an item modified by the smithmagic
 *
 * The characteristic effects are grouped by line (positive and negative effect of the same characteristic),
 * with a signed value. The other effects are kept as is.
 */
public final class SmithmagicEffects {
    private final ItemEffectTemplates templates;
    private final List<ItemTemplateEffectEntry> effects;

    public SmithmagicEffects(ItemEffectTemplates templates, List<ItemTemplateEffectEntry> effects) {
        this.templates = templates;
        this.effects = new ArrayList<>(effects);
    }

    /**
     * Get the signed value of a characteristic line
     *
     * @return The value, or 0 if the item has not the characteristic
     */
    public int value(SmithmagicCharacteristic characteristic) {
        int value = 0;

        for (ItemTemplateEffectEntry effect : effects) {
            if (SmithmagicCharacteristic.byEffect(effect.effect()) == characteristic) {
                value += characteristic.sign(effect.effect()) * effect.min();
            }
        }

        return value;
    }

    /**
     * Change the value of a characteristic line
     * The line keeps its position on the item, or it's added at the end of the characteristics
     *
     * @param characteristic The line to change
     * @param value The new signed value. If 0, the line is removed.
     */
    public void set(SmithmagicCharacteristic characteristic, int value) {
        int position = -1;

        for (int i = 0; i < effects.size(); ++i) {
            if (SmithmagicCharacteristic.byEffect(effects.get(i).effect()) == characteristic) {
                position = i;
                break;
            }
        }

        effects.removeIf(effect -> SmithmagicCharacteristic.byEffect(effect.effect()) == characteristic);

        final Effect effect = value > 0 ? characteristic.positive() : characteristic.negative();

        if (value == 0 || effect == null) {
            return;
        }

        final ItemTemplateEffectEntry entry = new ItemTemplateEffectEntry(effect, Math.abs(value), 0, 0, "0d0+" + Math.abs(value));

        if (position == -1) {
            effects.add(lastCharacteristicPosition(), entry);
        } else {
            effects.add(position, entry);
        }
    }

    /**
     * Get all the characteristic lines of the item, with their signed value
     */
    public Map<SmithmagicCharacteristic, Integer> lines() {
        final Map<SmithmagicCharacteristic, Integer> lines = new LinkedHashMap<>();

        for (ItemTemplateEffectEntry effect : effects) {
            final SmithmagicCharacteristic characteristic = SmithmagicCharacteristic.byEffect(effect.effect());

            if (characteristic != null) {
                lines.merge(characteristic, characteristic.sign(effect.effect()) * effect.min(), Integer::sum);
            }
        }

        lines.values().removeIf(value -> value == 0);

        return lines;
    }

    /**
     * Get the weight stored in the well of the item
     * The well absorbs the losses of the next smithmagic operations
     */
    public int well() {
        final ItemTemplateEffectEntry well = find(Effect.SMITHMAGIC_WELL);

        return well != null ? well.min() : 0;
    }

    /**
     * Change the weight stored in the well
     *
     * @param well The new weight. If 0, the well effect is removed.
     */
    public void setWell(int well) {
        effects.removeIf(effect -> effect.effect() == Effect.SMITHMAGIC_WELL);

        if (well > 0) {
            effects.add(new ItemTemplateEffectEntry(Effect.SMITHMAGIC_WELL, well, 0, 0, ""));
        }
    }

    /**
     * Sign the item with the name of the smithmagus
     * The previous signature is replaced
     */
    public void sign(String name) {
        effects.removeIf(effect -> effect.effect() == Effect.MODIFIED_BY);
        effects.add(new ItemTemplateEffectEntry(Effect.MODIFIED_BY, 0, 0, 0, name));
    }

    /**
     * Check if the weapon has neutral damage, which can be changed to another element
     */
    public boolean hasNeutralDamage() {
        return find(Effect.INFLICT_DAMAGE_NEUTRAL) != null;
    }

    /**
     * Change the neutral damage of a weapon to another element
     *
     * @param element The new damage effect
     * @param percent The percent of the damage kept
     */
    public void changeElement(Effect element, int percent) {
        for (int i = 0; i < effects.size(); ++i) {
            final ItemTemplateEffectEntry effect = effects.get(i);

            if (effect.effect() != Effect.INFLICT_DAMAGE_NEUTRAL) {
                continue;
            }

            final int min = Math.max(effect.min() * percent / 100, 1);
            final int max = Math.max(effect.max() * percent / 100, min);

            effects.set(i, new ItemTemplateEffectEntry(element, min, max, effect.special(), "1d" + (max - min + 1) + "+" + (min - 1)));
        }
    }

    /**
     * Get the effects to store on the item
     */
    public List<ItemTemplateEffectEntry> toList() {
        return new ArrayList<>(effects);
    }

    private @Nullable ItemTemplateEffectEntry find(Effect type) {
        for (ItemTemplateEffectEntry effect : effects) {
            if (effect.effect() == type) {
                return effect;
            }
        }

        return null;
    }

    /**
     * Position after the last characteristic line, or before the special effects if there is no characteristic
     */
    private int lastCharacteristicPosition() {
        int position = 0;

        for (int i = 0; i < effects.size(); ++i) {
            final Effect effect = effects.get(i).effect();

            if (SmithmagicCharacteristic.byEffect(effect) != null || templates.type(effect) == EffectType.WEAPON) {
                position = i + 1;
            }
        }

        return position;
    }
}
