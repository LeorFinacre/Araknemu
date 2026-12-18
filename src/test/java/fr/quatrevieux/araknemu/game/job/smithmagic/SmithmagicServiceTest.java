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

import fr.quatrevieux.araknemu.game.item.effect.ItemEffectTemplates;
import fr.quatrevieux.araknemu.game.item.effect.TestItemEffectTemplates;
import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobToolRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerJobRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.JobService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.stream.Collectors;

import static fr.quatrevieux.araknemu.game.job.smithmagic.SmithmagicEffectsTest.assertEffect;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SmithmagicServiceTest extends GameBaseCase {
    private SmithmagicService service;
    private RandomUtil random;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushJobSkill(new JobSkill(6, 2, 303, 1));
        dataSet.pushJobSkill(new JobSkill(101, 2, 0, 1));
        dataSet.pushJobSkill(new JobSkill(169, 63, 0, 1));
        dataSet.pushJobSkill(new JobSkill(113, 44, 0, 1));

        random = Mockito.mock(RandomUtil.class);
        service = new SmithmagicService(
            container.get(ItemService.class),
            new JobService(container.get(PlayerJobRepository.class), container.get(JobSkillRepository.class), container.get(JobToolRepository.class)),
            random,
            container.get(ItemEffectTemplates.class)
        );
    }

    @Test
    void skills() {
        assertEquals(Arrays.asList(113, 169), service.skills().stream().map(JobSkill::id).sorted().collect(Collectors.toList()));
    }

    @Test
    void itemType() {
        assertEquals(1, service.itemType(169));
        assertEquals(6, service.itemType(113));
        assertEquals(81, service.itemType(167));
        assertNull(service.itemType(101));
    }

    @Test
    void applyRuneCriticalSuccess() {
        Mockito.when(random.rand(1, 100)).thenReturn(18);

        SmithmagicEffects item = SmithmagicChanceTest.item(5, 20, 3);
        item.setWell(4);

        assertEquals(SmithmagicService.Result.CRITICAL_SUCCESS, service.applyRune(SmithmagicChanceTest.amulet(), item, SmithmagicChanceTest.rune(SmithmagicCharacteristic.STRENGTH, 1)));
        assertEquals(6, item.value(SmithmagicCharacteristic.STRENGTH));
        assertEquals(20, item.value(SmithmagicCharacteristic.VITALITY));
        assertEquals(3, item.value(SmithmagicCharacteristic.WISDOM));
        assertEquals(4, item.well());
    }

    @Test
    void applyRuneNeutralSuccess() {
        Mockito.when(random.rand(1, 100)).thenReturn(30);
        Mockito.when(random.rand(0, 1)).thenReturn(0); // Vitality
        Mockito.when(random.rand(1, 4)).thenReturn(4);

        SmithmagicEffects item = SmithmagicChanceTest.item(5, 20, 3);

        assertEquals(SmithmagicService.Result.NEUTRAL_SUCCESS, service.applyRune(SmithmagicChanceTest.amulet(), item, SmithmagicChanceTest.rune(SmithmagicCharacteristic.STRENGTH, 1)));
        assertEquals(6, item.value(SmithmagicCharacteristic.STRENGTH));
        assertEquals(16, item.value(SmithmagicCharacteristic.VITALITY));
        assertEquals(3, item.value(SmithmagicCharacteristic.WISDOM));
        assertEquals(0, item.well());
    }

    @Test
    void applyRuneFailureShouldStoreTheExcessInTheWell() {
        Mockito.when(random.rand(1, 100)).thenReturn(90);
        Mockito.when(random.rand(0, 2)).thenReturn(2); // Wisdom
        Mockito.when(random.rand(1, 1)).thenReturn(1);

        SmithmagicEffects item = SmithmagicChanceTest.item(5, 20, 3);

        assertEquals(SmithmagicService.Result.FAILURE, service.applyRune(SmithmagicChanceTest.amulet(), item, SmithmagicChanceTest.rune(SmithmagicCharacteristic.STRENGTH, 1)));
        assertEquals(5, item.value(SmithmagicCharacteristic.STRENGTH));
        assertEquals(20, item.value(SmithmagicCharacteristic.VITALITY));
        assertEquals(2, item.value(SmithmagicCharacteristic.WISDOM));
        assertEquals(2, item.well());
    }

    @Test
    void applyRuneFailureAbsorbedByTheWell() {
        Mockito.when(random.rand(1, 100)).thenReturn(90);

        SmithmagicEffects item = SmithmagicChanceTest.item(5, 20, 3);
        item.setWell(5);

        assertEquals(SmithmagicService.Result.FAILURE, service.applyRune(SmithmagicChanceTest.amulet(), item, SmithmagicChanceTest.rune(SmithmagicCharacteristic.STRENGTH, 1)));
        assertEquals(5, item.value(SmithmagicCharacteristic.STRENGTH));
        assertEquals(20, item.value(SmithmagicCharacteristic.VITALITY));
        assertEquals(3, item.value(SmithmagicCharacteristic.WISDOM));
        assertEquals(4, item.well());
    }

    @Test
    void applyRuneFailureShouldRemoveTheExoticLinesFirst() {
        Mockito.when(random.rand(1, 100)).thenReturn(100);
        Mockito.when(random.rand(0, 0)).thenReturn(0);
        Mockito.when(random.rand(1, 10)).thenReturn(3);
        Mockito.when(random.rand(1, 7)).thenReturn(7);

        SmithmagicEffects item = SmithmagicChanceTest.item(5, 20, 3);
        item.set(SmithmagicCharacteristic.INTELLIGENCE, 20);

        assertEquals(SmithmagicService.Result.FAILURE, service.applyRune(SmithmagicChanceTest.amulet(), item, SmithmagicChanceTest.rune(SmithmagicCharacteristic.STRENGTH, 10)));
        assertEquals(10, item.value(SmithmagicCharacteristic.INTELLIGENCE));
        assertEquals(5, item.value(SmithmagicCharacteristic.STRENGTH));
        assertEquals(20, item.value(SmithmagicCharacteristic.VITALITY));
        assertEquals(3, item.value(SmithmagicCharacteristic.WISDOM));
        assertEquals(0, item.well());
    }

    @Test
    void applyPotion() {
        SmithmagicEffects weapon = new SmithmagicEffects(TestItemEffectTemplates.templates(), Arrays.asList(new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_NEUTRAL, 10, 20, 0, "1d11+9")));
        ElementPotion potion = new ElementPotion(1345, Effect.INFLICT_DAMAGE_FIRE, 50);

        Mockito.when(random.rand(1, 100)).thenReturn(23);
        assertFalse(service.applyPotion(weapon, potion, 100, 100));
        assertTrue(weapon.hasNeutralDamage());

        Mockito.when(random.rand(1, 100)).thenReturn(22);
        assertTrue(service.applyPotion(weapon, potion, 100, 100));
        assertEffect(new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_FIRE, 8, 17, 0, "1d10+7"), weapon.toList().get(0));
    }

    @Test
    void experience() {
        assertEquals(10, service.experience(1, 1));
        assertEquals(50, service.experience(1, 100));
        assertEquals(50, service.experience(20, 30));
        assertEquals(10, service.experience(40, 1));
        assertEquals(100, service.experience(40, 100));
        assertEquals(25, service.experience(60, 3));
        assertEquals(250, service.experience(60, 51));
        assertEquals(100, service.experience(90, 10));
        assertEquals(1000, service.experience(110, 90));
        assertEquals(250, service.experience(140, 3));
        assertEquals(500, service.experience(160, 5));
        assertEquals(500, service.experience(190, 1));
        assertEquals(1000, service.experience(190, 2));
    }
}
