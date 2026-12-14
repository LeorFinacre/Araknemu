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

import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.data.world.entity.job.CraftRecipe;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeAccepted;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.CoopExchangeObject;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.PaymentExchangeKamas;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.PaymentExchangeObject;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.distant.DistantExchangeObject;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.local.LocalExchangeObject;
import fr.quatrevieux.araknemu.network.game.out.job.CraftIcon;
import fr.quatrevieux.araknemu.network.game.out.job.CraftResult;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Secure craft between a crafter and a customer
 *
 * Both players can put ingredients on the craft table, and the customer gives a payment to the crafter :
 * the first payment is always given, the second only if the craft succeeds.
 * The craft is performed when both players are ready, with the job of the crafter, and the item is given to the customer.
 * If the ingredients do not match a recipe, nothing is consumed.
 */
public final class SecureCraft {
    private final ExplorationPlayer crafter;
    private final ExplorationPlayer customer;
    private final GameJob job;
    private final JobSkill skill;
    private final CraftPublicModeService service;
    private final @Positive int slots;

    /**
     * Ingredients put by each player : the key is the inventory entry id, and the value the quantity
     */
    private final Map<Integer, @Positive Integer> crafterIngredients = new LinkedHashMap<>();
    private final Map<Integer, @Positive Integer> customerIngredients = new LinkedHashMap<>();
    private final Payment payment = new Payment();
    private final Payment paymentIfSuccess = new Payment();

    private boolean crafterReady = false;
    private boolean customerReady = false;
    private boolean closed = false;

    private SecureCraft(ExplorationPlayer crafter, ExplorationPlayer customer, GameJob job, JobSkill skill, CraftPublicModeService service) {
        this.crafter = crafter;
        this.customer = customer;
        this.job = job;
        this.skill = skill;
        this.service = service;
        this.slots = job.craftSlots();
    }

    /**
     * Open the secure craft windows
     *
     * @param crafter The crafter, with the job tool
     * @param customer The customer
     * @param job The job of the crafter
     * @param skill The craft skill
     * @param service The public mode service
     */
    public static SecureCraft start(ExplorationPlayer crafter, ExplorationPlayer customer, GameJob job, JobSkill skill, CraftPublicModeService service) {
        final SecureCraft craft = new SecureCraft(crafter, customer, job, skill, service);

        crafter.interactions().start(new SecureCraftParty(craft, crafter, customer, ExchangeType.MULTI_CRAFT_CRAFTER).dialog());
        customer.interactions().start(new SecureCraftParty(craft, customer, crafter, ExchangeType.MULTI_CRAFT_CUSTOMER).dialog());

        return craft;
    }

    /**
     * The exchange created packet : number of slots and the skill
     */
    ExchangeCreated created(ExchangeType type) {
        return ExchangeCreated.withData(type, slots + ";" + skill.id());
    }

    /**
     * Close the secure craft for both players
     */
    synchronized void leave() {
        if (closed) {
            return;
        }

        closed = true;

        crafter.interactions().remove();
        customer.interactions().remove();
        send(ExchangeLeaved.cancelled());
    }

    /**
     * Toggle the ready state of a player. The craft is performed when both players are ready
     */
    synchronized void toggleReady(ExplorationPlayer player) {
        if (closed || crafterIngredients.isEmpty() && customerIngredients.isEmpty()) {
            return;
        }

        final boolean ready;

        if (player == crafter) {
            ready = crafterReady = !crafterReady;
        } else {
            ready = customerReady = !customerReady;
        }

        send(new ExchangeAccepted(ready, player));

        if (crafterReady && customerReady) {
            craft();
        }
    }

    /**
     * Add or remove an ingredient
     */
    synchronized void ingredient(ExplorationPlayer player, int itemEntryId, int quantity) {
        final InventoryEntry entry = entry(player, itemEntryId);
        final Map<Integer, @Positive Integer> ingredients;

        if (player == crafter) {
            ingredients = crafterIngredients;
        } else {
            ingredients = customerIngredients;
        }

        if (closed || entry == null) {
            return;
        }

        final Integer stored = ingredients.get(itemEntryId);
        final int current = stored != null ? stored : 0;

        // All the slots are used
        if (quantity > 0 && current == 0 && crafterIngredients.size() + customerIngredients.size() >= slots) {
            return;
        }

        final int newQuantity = Math.min(current + quantity, available(player, entry, ingredients, itemEntryId));

        if (newQuantity > 0) {
            ingredients.put(itemEntryId, newQuantity);
        } else {
            ingredients.remove(itemEntryId);
        }

        resetReady();
        player.send(new LocalExchangeObject(entry, Math.max(newQuantity, 0)));
        other(player).send(new DistantExchangeObject(entry, Math.max(newQuantity, 0)));
    }

