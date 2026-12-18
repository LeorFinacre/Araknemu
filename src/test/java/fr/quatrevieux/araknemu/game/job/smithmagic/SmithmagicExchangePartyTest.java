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
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerJob;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerJobRepository;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobToolRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.game.condition.PlayerConditions;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobExperience;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.job.CraftIcon;
import fr.quatrevieux.araknemu.network.game.out.job.CraftResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static fr.quatrevieux.araknemu.game.job.smithmagic.SmithmagicEffectsTest.assertEffect;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SmithmagicExchangePartyTest extends GameBaseCase {
    private ExplorationPlayer player;
    private JobService jobService;
    private SmithmagicService service;
    private RandomUtil random;
    private GameJob job;
    private SmithmagicExchangeParty party;
    private InventoryEntry amulet;
    private InventoryEntry rune;
    private InventoryEntry signature;
    private InventoryEntry potion;
    private InventoryEntry other;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushItemTemplates().pushItemSets();
        dataSet.pushItemTemplate(SmithmagicChanceTest.amulet());
        dataSet.pushItemTemplate(new ItemTemplate(1519, 78, "Rune Fo", 10, Arrays.asList(new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 1, 0, 0, "0d0+1")), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(7508, 50, "Rune de Signature", 50, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(1345, 26, "Potion d'Incendie", 50, Arrays.asList(new ItemTemplateEffectEntry(Effect.CHANGE_ATTACK_ELEMENT, 0, 0, 0, "0d0+0")), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(90004, 38, "Other", 1, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushJobSkill(new JobSkill(169, 63, 0, 1));

        player = explorationPlayer();
        jobService = new JobService(container.get(PlayerJobRepository.class), container.get(JobSkillRepository.class), container.get(JobToolRepository.class));
        random = Mockito.mock(RandomUtil.class);
        service = new SmithmagicService(container.get(ItemService.class), jobService, random, container.get(ItemEffectTemplates.class));

        jobService.learn(player.player(), Job.JEWELLER).addExperience(JobExperience.min(65));
        job = jobService.learn(player.player(), Job.JEWELMAGUS);

        ItemService itemService = container.get(ItemService.class);

        amulet = player.inventory().add(itemService.retrieve(90010, SmithmagicChanceTest.item(5, 20, 3).toList()));
        rune = player.inventory().add(itemService.create(1519), 5);
        signature = player.inventory().add(itemService.create(7508), 2);
        potion = player.inventory().add(itemService.create(1345), 1);
        other = player.inventory().add(itemService.create(90004), 1);

        party = new SmithmagicExchangeParty(player, job, new JobSkill(169, 63, 0, 1), 1, service);
        player.interactions().start(party.dialog());

        requestStack.clear();
    }

    @Test
    void getters() {
        assertEquals(ExchangeType.FACTORY_TABLE, party.type());
        assertSame(player, party.actor());
        assertNull(party.target());
        assertEquals(ExchangeCreated.withData(ExchangeType.FACTORY_TABLE, "3;169").toString(), party.created().toString());
    }

    @Test
    void open() {
        player.interactions().remove();

        service.open(player, job, new JobSkill(169, 63, 0, 1));

        assertTrue(player.interactions().get(ExchangeDialog.class).party() instanceof SmithmagicExchangeParty);
    }

    @Test
    void openNotASmithmagicSkill() {
        player.interactions().remove();

        service.open(player, job, new JobSkill(101, 63, 0, 1));

        assertFalse(player.interactions().busy());
    }

    @Test
    void leave() {
        party.leave();

        assertFalse(player.interactions().busy());
        requestStack.assertLast(ExchangeLeaved.accepted());
    }

    @Test
    void addIngredients() {
        party.item(amulet.id(), 1);
        requestStack.assertLast("EMKO+" + amulet.id() + "|1");

        party.item(rune.id(), 3);
        requestStack.assertLast("EMKO+" + rune.id() + "|3");

        party.item(rune.id(), 10);
        requestStack.assertLast("EMKO+" + rune.id() + "|5");

        party.item(rune.id(), -2);
        requestStack.assertLast("EMKO+" + rune.id() + "|3");

        party.item(amulet.id(), -1);
        requestStack.assertLast("EMKO-" + amulet.id());
    }

    @Test
    void addInvalidIngredients() {
        party.item(other.id(), 1);
        party.item(potion.id(), 1); // Not a weapon skill
        party.item(signature.id(), 1); // Level too low
        party.item(-1, 1);

        requestStack.assertEmpty();
    }

    @Test
    void addItemOnAnUsedSlot() {
        InventoryEntry otherAmulet = player.inventory().add(container.get(ItemService.class).retrieve(90010, SmithmagicChanceTest.item(1, 10, 1).toList()));

        party.item(amulet.id(), 1);
        requestStack.clear();

        party.item(otherAmulet.id(), 1);
        requestStack.assertEmpty();
    }

    @Test
    void toggleAcceptWithoutRune() {
        party.item(amulet.id(), 1);
        requestStack.clear();

        party.toggleAccept();

        requestStack.assertEmpty();
        assertEquals(5, rune.quantity());
    }

    @Test
    void criticalSuccess() {
        Mockito.when(random.rand(1, 100)).thenReturn(1);

        party.item(amulet.id(), 1);
        party.item(rune.id(), 3);
        requestStack.clear();

        party.toggleAccept();

        InventoryEntry modified = modifiedAmulet();

        assertEquals(6, new SmithmagicEffects(TestItemEffectTemplates.templates(), modified.effects()).value(SmithmagicCharacteristic.STRENGTH));
        assertEquals(4, rune.quantity());
        assertThrows(Exception.class, () -> player.inventory().get(amulet.id()));

        requestStack.assertOne(CraftResult.success(90010));
        requestStack.assertOne(CraftIcon.success(player.id(), 90010));
        requestStack.assertOne("EMKO-" + amulet.id());
        requestStack.assertOne("EMKO+" + modified.id() + "|1");
        requestStack.assertOne("EMKO+" + rune.id() + "|2");
        assertEquals(JobExperience.min(1) + 10, job.experience());
    }

    @Test
    void neutralSuccess() {
        Mockito.when(random.rand(1, 100)).thenReturn(30);
        Mockito.when(random.rand(0, 1)).thenReturn(0);
        Mockito.when(random.rand(1, 4)).thenReturn(4);

        party.item(amulet.id(), 1);
        party.item(rune.id(), 1);
        requestStack.clear();

        party.toggleAccept();

        SmithmagicEffects effects = new SmithmagicEffects(TestItemEffectTemplates.templates(), modifiedAmulet().effects());

        assertEquals(6, effects.value(SmithmagicCharacteristic.STRENGTH));
        assertEquals(16, effects.value(SmithmagicCharacteristic.VITALITY));
        assertEquals(4, rune.quantity());

        requestStack.assertOne(Information.smithmagicNeutralSuccess());
        requestStack.assertOne(CraftResult.success(90010));
        requestStack.assertOne("EMKO-" + rune.id());
    }

    @Test
    void failure() {
        Mockito.when(random.rand(1, 100)).thenReturn(90);
        Mockito.when(random.rand(0, 2)).thenReturn(2);
        Mockito.when(random.rand(1, 1)).thenReturn(1);

        party.item(amulet.id(), 1);
        party.item(rune.id(), 1);
        requestStack.clear();

        party.toggleAccept();

        SmithmagicEffects effects = new SmithmagicEffects(TestItemEffectTemplates.templates(), modifiedAmulet().effects());

        assertEquals(5, effects.value(SmithmagicCharacteristic.STRENGTH));
        assertEquals(2, effects.value(SmithmagicCharacteristic.WISDOM));
        assertEquals(2, effects.well());
        assertEquals(JobExperience.min(1), job.experience());

        requestStack.assertOne(Information.smithmagicFailure());
        requestStack.assertOne(CraftResult.failed());
        requestStack.assertOne(CraftIcon.failed(player.id(), 90010));
    }

    @Test
    void failureWithTheLastRuneShouldClearTheTableBeforeRemovingTheRune() throws Exception {
        Mockito.when(random.rand(1, 100)).thenReturn(90);
        Mockito.when(random.rand(0, 2)).thenReturn(2);
        Mockito.when(random.rand(1, 1)).thenReturn(1);

        rune.remove(4);
        party.item(amulet.id(), 1);
        party.item(rune.id(), 1);
        requestStack.clear();

        party.toggleAccept();

        // Packets in the sending order
        List<String> packets = requestStack.channel.getMessages().stream().map(Object::toString).collect(Collectors.toList());

        assertTrue(packets.contains("EMKO-" + rune.id()));
        assertTrue(packets.indexOf(CraftResult.failed().toString()) < packets.indexOf("EMKO-" + rune.id()));
        assertEquals(0, PlayerConditions.quantity(player.player(), 1519));
    }

    @Test
    void signature() {
        Mockito.when(random.rand(1, 100)).thenReturn(1);
        job.addExperience(JobExperience.min(100));

        party.item(amulet.id(), 1);
        party.item(rune.id(), 1);
        party.item(signature.id(), 2);
        requestStack.assertLast("EMKO+" + signature.id() + "|1");

        party.toggleAccept();

        List<ItemTemplateEffectEntry> effects = modifiedAmulet().effects();

        assertEffect(new ItemTemplateEffectEntry(Effect.MODIFIED_BY, 0, 0, 0, player.player().name()), effects.get(effects.size() - 1));
        assertEquals(1, signature.quantity());
    }

    @Test
    void potionOnWeapon() {
        Mockito.when(random.rand(1, 100)).thenReturn(1);

        GameJob swordmagus = new GameJob(Job.SWORD_SMITHMAGUS, new PlayerJob(player.id(), 44, JobExperience.min(100)), new ArrayList<>());
        InventoryEntry sword = player.inventory().add(container.get(ItemService.class).retrieve(40, Arrays.asList(new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_NEUTRAL, 1, 7, 0, "1d7+0"))));

        party = new SmithmagicExchangeParty(player, swordmagus, new JobSkill(113, 44, 0, 1), 6, service);
        party.item(sword.id(), 1);
        party.item(potion.id(), 1);
        party.toggleAccept();

        InventoryEntry modified = null;

        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == 40) {
                modified = entry;
            }
        }

        assertEquals(1, modified.effects().size());
        assertEffect(new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_FIRE, 1, 5, 0, "1d5+0"), modified.effects().get(0));
        assertEquals(0, potion.quantity());
        requestStack.assertOne(CraftResult.success(40));
    }

    @Test
    void kamas() {
        party.kamas(100);
        requestStack.assertEmpty();
    }

    private InventoryEntry modifiedAmulet() {
        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == 90010) {
                return entry;
            }
        }

        throw new IllegalStateException("Amulet not found");
    }
}
