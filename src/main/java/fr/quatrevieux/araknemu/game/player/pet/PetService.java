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

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.world.entity.item.PetTemplate;
import fr.quatrevieux.araknemu.data.world.repository.item.PetTemplateRepository;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.item.inventory.ItemEntry;
import fr.quatrevieux.araknemu.game.item.type.Pet;
import fr.quatrevieux.araknemu.game.listener.player.pet.CheckPetMeals;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.PetSlot;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Handle the pets: life, meals and souls
 */
public final class PetService implements EventsSubscriber {
    /**
     * Poudre d'Eniripsa: restores one life point of a pet
     */
    public static final int ENIRIPSA_POWDER = 2239;

    /**
     * Number of good meals needed to gain characteristic points (the last one determines the characteristic)
     */
    public static final int MEALS_PER_GAIN = 3;

    public static final int PET_HAPPY_INFO = 25;
    public static final int NOT_HUNGRY_INFO = 26;
    public static final int INDIGESTION_INFO = 27;
    public static final int LEAN_MEAL_INFO = 28;
    public static final int FIRST_MEAL_INFO = 29;
    public static final int OBESE_MEAL_INFO = 30;
    public static final int VERY_LEAN_MEAL_INFO = 31;
    public static final int GOOD_MEAL_INFO = 32;
    public static final int FORGOTTEN_ERROR = 50;
    public static final int FORGOTTEN_OBESE_ERROR = 51;
    public static final int FORGOTTEN_LEAN_ERROR = 52;
    public static final int REFUSED_FOOD_ERROR = 53;
    public static final int PET_DIED_ERROR = 54;

    private final PetTemplateRepository repository;
    private final ItemService itemService;
    private final Clock clock;

    private @MonotonicNonNull Map<Integer, PetTemplate> templates;
    private final Map<Integer, PetDiet> diets = new HashMap<>();

