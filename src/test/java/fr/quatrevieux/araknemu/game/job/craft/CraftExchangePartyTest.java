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

package fr.quatrevieux.araknemu.game.job.craft;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerJobRepository;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.entity.job.CraftRecipe;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.repository.job.CraftRecipeRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobToolRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobExperience;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.job.smithmagic.BreakingService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.job.CraftIcon;
import fr.quatrevieux.araknemu.network.game.out.job.CraftRepeat;
import fr.quatrevieux.araknemu.network.game.out.job.CraftResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CraftExchangePartyTest extends GameBaseCase {
    private ExplorationPlayer player;
    private JobService jobService;
    private CraftService craftService;
    private RandomUtil random;
    private ScheduledExecutorService executor;
    private List<Runnable> scheduled;
    private ScheduledFuture<?> future;
    private GameJob job;
    private JobSkill skill;
    private InventoryEntry plank;
    private InventoryEntry nail;
    private InventoryEntry other;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas().pushItemTemplates().pushItemSets();
        dataSet.pushItemTemplate(new ItemTemplate(90001, 38, "Plank", 1, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(90002, 38, "Nail", 1, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(90003, 38, "Box", 1, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(90004, 38, "Other", 1, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushJobSkill(new JobSkill(101, 2, 0, 1));

        Map<Integer, Integer> ingredients = new LinkedHashMap<>();
        ingredients.put(90001, 2);
        ingredients.put(90002, 1);
        dataSet.pushCraftRecipe(new CraftRecipe(101, 90003, ingredients));

        player = explorationPlayer();
        jobService = new JobService(container.get(PlayerJobRepository.class), container.get(JobSkillRepository.class), container.get(JobToolRepository.class));
        random = new RandomUtil();
        scheduled = new ArrayList<>();
        future = Mockito.mock(ScheduledFuture.class);
        executor = Mockito.mock(ScheduledExecutorService.class);
        Mockito.doAnswer(invocation -> {
            scheduled.add(invocation.getArgument(0));
            return future;
        }).when(executor).schedule(Mockito.any(Runnable.class), Mockito.eq((long) CraftService.REPEAT_DELAY), Mockito.eq(TimeUnit.MILLISECONDS));
        craftService = new CraftService(container.get(CraftRecipeRepository.class), jobService, container.get(ItemService.class), random, executor, container.get(BreakingService.class));
        job = jobService.learn(player.player(), Job.LUMBERJACK);
        skill = new JobSkill(101, 2, 0, 1);

        ItemService itemService = container.get(ItemService.class);
        plank = player.inventory().add(itemService.create(90001), 5);
        nail = player.inventory().add(itemService.create(90002), 3);
        other = player.inventory().add(itemService.create(90004), 1);

        requestStack.clear();
    }

    @Test
    void getters() {
        CraftExchangeParty party = new CraftExchangeParty(player, job, skill, craftService);

        assertEquals(ExchangeType.FACTORY_TABLE, party.type());
        assertSame(player, party.actor());
        assertNull(party.target());
        assertEquals("ECK3|2;101", party.created().toString());
    }

    @Test
    void start() {
        player.interactions().start(new CraftExchangeParty(player, job, skill, craftService).dialog());

        assertTrue(player.interactions().is(ExchangeDialog.class));
        requestStack.assertLast(ExchangeCreated.withData(ExchangeType.FACTORY_TABLE, "2;101"));
    }

    @Test
    void addAndRemoveIngredient() {
        open();

        dialog().item(plank.id(), 2);
        requestStack.assertLast("EMKO+" + plank.id() + "|2");

        dialog().item(plank.id(), 10);
        requestStack.assertLast("EMKO+" + plank.id() + "|5");

        dialog().item(plank.id(), -3);
        requestStack.assertLast("EMKO+" + plank.id() + "|2");

        dialog().item(plank.id(), -2);
        requestStack.assertLast("EMKO-" + plank.id());

        assertEquals(5, plank.quantity());
    }

    @Test
    void addIngredientNotFound() {
        open();

        dialog().item(404, 1);
        requestStack.assertEmpty();
    }

    @Test
    void addIngredientAllSlotsUsed() {
        open();

        dialog().item(plank.id(), 1);
        dialog().item(nail.id(), 1);
        requestStack.clear();

        dialog().item(other.id(), 1);
        requestStack.assertEmpty();

        // Existing ingredients can still be changed
        dialog().item(plank.id(), 1);
        requestStack.assertLast("EMKO+" + plank.id() + "|2");
    }

    @Test
    void craftSuccess() {
        jobService.addExperience(player.player(), job, JobExperience.min(40));
        open();

        dialog().item(plank.id(), 2);
        dialog().item(nail.id(), 1);
        requestStack.clear();

        dialog().accept();

        assertEquals(3, plank.quantity());
        assertEquals(2, nail.quantity());
        assertEquals(1, count(90003));
        assertEquals(JobExperience.min(40) + 10, job.experience());

        requestStack.assertOne("EMKO-" + plank.id());
        requestStack.assertOne("EMKO-" + nail.id());
        requestStack.assertOne(CraftResult.success(90003));
        requestStack.assertOne(CraftIcon.success(player.id(), 90003));
        requestStack.assertOne("JX|2;40;" + JobExperience.min(40) + ";" + (JobExperience.min(40) + 10) + ";" + JobExperience.next(40));
        assertTrue(player.interactions().is(ExchangeDialog.class));
    }

    @Test
    void craftWithoutJobAlwaysSucceedsWithoutExperience() {
        player.interactions().start(new CraftExchangeParty(player, null, new JobSkill(101, CraftService.NO_JOB, 0, 1), craftService).dialog());
        requestStack.assertLast(ExchangeCreated.withData(ExchangeType.FACTORY_TABLE, CraftService.BASE_CRAFT_SLOTS + ";101"));

        dialog().item(plank.id(), 2);
        dialog().item(nail.id(), 1);
        requestStack.clear();

        // Would fail with a job of level 1
        roll(false, 50);
        dialog().accept();

        assertEquals(3, plank.quantity());
        assertEquals(2, nail.quantity());
        assertEquals(1, count(90003));
        assertEquals(0, job.experience());

        requestStack.assertOne(CraftResult.success(90003));
        requestStack.assertOne(CraftIcon.success(player.id(), 90003));
        requestStack.assertNotContains(fr.quatrevieux.araknemu.network.game.out.job.JobXp.class);
    }

    @Test
    void breakItems() throws Exception {
        dataSet.pushRunes();

        ItemService itemService = container.get(ItemService.class);
        InventoryEntry amulet = player.inventory().add(itemService.retrieve(39, Arrays.asList(new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 60, 0, 0, "0d0+60"))));
        InventoryEntry rings = player.inventory().add(itemService.retrieve(849, Arrays.asList(new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 20, 0, 0, "0d0+20"))), 2);

        player.interactions().start(new CraftExchangeParty(player, null, new JobSkill(BreakingService.SKILL, CraftService.NO_JOB, 0, 1), craftService).dialog());
        requestStack.assertLast(ExchangeCreated.withData(ExchangeType.FACTORY_TABLE, CraftService.BASE_CRAFT_SLOTS + ";181"));
        requestStack.clear();

        // Only the equipment can be broken
        dialog().item(plank.id(), 2);
        requestStack.assertEmpty();

        dialog().item(amulet.id(), 1);
        dialog().item(rings.id(), 2);
        requestStack.clear();

        dialog().accept();

        assertEquals(0, count(39));
        assertEquals(0, count(849));
        assertEquals(5, plank.quantity());
        assertEquals(1, count(BreakingService.FRAGMENT));

        InventoryEntry fragment = null;

        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == BreakingService.FRAGMENT) {
                fragment = entry;
            }
        }

        // 60 strength on the amulet : power of at least 36, so at least 2 Ra Fo
        assertTrue(container.get(BreakingService.class).runes(fragment.item()).get(1551) >= 2);

        requestStack.assertOne(CraftResult.success(BreakingService.FRAGMENT));
        requestStack.assertOne(CraftIcon.success(player.id(), BreakingService.FRAGMENT));
        requestStack.assertOne(new fr.quatrevieux.araknemu.network.game.out.exchange.movement.local.LocalExchangeObject(amulet, 0));
        requestStack.assertOne(new fr.quatrevieux.araknemu.network.game.out.exchange.movement.distant.DistantExchangeObject(fragment, 1));

        // The item is removed from the table before being destroyed : else the client keeps displaying it into the inventory
        List<String> packets = requestStack.channel.getMessages().stream().map(Object::toString).collect(java.util.stream.Collectors.toList());
        assertTrue(packets.indexOf("EMKO-" + amulet.id()) < packets.indexOf("OR" + amulet.id()));
        assertTrue(packets.indexOf("EMKO-" + amulet.id()) >= 0);

        // The broken items are not available anymore
        party().repeat(2);
        runScheduled();
        requestStack.assertLast(CraftRepeat.missingIngredients());
    }

    @Test
    void craftFailed() {
        open();

        dialog().item(plank.id(), 2);
        dialog().item(nail.id(), 1);
        requestStack.clear();

        // Level 1 : 50% of success
        roll(false, 50);
        dialog().accept();

        assertEquals(3, plank.quantity());
        assertEquals(2, nail.quantity());
        assertEquals(0, count(90003));
        assertEquals(0, job.experience());

        requestStack.assertOne("EMKO-" + plank.id());
        requestStack.assertOne(CraftResult.failed());
        requestStack.assertOne(CraftIcon.failed(player.id(), 90003));
    }

    @Test
    void craftInvalidRecipeShouldConsumeTheIngredients() {
        open();

        dialog().item(plank.id(), 1);
        dialog().item(nail.id(), 1);
        requestStack.clear();

        dialog().accept();

        assertEquals(4, plank.quantity());
        assertEquals(2, nail.quantity());
        assertEquals(0, count(90003));
        assertEquals(0, job.experience());
        requestStack.assertOne("EMKO-" + plank.id());
        requestStack.assertOne("EMKO-" + nail.id());
        requestStack.assertOne(CraftResult.invalidRecipe());
        requestStack.assertOne(CraftIcon.invalidRecipe(player.id()));

        // The table is cleared
        requestStack.clear();
        dialog().accept();
        requestStack.assertEmpty();
    }

    @Test
    void craftWithMissingIngredientShouldBeInvalid() {
        open();

        dialog().item(plank.id(), 2);
        dialog().item(nail.id(), 1);
        plank.remove(4);
        requestStack.clear();

        dialog().accept();

        // Nothing is consumed
        assertEquals(0, count(90003));
        assertEquals(1, plank.quantity());
        assertEquals(3, nail.quantity());
        requestStack.assertOne(CraftResult.invalidRecipe());
    }

    @Test
    void craftWithoutIngredient() {
        open();

        dialog().accept();

        requestStack.assertEmpty();
    }

    @Test
    void kamasIgnored() {
        open();

        dialog().kamas(100);

        requestStack.assertEmpty();
    }

    @Test
    void leave() {
        open();

        dialog().leave();

        assertFalse(player.interactions().busy());
        requestStack.assertLast(ExchangeLeaved.accepted());
    }

    @Test
    void recipeLookup() {
        Map<Integer, Integer> ingredients = new LinkedHashMap<>();
        ingredients.put(90002, 1);
        ingredients.put(90001, 2);

        assertEquals(90003, craftService.recipe(101, ingredients).itemTemplateId());
        assertNull(craftService.recipe(102, ingredients));
        assertNull(craftService.recipe(101, Collections.singletonMap(90001, 2)));
    }

    @Test
    void repeat() {
        craftOnce();

        party().repeat(1);
        assertEquals(1, scheduled.size());
        assertEquals(1, count(90003));

        runScheduled();

        assertEquals(2, count(90003));
        assertEquals(1, plank.quantity());
        assertEquals(1, nail.quantity());
        requestStack.assertOne(CraftRepeat.progress(0));
        requestStack.assertOne(CraftResult.success(90003));
        requestStack.assertLast(CraftRepeat.finished());
        assertTrue(scheduled.isEmpty());
    }

    @Test
    void repeatShouldStopWhenIngredientsAreMissing() {
        craftOnce();

        party().repeat(5);
        runScheduled();
        assertEquals(2, count(90003));
        requestStack.assertOne(CraftRepeat.progress(4));

        requestStack.clear();
        runScheduled();

        assertEquals(2, count(90003));
        requestStack.assertAll(CraftRepeat.missingIngredients());
        assertTrue(scheduled.isEmpty());
    }

    @Test
    void repeatAfterInvalidRecipe() {
        open();
        dialog().item(plank.id(), 1);
        dialog().accept();
        requestStack.clear();

        party().repeat(2);

        requestStack.assertAll(CraftRepeat.invalidRecipe());
        assertTrue(scheduled.isEmpty());
        assertEquals(4, plank.quantity());
    }

    @Test
    void repeatWithoutCraft() {
        open();

        party().repeat(2);

        requestStack.assertAll(CraftRepeat.invalidRecipe());
        assertTrue(scheduled.isEmpty());
    }

    @Test
    void repeatWithInvalidCount() {
        craftOnce();

        party().repeat(0);

        requestStack.assertEmpty();
        assertTrue(scheduled.isEmpty());
    }

    @Test
    void stopRepeat() {
        craftOnce();
        party().repeat(1);

        party().stopRepeat();
        requestStack.assertAll(CraftRepeat.interrupted());
        Mockito.verify(future).cancel(false);

        requestStack.clear();
        runScheduled();

        requestStack.assertEmpty();
        assertEquals(1, count(90003));
    }

    @Test
    void stopRepeatWithoutRepeat() {
        open();

        party().stopRepeat();

        requestStack.assertEmpty();
    }

    @Test
    void itemAndAcceptAreIgnoredDuringRepeat() {
        craftOnce();
        party().repeat(1);

        dialog().item(plank.id(), 2);
        dialog().accept();

        requestStack.assertEmpty();
        assertEquals(1, count(90003));
    }

    @Test
    void leaveShouldStopRepeat() {
        craftOnce();
        party().repeat(1);

        dialog().leave();
        Mockito.verify(future).cancel(false);

        requestStack.clear();
        runScheduled();

        requestStack.assertEmpty();
        assertEquals(1, count(90003));
    }

    @Test
    void replay() {
        craftOnce();

        party().replay();

        requestStack.assertAll(
            "EMKO+" + plank.id() + "|2",
            "EMKO+" + nail.id() + "|1"
        );

        dialog().accept();
        assertEquals(2, count(90003));
    }

    @Test
    void replayShouldBeIgnoredIfTheTableIsNotEmpty() {
        craftOnce();
        dialog().item(other.id(), 1);
        requestStack.clear();

        party().replay();

        requestStack.assertEmpty();
    }

    @Test
    void replayShouldBeIgnoredWithoutEnoughIngredients() {
        craftOnce();
        plank.remove(2);
        requestStack.clear();

        party().replay();

        requestStack.assertEmpty();
    }

    @Test
    void replayWithoutCraft() {
        open();

        party().replay();

        requestStack.assertEmpty();
    }

    @Test
    void current() {
        assertThrows(IllegalArgumentException.class, () -> CraftExchangeParty.current(player));

        open();

        assertSame(party(), CraftExchangeParty.current(player));
    }

    /**
     * Craft one item with a 100% chance, and clear the request stack
     */
    private void craftOnce() {
        jobService.addExperience(player.player(), job, JobExperience.min(40));
        open();

        dialog().item(plank.id(), 2);
        dialog().item(nail.id(), 1);
        dialog().accept();
        requestStack.clear();
    }

    private CraftExchangeParty party() {
        return (CraftExchangeParty) dialog().party();
    }

    private void runScheduled() {
        scheduled.remove(0).run();
    }

    private void open() {
        player.interactions().start(new CraftExchangeParty(player, job, skill, craftService).dialog());
        requestStack.clear();
    }

    private ExchangeDialog dialog() {
        return player.interactions().get(ExchangeDialog.class);
    }

    private int count(int templateId) {
        int quantity = 0;

        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == templateId) {
                quantity += entry.quantity();
            }
        }

        return quantity;
    }

    /**
     * Set the random seed to get the expected result
     */
    private void roll(boolean success, int chance) {
        for (long seed = 0; ; ++seed) {
            random.setSeed(seed);

            if ((random.rand(1, 100) <= chance) == success) {
                random.setSeed(seed);
                return;
            }
        }
    }
}
