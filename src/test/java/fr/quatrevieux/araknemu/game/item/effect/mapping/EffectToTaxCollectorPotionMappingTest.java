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

import fr.quatrevieux.araknemu.game.item.effect.TestItemEffectTemplates;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.effect.UseEffect;
import fr.quatrevieux.araknemu.game.item.effect.use.AddLifeEffect;
import fr.quatrevieux.araknemu.game.item.effect.use.ForgetGuildBoostEffect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EffectToTaxCollectorPotionMappingTest extends GameBaseCase {
    private EffectToTaxCollectorPotionMapping mapping;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        mapping = new EffectToTaxCollectorPotionMapping(TestItemEffectTemplates.templates(), container.get(EffectToUseMapping.class));
    }

    @Test
    void createForgetEffect() throws Exception {
        UseEffect effect = mapping.create(new ItemTemplateEffectEntry(Effect.FORGOT_SPELL_LEVEL, 451, 0, 0, "0d0+451"));

        assertEquals(Effect.FORGOT_SPELL_LEVEL, effect.effect());
        assertArrayEquals(new int[] {451, 0, 0}, effect.arguments());
        assertInstanceOf(ForgetGuildBoostEffect.class, this.<Object>readField(effect, "handler"));
    }

    @Test
    void createOtherEffectShouldUseTheMapper() throws Exception {
        UseEffect effect = mapping.create(new ItemTemplateEffectEntry(Effect.ADD_LIFE, 10, 20, 0, ""));

        assertEquals(Effect.ADD_LIFE, effect.effect());
        assertInstanceOf(AddLifeEffect.class, this.<Object>readField(effect, "handler"));
    }

    @Test
    void createFromListShouldKeepOnlyUseEffects() {
        List<UseEffect> effects = mapping.create(Arrays.asList(
            new ItemTemplateEffectEntry(Effect.FORGOT_SPELL_LEVEL, 451, 0, 0, "0d0+451"),
            new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 10, 0, 0, "")
        ), false);

        assertCount(1, effects);
        assertEquals(Effect.FORGOT_SPELL_LEVEL, effects.get(0).effect());
    }
}
