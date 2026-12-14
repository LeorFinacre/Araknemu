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

import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Smithmagic rune : add points of a characteristic on an item
 */
public final class Rune {
    /**
     * Item type of the runes
     */
    public static final int ITEM_TYPE = 78;

    private final int templateId;
    private final SmithmagicCharacteristic characteristic;
    private final @Positive int bonus;

    public Rune(int templateId, SmithmagicCharacteristic characteristic, @Positive int bonus) {
        this.templateId = templateId;
        this.characteristic = characteristic;
        this.bonus = bonus;
    }

    /**
     * The item template id of the rune
     */
    public int templateId() {
        return templateId;
    }

    /**
     * The characteristic line modified by the rune
     */
    public SmithmagicCharacteristic characteristic() {
        return characteristic;
    }

    /**
     * Number of points added by the rune
     */
    public @Positive int bonus() {
        return bonus;
    }

    /**
     * The weight of the rune : the weight of the characteristic multiplied by the bonus
     */
    public double weight() {
        return characteristic.weight() * bonus;
    }

    /**
     * Create the rune from its item template
     * The characteristic and the bonus are given by the first effect of the template
     *
     * @return The rune, or null if the item is not a rune, or if its effect cannot be applied by the smithmagic
     */
    public static @Nullable Rune fromTemplate(ItemTemplate template) {
        if (template.type() != ITEM_TYPE || template.effects().isEmpty()) {
            return null;
        }

        final ItemTemplateEffectEntry effect = template.effects().get(0);
        final SmithmagicCharacteristic characteristic = SmithmagicCharacteristic.byEffect(effect.effect());
        final int bonus = effect.min();

        if (characteristic == null || characteristic.positive() != effect.effect() || bonus <= 0) {
            return null;
        }

        return new Rune(template.id(), characteristic, bonus);
    }
}
