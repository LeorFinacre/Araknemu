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
import fr.quatrevieux.araknemu.game.job.smithmagic.BreakingService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.world.creature.Creature;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.distant.DistantExchangeObject;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.local.LocalExchangeObject;
import fr.quatrevieux.araknemu.network.game.out.job.CraftIcon;
import fr.quatrevieux.araknemu.network.game.out.job.CraftRepeat;
import fr.quatrevieux.araknemu.network.game.out.job.CraftResult;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;

/**
 * Craft table opened by a craft skill on a workshop
 *
 * The ingredients stay in the player inventory until the craft is performed (exchange ready packet)
 * The ingredients are consumed on failure, and also when they do not match any recipe
 * The last craft can be repeated (one craft every {@link CraftService#REPEAT_DELAY} ms), or its ingredients put back on the table
 *
 * The skill "Briser un objet" ({@link BreakingService#SKILL}) uses the same table : the equipment put on the table is broken,
 * and replaced by a "Fragment Magique" containing the extracted runes
 */
public final class CraftExchangeParty implements ExchangeParty {
    private final ExplorationPlayer player;
    /**
     * The job of the crafter, or null for a craft skill without job (like "Concasser des ressources")
     */
    private final @Nullable GameJob job;
    private final JobSkill skill;
    private final CraftService service;
    private final int slots;

    /**
     * Ingredients put on the table : the key is the inventory entry id, and the value the quantity
     */
    private final Map<Integer, @Positive Integer> ingredients = new LinkedHashMap<>();

    /**
     * Ingredients of the last craft, with its outcome
     */
    private @Nullable Map<Integer, @Positive Integer> lastCraft;
    private @Nullable Outcome lastOutcome;

    /**
     * The next craft of the current repeat, and the number of crafts which remain
     */
    private @Nullable ScheduledFuture<?> repeatTask;
    private int remaining;

