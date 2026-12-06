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

import fr.quatrevieux.araknemu.data.world.entity.job.CraftRecipe;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeParty;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeInteraction;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.world.creature.Creature;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.distant.DistantExchangeObject;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.local.LocalExchangeObject;
import fr.quatrevieux.araknemu.network.game.out.job.CraftIcon;
import fr.quatrevieux.araknemu.network.game.out.job.CraftResult;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Craft table opened by a craft skill on a workshop
 *
 * The ingredients stay in the player inventory until the craft is performed (exchange ready packet)
 * The ingredients are consumed on failure, and also when they do not match any recipe
 */
public final class CraftExchangeParty implements ExchangeParty {
    private final ExplorationPlayer player;
    private final GameJob job;
    private final JobSkill skill;
    private final CraftService service;
    private final int slots;

    /**
     * Ingredients put on the table : the key is the inventory entry id, and the value the quantity
     */
    private final Map<Integer, @Positive Integer> ingredients = new LinkedHashMap<>();

    public CraftExchangeParty(ExplorationPlayer player, GameJob job, JobSkill skill, CraftService service) {
        this.player = player;
        this.job = job;
        this.skill = skill;
        this.service = service;
        this.slots = job.craftSlots();
    }

    @Override
    public ExchangeType type() {
        return ExchangeType.FACTORY_TABLE;
    }

    @Override
    public Creature actor() {
        return player;
    }

    @Override
    public @Nullable Creature target() {
        return null;
    }

    @Override
    public ExchangeCreated created() {
        return ExchangeCreated.withData(ExchangeType.FACTORY_TABLE, slots + ";" + skill.id());
    }

    @Override
    public ExchangeInteraction dialog() {
        return new ExchangeDialog(this);
    }

    @Override
    public void initialize() {
        // Nothing to initialize
    }

    @Override
    public void leave() {
        player.interactions().remove();
        send(ExchangeLeaved.accepted());
    }

    @Override
    public void toggleAccept() {
        craft();
    }

    @Override
    public void kamas(long quantity) {
        // Kamas cannot be used on a craft
    }

    @Override
    public void item(int itemEntryId, int quantity) {
        final InventoryEntry entry;

        try {
            entry = player.inventory().get(itemEntryId);
        } catch (InventoryException e) {
            ingredients.remove(itemEntryId);
            return;
        }

        final Integer stored = ingredients.get(itemEntryId);
        final int current = stored != null ? stored : 0;

        // All the slots are used
        if (quantity > 0 && current == 0 && ingredients.size() >= slots) {
            return;
        }

        if (quantity > 0 && !entry.isDefaultPosition()) {
            return;
        }

        final int newQuantity = Math.min(current + quantity, entry.quantity());

        if (newQuantity > 0) {
            ingredients.put(itemEntryId, newQuantity);
        } else {
            ingredients.remove(itemEntryId);
        }

        send(new LocalExchangeObject(entry, Math.max(newQuantity, 0)));
    }

    @Override
    public void send(Object packet) {
        player.send(packet);
    }

    /**
     * Perform the craft with the current ingredients
     */
    private void craft() {
        if (ingredients.isEmpty()) {
            return;
        }

        final Map<InventoryEntry, @Positive Integer> entries = entries();

        // An ingredient is missing : nothing is consumed
        if (entries == null) {
            invalid();
            return;
        }

        final CraftRecipe recipe = service.recipe(skill.id(), templates(entries));

        for (Map.Entry<InventoryEntry, @Positive Integer> entry : entries.entrySet()) {
            entry.getKey().remove(entry.getValue());

            // Remove the ingredient from the craft table of the client
            send(new LocalExchangeObject(entry.getKey(), 0));
        }

        ingredients.clear();

        if (recipe == null) {
            invalid();
            return;
        }

        if (!service.success(job.craftSuccessChance(recipe.ingredients().size()))) {
            send(CraftResult.failed());
            sendToMap(CraftIcon.failed(player.id(), recipe.itemTemplateId()));
            return;
        }

        success(recipe);
    }

    /**
     * Create the item of the recipe, and give the job experience
     */
    private void success(CraftRecipe recipe) {
        final Item item = service.itemService().create(recipe.itemTemplateId());
        final InventoryEntry crafted = player.inventory().add(item);

        send(new DistantExchangeObject(crafted, 1));
        send(CraftResult.success(recipe.itemTemplateId()));
        sendToMap(CraftIcon.success(player.id(), recipe.itemTemplateId()));

        final int experience = job.craftExperience(recipe.ingredients().size());

        if (experience > 0) {
            service.jobService().addExperience(player.player(), job, experience);
        }
    }

    /**
     * Get the inventory entries of the ingredients
     *
     * @return The entries with the used quantity, or null if an ingredient is missing
     */
    private @Nullable Map<InventoryEntry, @Positive Integer> entries() {
        final Map<InventoryEntry, @Positive Integer> entries = new LinkedHashMap<>();

        try {
            for (Map.Entry<Integer, @Positive Integer> ingredient : ingredients.entrySet()) {
                final InventoryEntry entry = player.inventory().get(ingredient.getKey());

                if (!entry.isDefaultPosition() || entry.quantity() < ingredient.getValue()) {
                    return null;
                }

                entries.put(entry, ingredient.getValue());
            }
        } catch (InventoryException e) {
            return null;
        }

        return entries;
    }

    /**
     * Get the ingredients quantity by item template
     */
    private static Map<Integer, @Positive Integer> templates(Map<InventoryEntry, @Positive Integer> entries) {
        final Map<Integer, @Positive Integer> templates = new HashMap<>();

        for (Map.Entry<InventoryEntry, @Positive Integer> entry : entries.entrySet()) {
            final Integer previous = templates.get(entry.getKey().templateId());

            templates.put(entry.getKey().templateId(), previous != null ? previous + entry.getValue() : entry.getValue());
        }

        return templates;
    }

    /**
     * The ingredients do not match a recipe, or an ingredient is missing
     */
    private void invalid() {
        ingredients.clear();
        send(CraftResult.invalidRecipe());
        sendToMap(CraftIcon.invalidRecipe(player.id()));
    }

    private void sendToMap(Object packet) {
        final ExplorationMap map = player.map();

        if (map != null) {
            map.send(packet);
        } else {
            send(packet);
        }
    }
}
