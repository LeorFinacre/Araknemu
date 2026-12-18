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

package fr.quatrevieux.araknemu.game.item.effect.mapping;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.constant.EffectType;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffectTemplates;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.item.effect.UseEffect;
import fr.quatrevieux.araknemu.game.item.effect.use.ForgetGuildBoostEffect;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Map the effects of the tax collector forget potions (item type 86)
 * The effect "forget a spell level" applies to the tax collector boosts of the guild instead of the player spells
 * Other effects are mapped by the given mapper
 */
public final class EffectToTaxCollectorPotionMapping implements EffectMapper<UseEffect> {
    /**
     * Item type of the "Potion d'oubli Percepteur"
     */
    public static final int ITEM_TYPE = 86;

    private final ItemEffectTemplates templates;
    private final EffectMapper<UseEffect> mapper;
    private final ForgetGuildBoostEffect forgetBoost = new ForgetGuildBoostEffect();

    public EffectToTaxCollectorPotionMapping(ItemEffectTemplates templates, EffectMapper<UseEffect> mapper) {
        this.templates = templates;
        this.mapper = mapper;
    }

    @Override
    public UseEffect create(ItemTemplateEffectEntry entry, boolean maximize) {
        if (entry.effect() != Effect.FORGOT_SPELL_LEVEL) {
            return mapper.create(entry, maximize);
        }

        return new UseEffect(forgetBoost, entry.effect(), new int[] {entry.min(), entry.max(), entry.special()});
    }

    @Override
    public List<UseEffect> create(List<ItemTemplateEffectEntry> effects, boolean maximize) {
        return effects
            .stream()
            .filter(e -> templates.type(e.effect()) == EffectType.USE)
            .map(e -> create(e, maximize))
            .collect(Collectors.toList())
        ;
    }
}