    public PetService(PetTemplateRepository repository, ItemService itemService, Clock clock) {
        this.repository = repository;
        this.itemService = itemService;
        this.clock = clock;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    event.player().dispatcher().add(new CheckPetMeals(event.player(), PetService.this));
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
        };
    }

    /**
     * Get the equipped pet of the player
     */
    public Optional<InventoryEntry> equipped(GamePlayer player) {
        return player.inventory().bySlot(PetSlot.SLOT_ID).filter(entry -> entry.item() instanceof Pet);
    }

    /**
     * The player has lost a fight: its equipped pet loses one life point
     * When the pet has no more life points, it dies and is replaced by its ghost
     */
    public void loseFight(GamePlayer player) {
        equipped(player).ifPresent(entry -> {
            final PetState state = new PetState(entry.effects());

            state.setLife(state.life() - 1);
            update(player, entry, state);
        });
    }

    /**
     * Give a food to the equipped pet
     *
     * @param player The pet owner
     * @param pet The equipped pet
     * @param food The food to give. One item will be consumed if the pet eats it
     */
    public void feed(GamePlayer player, InventoryEntry pet, InventoryEntry food) {
        if (food.templateId() == ENIRIPSA_POWDER) {
            restoreLife(player, pet, food);
            return;
        }

        final PetTemplate template = template(pet.templateId());
        final Effect characteristic = template == null ? null : characteristic(template, food);

        if (template == null || characteristic == null) {
            player.send(new Error(REFUSED_FOOD_ERROR));
            return;
        }

        food.remove(1);

        final LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MINUTES);
        final PetState state = new PetState(pet.effects());

        forgottenMeals(player, template, state, now);

        if (state.life() > 0) {
            player.send(eat(template, state, characteristic, now));
            state.setLastMeal(food.templateId(), now);
        }

        update(player, pet, state);
    }

    /**
     * The player has won a fight against monsters: its equipped soul eater pet eats their souls
     *
     * @param player The pet owner
     * @param monsters The killed monsters ids
     */
    public void eatSouls(GamePlayer player, List<Integer> monsters) {
        equipped(player).ifPresent(entry -> {
            final PetTemplate template = template(entry.templateId());

            if (template == null || template.foodType() != PetTemplate.FoodType.SOULS || monsters.isEmpty()) {
                return;
            }

            final PetDiet diet = diet(template);
            final PetState state = new PetState(entry.effects());
            boolean changed = false;

            for (Map<Integer, Integer> characteristicSouls : diet.souls().values()) {
                for (int monster : monsters) {
                    if (characteristicSouls.containsKey(monster)) {
                        state.souls().merge(monster, 1, Integer::sum);
                        changed = true;
                    }
                }
            }

            if (changed) {
                computeSoulsCharacteristics(template, diet, state);
                update(player, entry, state);
            }
        });
    }

    /**
     * Check the forgotten meals of the pets of the player (when the player joins the game)
     * When the equipped pet has been fed in time, it greets its master
     */
    public void checkMeals(GamePlayer player) {
        final LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MINUTES);
        boolean forgotten = false;

        for (InventoryEntry entry : player.inventory().stream().collect(Collectors.toList())) {
            final PetTemplate template = entry.item() instanceof Pet ? template(entry.templateId()) : null;

            if (template == null) {
                continue;
            }

            final PetState state = new PetState(entry.effects());

            if (forgottenMeals(player, template, state, now)) {
                forgotten = true;
                update(player, entry, state);
            }
        }

        if (!forgotten && equipped(player).isPresent()) {
            player.send(new Information(PET_HAPPY_INFO));
        }
    }

    /**
     * Get the pet data of the given item template
     *
     * @return The pet data, or null if not found
     */
    public @Nullable PetTemplate template(int itemTemplateId) {
        Map<Integer, PetTemplate> templates = this.templates;

        if (templates == null) {
            templates = new HashMap<>();

            for (PetTemplate template : repository.all()) {
                templates.put(template.id(), template);
            }

            this.templates = templates;
        }

        return templates.get(itemTemplateId);
    }

    /**
     * Get the characteristic given by the food, or null if the pet do not eat it
     */
    private @Nullable Effect characteristic(PetTemplate template, InventoryEntry food) {
        switch (template.foodType()) {
            case ITEMS:
                return diet(template).characteristic(food.templateId());

            case ITEM_TYPES:
                return diet(template).characteristic(food.item().type().id());

            default:
                return null;
        }
    }

    /**
     * Apply the meal on the pet state
     *
     * @return The message to send
     */
    private Information eat(PetTemplate template, PetState state, Effect characteristic, LocalDateTime now) {
        final LocalDateTime lastMeal = state.lastMealDate();

        if (state.corpulence() < 0) {
            // Lean pet: it takes weight, without gain
            final boolean veryLean = state.corpulence() < -1;

            state.setCorpulence(state.corpulence() + 1);

            return new Information(veryLean ? VERY_LEAN_MEAL_INFO : LEAN_MEAL_INFO);
        }

        if (lastMeal != null && now.isBefore(lastMeal.plusHours(template.minMealInterval()))) {
            // Too early: the pet becomes obese, and has an indigestion if it's already obese
            state.setCorpulence(state.corpulence() + 1);

            if (state.corpulence() == 1) {
                return new Information(NOT_HUNGRY_INFO);
            }

            state.setLife(state.life() - 1);

            return new Information(INDIGESTION_INFO);
        }

        if (state.corpulence() > 0) {
            // Obese pet, but hungry: it loses weight, without gain
            state.setCorpulence(state.corpulence() - 1);

            return new Information(OBESE_MEAL_INFO);
        }

        state.setMeals(state.meals() + 1);

        if (state.meals() >= MEALS_PER_GAIN) {
            state.setMeals(0);
            gain(template, state, characteristic);
        }

        return new Information(lastMeal == null ? FIRST_MEAL_INFO : GOOD_MEAL_INFO);
    }

    /**
     * Add the gain of the pet to the characteristic, without exceeding the capital
     */
    private void gain(PetTemplate template, PetState state, Effect characteristic) {
        final int cost = PetState.cost(characteristic);
        final int points = Math.min(template.gain(), (template.capital() - state.weight()) / cost);

        if (points > 0) {
            state.characteristics().merge(characteristic, points, Integer::sum);
        }
    }

    /**
     * Apply the forgotten meals: the pet loses one life point and becomes leaner for each maximal meal interval elapsed since the last meal
     *
     * @return true if some meals have been forgotten
     */
    private boolean forgottenMeals(GamePlayer player, PetTemplate template, PetState state, LocalDateTime now) {
        final LocalDateTime lastMeal = state.lastMealDate();
        final int interval = template.maxMealInterval();

        if (lastMeal == null || interval <= 0 || !isFed(template)) {
            return false;
        }

        final long periods = Duration.between(lastMeal, now).toHours() / interval;

        if (periods <= 0) {
            return false;
        }

        final int corpulence = state.corpulence();

        if (corpulence > 0) {
            player.send(new Error(FORGOTTEN_OBESE_ERROR));
            loseCharacteristic(template, state);
        } else {
            player.send(new Error(corpulence < 0 ? FORGOTTEN_LEAN_ERROR : FORGOTTEN_ERROR));
        }

        state.setLife(state.life() - (int) periods);
        state.setCorpulence(corpulence - (int) periods);
        state.setLastMealDate(lastMeal.plusHours(periods * interval));

        return true;
    }

    /**
     * The obese pet has been forgotten: it loses a gain on its best characteristic
     */
    private void loseCharacteristic(PetTemplate template, PetState state) {
        state.characteristics().entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .ifPresent(best -> best.setValue(Math.max(best.getValue() - template.gain(), 0)))
        ;
    }

    /**
     * Compute the characteristics given by the eaten souls
     */
    private void computeSoulsCharacteristics(PetTemplate template, PetDiet diet, PetState state) {
        for (Map.Entry<Effect, Map<Integer, Integer>> characteristic : diet.souls().entrySet()) {
            int points = 0;

            for (Map.Entry<Integer, Integer> soul : characteristic.getValue().entrySet()) {
                points += state.souls().getOrDefault(soul.getKey(), 0) / soul.getValue() * template.gain();
            }

            state.characteristics().remove(characteristic.getKey());

            final int maxPoints = Math.max(template.capital() - state.weight(), 0) / PetState.cost(characteristic.getKey());

            if (points > 0) {
                state.characteristics().put(characteristic.getKey(), Math.min(points, maxPoints));
            }
        }
    }

    /**
     * Restore one life point of the pet with a "Poudre d'Eniripsa"
     */
    private void restoreLife(GamePlayer player, InventoryEntry pet, InventoryEntry powder) {
        final PetState state = new PetState(pet.effects());

        if (state.life() >= Pet.maxLife(pet.item().template())) {
            player.send(new Error(REFUSED_FOOD_ERROR));
            return;
        }

        powder.remove(1);
        state.setLife(state.life() + 1);
        update(player, pet, state);
    }

    /**
     * Save the new state of the pet, and kill it if it has no more life points
     */
    private void update(GamePlayer player, InventoryEntry entry, PetState state) {
        if (state.life() <= 0) {
            die(player, entry);
            return;
        }

        final Pet oldPet = (Pet) entry.item();
        final Pet newPet = (Pet) itemService.retrieve(entry.templateId(), state.toEffects());
        final boolean equipped = entry.position() == PetSlot.SLOT_ID;

        if (equipped) {
            for (SpecialEffect effect : oldPet.specials()) {
                effect.relieve(player);
            }
        }

        entry.replace(newPet);

        if (equipped) {
            for (SpecialEffect effect : newPet.specials()) {
                effect.apply(player);
            }

            player.properties().characteristics().rebuildStuffStats();
        }
    }

    private void die(GamePlayer player, InventoryEntry entry) {
        final PetTemplate template = template(entry.templateId());

        if (entry.position() != ItemEntry.DEFAULT_POSITION) {
            entry.unequip();
        }

        entry.remove(1);

        if (template != null && template.ghostTemplateId() > 0) {
            player.inventory().add(itemService.create(template.ghostTemplateId()), 1, ItemEntry.DEFAULT_POSITION);
        }

        player.send(new Error(PET_DIED_ERROR));
    }

    private PetDiet diet(PetTemplate template) {
        return diets.computeIfAbsent(template.id(), id -> new PetDiet(template));
    }

    private static boolean isFed(PetTemplate template) {
        return template.foodType() == PetTemplate.FoodType.ITEMS || template.foodType() == PetTemplate.FoodType.ITEM_TYPES;
    }
}
