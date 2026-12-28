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

package fr.quatrevieux.araknemu.game.item.effect.mapping;

import fr.quatrevieux.araknemu.game.item.effect.TestItemEffectTemplates;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.item.effect.UseEffect;
import fr.quatrevieux.araknemu.game.item.effect.use.ForgetJobEffect;
import fr.quatrevieux.araknemu.game.item.effect.use.ForgetSpellLevelEffect;
import fr.quatrevieux.araknemu.game.item.effect.use.ReturnToSavePointEffect;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;
import fr.quatrevieux.araknemu.game.spell.SpellService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EffectToUseMappingTest extends GameBaseCase {
    private EffectToUseMapping mapping;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        mapping = new EffectToUseMapping(TestItemEffectTemplates.templates(), 
            container.get(SpellService.class),
            () -> container.get(EnergyService.class),
            () -> container.get(JobService.class),
            () -> container.get(ExplorationMapService.class)
        );
    }

    @Test
    void createEffectNotHandled() {
        UseEffect effect = mapping.create(new ItemTemplateEffectEntry(Effect.INVOKE_CAPTURE, 1, 2, 3, ""));

        assertEquals(Effect.INVOKE_CAPTURE, effect.effect());
        assertArrayEquals(new int[] {1, 2, 3}, effect.arguments());
    }

    @Test
    void createEffectHandled() {
        UseEffect effect = mapping.create(new ItemTemplateEffectEntry(Effect.ADD_CHARACT_AGILITY, 1, 2, 0, ""));

        assertEquals(Effect.ADD_CHARACT_AGILITY, effect.effect());
        assertArrayEquals(new int[] {1, 2, 0}, effect.arguments());
    }

    @Test
    void createForgetEffects() throws Exception {
        assertInstanceOf(ForgetSpellLevelEffect.class, this.<Object>readField(mapping.create(new ItemTemplateEffectEntry(Effect.FORGOT_SPELL_LEVEL, 0, 0, 3, "")), "handler"));
        assertInstanceOf(ForgetJobEffect.class, this.<Object>readField(mapping.create(new ItemTemplateEffectEntry(Effect.FORGOT_JOB, 0, 0, 2, "")), "handler"));
    }

    @Test
    void createAddJobExperience() throws Exception {
        assertInstanceOf(fr.quatrevieux.araknemu.game.item.effect.use.AddJobExperienceEffect.class, this.<Object>readField(mapping.create(new ItemTemplateEffectEntry(Effect.ADD_JOB_XP, 0, 2, 100, "")), "handler"));
    }

    @Test
    void createReturnToSavePoint() throws Exception {
        assertInstanceOf(ReturnToSavePointEffect.class, this.<Object>readField(mapping.create(new ItemTemplateEffectEntry(Effect.RETURN_TO_SAVE_POINT, 0, 0, 1, "")), "handler"));
    }

    @Test
    void createFromList() {
        List<UseEffect> effects = mapping.create(
            Arrays.asList(
                new ItemTemplateEffectEntry(Effect.ADD_LIFE, 10, 100, 0, ""),
                new ItemTemplateEffectEntry(Effect.SUB_INITIATIVE, 32, 0, 0, "")
            )
        );

        assertCount(1, effects);
        assertEquals(Effect.ADD_LIFE, effects.get(0).effect());
        assertArrayEquals(new int[] {10, 100, 0}, effects.get(0).arguments());
    }
}
