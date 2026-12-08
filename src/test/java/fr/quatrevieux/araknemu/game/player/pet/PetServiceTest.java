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

package fr.quatrevieux.araknemu.game.player.pet;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.world.repository.item.PetTemplateRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffect;
import fr.quatrevieux.araknemu.game.item.type.Pet;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.PetSlot;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.object.UpdateItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetServiceTest extends GameBaseCase {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 8, 12, 0);

    private PetService service;
    private ItemService itemService;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        dataSet.pushPets();
        itemService = container.get(ItemService.class);
        service = new PetService(container.get(PetTemplateRepository.class), itemService, Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
        player = gamePlayer(true);
        requestStack.clear();
    }

    @Test
    void template() {
        assertEquals(7546, service.template(7414).ghostTemplateId());
        assertEquals(0, service.template(1728).ghostTemplateId());
        assertNull(service.template(404));
    }

    @Test
    void loseFightWithoutPet() {
        service.loseFight(player);

        assertFalse(service.equipped(player).isPresent());
        requestStack.assertEmpty();
    }

    @Test
    void loseFightPetNotEquipped() {
        InventoryEntry entry = player.inventory().add(itemService.create(7414));
        requestStack.clear();

        service.loseFight(player);

        assertEquals(10, ((Pet) entry.item()).life());
        requestStack.assertEmpty();
    }

    @Test
    void loseFightShouldRemoveOneLifePoint() {
        InventoryEntry entry = player.inventory().add(itemService.create(7414), 1, PetSlot.SLOT_ID);
        requestStack.clear();

        service.loseFight(player);

        assertEquals(9, ((Pet) entry.item()).life());
        assertTrue(service.equipped(player).isPresent());
        requestStack.assertOne(new UpdateItem(entry));
    }

    @Test
    void loseFightLastLifePointShouldGiveTheGhost() {
        InventoryEntry entry = pet(7414, PetSlot.SLOT_ID, state -> state.setLife(1));

        service.loseFight(player);

        assertFalse(service.equipped(player).isPresent());
        assertEquals(0, entry.quantity());
        assertTrue(player.inventory().stream().anyMatch(item -> item.templateId() == 7546 && item.position() == -1));
        assertFalse(player.inventory().stream().anyMatch(item -> item.templateId() == 7414));
        requestStack.assertLast(new Error(PetService.PET_DIED_ERROR));
    }

    @Test
    void loseFightLastLifePointWithoutGhost() {
        pet(1728, PetSlot.SLOT_ID, state -> state.setLife(1));

        service.loseFight(player);

        assertFalse(service.equipped(player).isPresent());
        assertFalse(player.inventory().stream().anyMatch(item -> item.templateId() == 1728));
        requestStack.assertLast(new Error(PetService.PET_DIED_ERROR));
    }

    @Test
    void feedRefusedFood() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> {});
        InventoryEntry food = food(40);

        service.feed(player, pet, food);

        assertEquals(10, food.quantity());
        assertNull(state(pet).lastMealDate());
        requestStack.assertLast(new Error(PetService.REFUSED_FOOD_ERROR));
    }

    @Test
    void feedPetWithoutFood() {
        InventoryEntry pet = pet(1711, PetSlot.SLOT_ID, state -> {});
        InventoryEntry food = food(284);

        service.feed(player, pet, food);

        assertEquals(10, food.quantity());
        requestStack.assertLast(new Error(PetService.REFUSED_FOOD_ERROR));
    }

    @Test
    void firstMeal() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> {});
        InventoryEntry food = food(284);

        service.feed(player, pet, food);

        PetState state = state(pet);

        assertEquals(9, food.quantity());
        assertEquals(1, state.meals());
        assertEquals(284, state.lastMeal());
        assertEquals(NOW, state.lastMealDate());
        assertEquals(0, state.corpulence());
        assertTrue(state.characteristics().isEmpty());
        requestStack.assertOne(new Information(PetService.FIRST_MEAL_INFO));
        requestStack.assertOne(new UpdateItem(pet));
    }

    @Test
    void goodMealShouldGainOnTheThirdMeal() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> {
            state.setLastMeal(39, NOW.minusHours(10));
            state.setMeals(2);
        });

        service.feed(player, pet, food(284));

        PetState state = state(pet);

        assertEquals(0, state.meals());
        assertEquals(1, state.characteristics().get(Effect.ADD_CHANCE));
        assertEquals(1, ((Pet) pet.item()).characteristics().size());
        assertEquals(1, player.properties().characteristics().stuff().get(fr.quatrevieux.araknemu.data.constant.Characteristic.LUCK));
        requestStack.assertOne(new Information(PetService.GOOD_MEAL_INFO));
    }

    @Test
    void goodMealShouldNotExceedTheCapital() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> {
            state.setLastMeal(39, NOW.minusHours(10));
            state.setMeals(2);
            state.characteristics().put(Effect.ADD_CHANCE, 80);
        });

        service.feed(player, pet, food(284));

        assertEquals(80, state(pet).characteristics().get(Effect.ADD_CHANCE));
        assertEquals(0, state(pet).meals());
    }

    @Test
    void goodMealWithGainAndItemType() {
        InventoryEntry pet = pet(7414, PetSlot.SLOT_ID, state -> {
            state.setLastMeal(284, NOW.minusHours(10));
            state.setMeals(2);
        });

        service.feed(player, pet, food(284));

        assertEquals(5, state(pet).characteristics().get(Effect.ADD_INITIATIVE));
    }

    @Test
    void mealTooEarlyShouldMakeThePetObese() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> state.setLastMeal(284, NOW.minusHours(1)));

        service.feed(player, pet, food(284));

        assertEquals(1, state(pet).corpulence());
        assertEquals(10, state(pet).life());
        requestStack.assertOne(new Information(PetService.NOT_HUNGRY_INFO));
        assertEquals(PetState.CORPULENCE_DISPLAY, pet.effects().stream().filter(effect -> effect.effect() == Effect.PET_CORPULENCE).findFirst().get().max());
    }

    @Test
    void mealTooEarlyOnObesePetShouldGiveAnIndigestion() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> {
            state.setLastMeal(284, NOW.minusHours(1));
            state.setCorpulence(1);
        });

        service.feed(player, pet, food(284));

        assertEquals(2, state(pet).corpulence());
        assertEquals(9, state(pet).life());
        requestStack.assertOne(new Information(PetService.INDIGESTION_INFO));
    }

    @Test
    void hungryObesePetShouldLoseWeightWithoutGain() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> {
            state.setLastMeal(284, NOW.minusHours(10));
            state.setCorpulence(2);
            state.setMeals(2);
        });

        service.feed(player, pet, food(284));

        assertEquals(1, state(pet).corpulence());
        assertEquals(2, state(pet).meals());
        assertTrue(state(pet).characteristics().isEmpty());
        requestStack.assertOne(new Information(PetService.OBESE_MEAL_INFO));
    }

    @Test
    void leanPetShouldTakeWeight() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> {
            state.setLastMeal(284, NOW.minusHours(1));
            state.setCorpulence(-1);
        });

        service.feed(player, pet, food(284));

        assertEquals(0, state(pet).corpulence());
        requestStack.assertOne(new Information(PetService.LEAN_MEAL_INFO));
    }

    @Test
    void veryLeanPet() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> {
            state.setLastMeal(284, NOW.minusHours(1));
            state.setCorpulence(-3);
        });

        service.feed(player, pet, food(284));

        assertEquals(-2, state(pet).corpulence());
        assertEquals(PetState.CORPULENCE_DISPLAY, pet.effects().stream().filter(effect -> effect.effect() == Effect.PET_CORPULENCE).findFirst().get().special());
        requestStack.assertOne(new Information(PetService.VERY_LEAN_MEAL_INFO));
    }

    @Test
    void forgottenMealsOnFeeding() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> state.setLastMeal(284, NOW.minusHours(150)));

        service.feed(player, pet, food(284));

        PetState state = state(pet);

        assertEquals(8, state.life());
        assertEquals(-1, state.corpulence());
        assertEquals(NOW, state.lastMealDate());
        requestStack.assertOne(new Error(PetService.FORGOTTEN_ERROR));
        requestStack.assertOne(new Information(PetService.VERY_LEAN_MEAL_INFO));
    }

    @Test
    void checkMealsForgottenPets() {
        InventoryEntry obese = pet(1728, -1, state -> {
            state.setLastMeal(284, NOW.minusHours(80));
            state.setCorpulence(1);
            state.characteristics().put(Effect.ADD_CHANCE, 10);
        });
        InventoryEntry lean = pet(7414, -1, state -> {
            state.setLastMeal(284, NOW.minusHours(40));
            state.setCorpulence(-1);
        });

        service.checkMeals(player);

        assertEquals(9, state(obese).life());
        assertEquals(0, state(obese).corpulence());
        assertEquals(9, state(obese).characteristics().get(Effect.ADD_CHANCE));
        assertEquals(NOW.minusHours(8), state(obese).lastMealDate());
        assertEquals(9, state(lean).life());
        assertEquals(-2, state(lean).corpulence());
        requestStack.assertOne(new Error(PetService.FORGOTTEN_OBESE_ERROR));
        requestStack.assertOne(new Error(PetService.FORGOTTEN_LEAN_ERROR));
    }

    @Test
    void checkMealsHappyPet() {
        pet(1728, PetSlot.SLOT_ID, state -> state.setLastMeal(284, NOW.minusHours(10)));

        service.checkMeals(player);

        requestStack.assertLast(new Information(PetService.PET_HAPPY_INFO));
    }

    @Test
    void checkMealsWithoutPet() {
        service.checkMeals(player);

        requestStack.assertEmpty();
    }

    @Test
    void checkMealsNotFedPetIsNeverHungry() {
        InventoryEntry pet = pet(1711, -1, state -> state.setLastMeal(284, NOW.minusHours(1000)));

        service.checkMeals(player);

        assertEquals(6, state(pet).life());
        requestStack.assertEmpty();
    }

    @Test
    void eniripsaPowder() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> state.setLife(5));
        InventoryEntry powder = food(2239);

        service.feed(player, pet, powder);

        assertEquals(6, state(pet).life());
        assertEquals(9, powder.quantity());
    }

    @Test
    void eniripsaPowderFullLife() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> {});
        InventoryEntry powder = food(2239);

        service.feed(player, pet, powder);

        assertEquals(10, state(pet).life());
        assertEquals(10, powder.quantity());
        requestStack.assertLast(new Error(PetService.REFUSED_FOOD_ERROR));
    }

    @Test
    void eatSouls() {
        InventoryEntry pet = pet(9785, PetSlot.SLOT_ID, state -> {});

        service.eatSouls(player, Arrays.asList(31, 31, 34, 404));

        PetState state = state(pet);

        assertEquals(2, state.souls().get(31));
        assertEquals(1, state.souls().get(34));
        assertFalse(state.souls().containsKey(404));
        assertEquals(2, state.characteristics().get(Effect.ADD_VITALITY));

        service.eatSouls(player, Arrays.asList(31));

        assertEquals(3, state(pet).souls().get(31));
        assertEquals(2, state(pet).characteristics().get(Effect.ADD_VITALITY));
    }

    @Test
    void eatSoulsNotASoulEater() {
        InventoryEntry pet = pet(1728, PetSlot.SLOT_ID, state -> {});

        service.eatSouls(player, Arrays.asList(31, 34));

        assertTrue(state(pet).souls().isEmpty());
        requestStack.assertEmpty();
    }

    @Test
    void eatSoulsWithoutMonsters() {
        InventoryEntry pet = pet(9785, PetSlot.SLOT_ID, state -> {});

        service.eatSouls(player, Collections.emptyList());

        assertTrue(state(pet).souls().isEmpty());
    }

    private InventoryEntry pet(int templateId, int position, Consumer<PetState> configure) {
        PetState state = new PetState(itemService.create(templateId).effects().stream().map(ItemEffect::toTemplate).collect(Collectors.toList()));
        configure.accept(state);

        InventoryEntry entry = player.inventory().add(itemService.retrieve(templateId, state.toEffects()), 1, position);
        requestStack.clear();

        return entry;
    }

    private InventoryEntry food(int templateId) {
        InventoryEntry entry = player.inventory().add(itemService.create(templateId), 10, -1);
        requestStack.clear();

        return entry;
    }

    private PetState state(InventoryEntry pet) {
        return new PetState(pet.effects());
    }
}