    /**
     * @param player The crafter
     * @param job The job of the crafter, or null for a craft skill without job (always succeeds, without experience)
     * @param skill The craft skill
     * @param service The craft service
     */
    public CraftExchangeParty(ExplorationPlayer player, @Nullable GameJob job, JobSkill skill, CraftService service) {
        this.player = player;
        this.job = job;
        this.skill = skill;
        this.service = service;
        this.slots = job != null ? job.craftSlots() : CraftService.BASE_CRAFT_SLOTS;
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
    public synchronized void leave() {
        final ScheduledFuture<?> task = repeatTask;

        if (task != null) {
            task.cancel(false);
            repeatTask = null;
        }

        player.interactions().remove();
        send(ExchangeLeaved.accepted());
    }

    @Override
    public synchronized void toggleAccept() {
        if (repeatTask != null || ingredients.isEmpty()) {
            return;
        }

        lastCraft = new LinkedHashMap<>(ingredients);
        lastOutcome = craft(ingredients, true);
    }

    @Override
    public void kamas(long quantity) {
        // Kamas cannot be used on a craft
    }

    @Override
    public synchronized void item(int itemEntryId, int quantity) {
        if (repeatTask != null) {
            return;
        }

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

        // Only the equipment can be broken
        if (quantity > 0 && breaking() && !service.breakingService().breakable(entry.item())) {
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
     * Repeat the last craft
     * The first craft is performed by the exchange ready packet, sent just before
     *
     * @param count Number of crafts to perform
     */
    public synchronized void repeat(int count) {
        if (repeatTask != null || count <= 0) {
            return;
        }

        if (lastOutcome == null || lastOutcome == Outcome.INVALID) {
            send(CraftRepeat.invalidRecipe());
            return;
        }

        if (lastOutcome == Outcome.MISSING) {
            send(CraftRepeat.missingIngredients());
            return;
        }

        remaining = count;
        repeatTask = service.scheduleRepeat(this::repeatNext);
    }

    /**
     * Stop the current repeat
     */
    public synchronized void stopRepeat() {
        final ScheduledFuture<?> task = repeatTask;

        if (task != null) {
            task.cancel(false);
            endRepeat(CraftRepeat.interrupted());
        }
    }

    /**
     * Put back the ingredients of the last craft on the table
     * The table must be empty, and all the ingredients still available
     */
    public synchronized void replay() {
        final Map<Integer, @Positive Integer> last = lastCraft;

        if (last == null || repeatTask != null || !ingredients.isEmpty() || entries(last) == null) {
            return;
        }

        for (Map.Entry<Integer, @Positive Integer> ingredient : last.entrySet()) {
            item(ingredient.getKey(), ingredient.getValue());
        }
    }

    /**
     * Get the craft table of the player
     *
     * @throws IllegalArgumentException When the player has not opened a craft table
     */
    public static CraftExchangeParty current(ExplorationPlayer player) {
        final ExchangeParty party = player.interactions().get(ExchangeDialog.class).party();

        if (!(party instanceof CraftExchangeParty)) {
            throw new IllegalArgumentException("The current exchange is not a craft table");
        }

        return (CraftExchangeParty) party;
    }

    /**
     * Perform the next craft of the repeat
     */
    private synchronized void repeatNext() {
        final Map<Integer, @Positive Integer> last = lastCraft;

        if (repeatTask == null || last == null) {
            return;
        }

        if (entries(last) == null) {
            endRepeat(CraftRepeat.missingIngredients());
            return;
        }

        --remaining;
        send(CraftRepeat.progress(remaining));

        final Outcome outcome = craft(last, false);

        if (outcome == Outcome.INVALID) {
            endRepeat(CraftRepeat.invalidRecipe());
        } else if (remaining <= 0) {
            endRepeat(CraftRepeat.finished());
        } else {
            repeatTask = service.scheduleRepeat(this::repeatNext);
        }
    }

    private void endRepeat(CraftRepeat packet) {
        repeatTask = null;
        send(packet);
    }

    /**
     * Perform a craft
     *
     * @param used The ingredients, by inventory entry id
     * @param table The ingredients are on the craft table (not a repeat)
     */
    private Outcome craft(Map<Integer, @Positive Integer> used, boolean table) {
        final Map<InventoryEntry, @Positive Integer> entries = entries(used);

        // An ingredient is missing : nothing is consumed
        if (entries == null) {
            invalid();
            return Outcome.MISSING;
        }

        if (breaking()) {
            return breakItems(entries, table);
        }

        final CraftRecipe recipe = service.recipe(skill.id(), templates(entries));

        consume(entries, table);

        if (recipe == null) {
            invalid();
            return Outcome.INVALID;
        }

        if (job != null && !service.success(job.craftSuccessChance(recipe.ingredients().size()))) {
            send(CraftResult.failed());
            sendToMap(CraftIcon.failed(player.id(), recipe.itemTemplateId()));
            return Outcome.FAILED;
        }

        success(recipe);
        return Outcome.SUCCESS;
    }

    /**
     * Break the items of the table, and give the "Fragment Magique" containing their runes
     *
     * @param entries The broken items, with their quantity
     * @param table The items are on the craft table (not a repeat)
     */
    private Outcome breakItems(Map<InventoryEntry, @Positive Integer> entries, boolean table) {
        final BreakingService breakingService = service.breakingService();
        final Map<Item, @Positive Integer> items = new LinkedHashMap<>();

        for (Map.Entry<InventoryEntry, @Positive Integer> entry : entries.entrySet()) {
            final Item item = entry.getKey().item();

            if (!breakingService.breakable(item)) {
                invalid();
                return Outcome.INVALID;
            }

            items.merge(item, entry.getValue(), (a, b) -> a + b);
        }

        final Item fragment = breakingService.breakItems(items);

        consume(entries, table);

        final InventoryEntry added = player.inventory().add(fragment);

        send(new DistantExchangeObject(added, 1));
        send(CraftResult.success(BreakingService.FRAGMENT));
        sendToMap(CraftIcon.success(player.id(), BreakingService.FRAGMENT));

        return Outcome.SUCCESS;
    }

    /**
     * Remove the used items from the inventory, and clear the table
     *
     * @param entries The used items, with their quantity
     * @param table The items are on the craft table (not a repeat)
     */
    private void consume(Map<InventoryEntry, @Positive Integer> entries, boolean table) {
        for (Map.Entry<InventoryEntry, @Positive Integer> entry : entries.entrySet()) {
            // Remove the ingredient from the craft table of the client, before removing it from the inventory :
            // the client puts back the item of the table into the displayed inventory, so an item removed before stays displayed
            if (table) {
                send(new LocalExchangeObject(entry.getKey(), 0));
            }

            entry.getKey().remove(entry.getValue());
        }

        ingredients.clear();
    }

    /**
     * The skill is "Briser un objet"
     */
    private boolean breaking() {
        return skill.id() == BreakingService.SKILL;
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

        final GameJob job = this.job;

        // A craft skill without job gives no experience
        if (job == null) {
            return;
        }

        final int experience = job.craftExperience(recipe.ingredients().size());

        if (experience > 0) {
            service.jobService().gainExperience(player.player(), job, experience);
        }
    }

    /**
     * Get the inventory entries of the ingredients
     *
     * @param used The ingredients, by inventory entry id
     *
     * @return The entries with the used quantity, or null if an ingredient is missing
     */
    private @Nullable Map<InventoryEntry, @Positive Integer> entries(Map<Integer, @Positive Integer> used) {
        final Map<InventoryEntry, @Positive Integer> entries = new LinkedHashMap<>();

        try {
            for (Map.Entry<Integer, @Positive Integer> ingredient : used.entrySet()) {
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

    private enum Outcome {
        SUCCESS,
        FAILED,
        INVALID,
        MISSING,
    }
}