    /**
     * Add or remove an item of a payment (only the customer pays)
     */
    synchronized void paymentItem(ExplorationPlayer player, int paymentId, int itemEntryId, int quantity) {
        final InventoryEntry entry = entry(player, itemEntryId);
        final Payment target = paymentId == 2 ? paymentIfSuccess : payment;

        if (closed || player != customer || entry == null) {
            return;
        }

        final Integer stored = target.items.get(itemEntryId);
        final int current = stored != null ? stored : 0;
        final int newQuantity = Math.min(current + quantity, available(player, entry, target.items, itemEntryId));

        if (newQuantity > 0) {
            target.items.put(itemEntryId, newQuantity);
        } else {
            target.items.remove(itemEntryId);
        }

        resetReady();
        customer.send(new PaymentExchangeObject(paymentId == 2 ? 2 : 1, entry, Math.max(newQuantity, 0), false));
        crafter.send(new PaymentExchangeObject(paymentId == 2 ? 2 : 1, entry, Math.max(newQuantity, 0), true));
    }

    /**
     * Set the kamas of a payment (only the customer pays)
     */
    synchronized void paymentKamas(ExplorationPlayer player, int paymentId, long kamas) {
        if (closed || player != customer || kamas < 0) {
            return;
        }

        final Payment target = paymentId == 2 ? paymentIfSuccess : payment;
        final Payment other = target == payment ? paymentIfSuccess : payment;

        target.kamas = Math.max(Math.min(kamas, customer.inventory().kamas() - other.kamas), 0);

        resetReady();
        send(new PaymentExchangeKamas(paymentId == 2 ? 2 : 1, target.kamas));
    }

    /**
     * Perform the craft : both players are ready
     */
    private void craft() {
        final Map<InventoryEntry, @Positive Integer> crafterEntries = entries(crafter, crafterIngredients);
        final Map<InventoryEntry, @Positive Integer> customerEntries = entries(customer, customerIngredients);

        if (crafterEntries == null || customerEntries == null || !paymentAvailable()) {
            invalid();
            return;
        }

        final Map<Integer, @Positive Integer> templates = new HashMap<>();
        int ingredientsCount = 0;

        for (Map.Entry<InventoryEntry, @Positive Integer> entry : crafterEntries.entrySet()) {
            addTemplate(templates, entry.getKey(), entry.getValue());
            ++ingredientsCount;
        }

        for (Map.Entry<InventoryEntry, @Positive Integer> entry : customerEntries.entrySet()) {
            addTemplate(templates, entry.getKey(), entry.getValue());
            ++ingredientsCount;
        }

        final CraftRecipe recipe = service.craftService().recipe(skill.id(), templates);

        // The ingredients are not consumed when the recipe is invalid
        if (recipe == null || ingredientsCount > slots) {
            invalid();
            return;
        }

        crafterEntries.forEach((entry, quantity) -> entry.remove(quantity));
        customerEntries.forEach((entry, quantity) -> entry.remove(quantity));

        final boolean success = service.craftService().success(job.craftSuccessChance(recipe.ingredients().size()));

        pay(payment);

        if (success) {
            pay(paymentIfSuccess);
            success(recipe);
        } else {
            send(CraftResult.failed());
            sendToMap(CraftIcon.failed(crafter.id(), recipe.itemTemplateId()));
        }

        clear();
    }

    private static void addTemplate(Map<Integer, @Positive Integer> templates, InventoryEntry entry, @Positive int quantity) {
        final Integer previous = templates.get(entry.templateId());

        templates.put(entry.templateId(), previous != null ? previous + quantity : quantity);
    }

    /**
     * Give the item to the customer and the experience to the crafter
     */
    private void success(CraftRecipe recipe) {
        final Item item = service.craftService().itemService().create(recipe.itemTemplateId());
        final InventoryEntry crafted = customer.inventory().add(item);

        send(new CoopExchangeObject(crafted, 1));
        crafter.send(CraftResult.successFor(crafted, customer.player().name()));
        customer.send(CraftResult.successBy(crafted, crafter.player().name()));
        sendToMap(CraftIcon.success(crafter.id(), recipe.itemTemplateId()));

        final int experience = job.craftExperience(recipe.ingredients().size());

        if (experience > 0) {
            service.craftService().jobService().gainExperience(crafter.player(), job, experience);
        }
    }

    /**
     * Move the payment from the customer to the crafter
     */
    private void pay(Payment paid) {
        final long kamas = paid.kamas;

        if (kamas > 0) {
            customer.inventory().removeKamas(kamas);
            crafter.inventory().addKamas(kamas);
        }

        final Map<InventoryEntry, @Positive Integer> items = entries(customer, paid.items);

        if (items != null) {
            items.forEach((entry, quantity) -> {
                entry.remove(quantity);
                crafter.inventory().add(entry.item(), quantity);
            });
        }
    }

    /**
     * Check that the payments are still available
     */
    private boolean paymentAvailable() {
        if (payment.kamas + paymentIfSuccess.kamas > customer.inventory().kamas()) {
            return false;
        }

        final Map<Integer, Integer> used = new HashMap<>(customerIngredients);

        payment.items.forEach((id, quantity) -> used.merge(id, quantity, Integer::sum));
        paymentIfSuccess.items.forEach((id, quantity) -> used.merge(id, quantity, Integer::sum));

        for (Map.Entry<Integer, Integer> item : used.entrySet()) {
            final InventoryEntry entry = entry(customer, item.getKey());

            if (entry == null || entry.quantity() < item.getValue()) {
                return false;
            }
        }

        return true;
    }

    /**
     * The ingredients do not match a recipe, or are no longer available : nothing is consumed
     */
    private void invalid() {
        send(CraftResult.invalidRecipe());
        sendToMap(CraftIcon.invalidRecipe(crafter.id()));
        clear();
    }

    /**
     * Empty the table and the payments after a craft
     */
    private void clear() {
        crafterIngredients.clear();
        customerIngredients.clear();
        payment.items.clear();
        payment.kamas = 0;
        paymentIfSuccess.items.clear();
        paymentIfSuccess.kamas = 0;
        resetReady();
    }

    private void resetReady() {
        if (crafterReady) {
            crafterReady = false;
            send(new ExchangeAccepted(false, crafter));
        }

        if (customerReady) {
            customerReady = false;
            send(new ExchangeAccepted(false, customer));
        }
    }

    /**
     * Get the quantity of the entry which can be used : the entry quantity minus the quantity used elsewhere on the exchange
     */
    private @NonNegative int available(ExplorationPlayer player, InventoryEntry entry, Map<Integer, @Positive Integer> target, int itemEntryId) {
        int used = 0;

        if (player == customer) {
            used += target != customerIngredients ? quantity(customerIngredients, itemEntryId) : 0;
            used += target != payment.items ? quantity(payment.items, itemEntryId) : 0;
            used += target != paymentIfSuccess.items ? quantity(paymentIfSuccess.items, itemEntryId) : 0;
        }

        return Math.max(entry.quantity() - used, 0);
    }

    private static @NonNegative int quantity(Map<Integer, @Positive Integer> items, int itemEntryId) {
        final Integer quantity = items.get(itemEntryId);

        return quantity != null ? quantity : 0;
    }

    private @Nullable InventoryEntry entry(ExplorationPlayer player, int itemEntryId) {
        try {
            final InventoryEntry entry = player.inventory().get(itemEntryId);

            return entry.isDefaultPosition() ? entry : null;
        } catch (InventoryException e) {
            return null;
        }
    }

    /**
     * Get the inventory entries of the items
     *
     * @return The entries with the used quantity, or null if an item is missing
     */
    private @Nullable Map<InventoryEntry, @Positive Integer> entries(ExplorationPlayer player, Map<Integer, @Positive Integer> items) {
        final Map<InventoryEntry, @Positive Integer> entries = new LinkedHashMap<>();

        for (Map.Entry<Integer, @Positive Integer> item : items.entrySet()) {
            final InventoryEntry entry = entry(player, item.getKey());

            if (entry == null || entry.quantity() < item.getValue()) {
                return null;
            }

            entries.put(entry, item.getValue());
        }

        return entries;
    }

    private ExplorationPlayer other(ExplorationPlayer player) {
        return player == crafter ? customer : crafter;
    }

    private void send(Object packet) {
        crafter.send(packet);
        customer.send(packet);
    }

    private void sendToMap(Object packet) {
        final ExplorationMap map = crafter.map();

        if (map != null) {
            map.send(packet);
        } else {
            send(packet);
        }
    }

    private static final class Payment {
        private final Map<Integer, @Positive Integer> items = new LinkedHashMap<>();
        private long kamas = 0;
    }
}
