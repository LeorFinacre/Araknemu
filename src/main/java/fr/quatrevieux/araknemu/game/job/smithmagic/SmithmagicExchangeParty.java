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

import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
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
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.job.CraftIcon;
import fr.quatrevieux.araknemu.network.game.out.job.CraftResult;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Smithmagic table opened by a smithmagic skill on a magic workshop
 *
 * The table contains the modified item, a rune or an element potion, and optionally a signature rune.
 * The ingredients stay in the player inventory until the operation is performed (exchange ready packet).
 * On each operation, the modified item is replaced by a new item, which is put back on the table with the remaining runes.
 */
public final class SmithmagicExchangeParty implements ExchangeParty {
    /**
     * Number of slots of the table : the item, the rune and the signature
     */
    public static final int SLOTS = 3;

    private final ExplorationPlayer player;
    private final GameJob job;
    private final JobSkill skill;
    private final int itemType;
    private final SmithmagicService service;

    /**
     * Inventory entry ids, and quantity of the ingredients put on the table
     */
    private @Nullable Ingredient item;
    private @Nullable Ingredient modifier;
    private @Nullable Ingredient signature;

    public SmithmagicExchangeParty(ExplorationPlayer player, GameJob job, JobSkill skill, int itemType, SmithmagicService service) {
        this.player = player;
        this.job = job;
        this.skill = skill;
        this.itemType = itemType;
        this.service = service;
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
        return ExchangeCreated.withData(ExchangeType.FACTORY_TABLE, SLOTS + ";" + skill.id());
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
        player.interactions().remove();
        send(ExchangeLeaved.accepted());
    }

    @Override
    public synchronized void toggleAccept() {
        final InventoryEntry itemEntry = entry(item);
        final InventoryEntry modifierEntry = entry(modifier);

        if (itemEntry == null || modifierEntry == null) {
            return;
        }

        final ItemTemplate template = itemEntry.item().template();
        final SmithmagicEffects effects = new SmithmagicEffects(itemEntry.effects());
        final InventoryEntry signatureEntry = canSign() ? entry(signature) : null;

        final Operation operation = operate(template, modifierEntry.item().template(), effects);

        if (operation == null) {
            send(CraftResult.invalidRecipe());
            return;
        }

        final boolean applied = operation.applied;

        if (applied && signatureEntry != null) {
            effects.sign(player.player().name());
        }

        final InventoryEntry modified = replace(itemEntry, effects);

        consume(modifierEntry);

        if (signatureEntry != null) {
            consume(signatureEntry);
        }

        if (applied) {
            send(CraftResult.success(template.id()));
            sendToMap(CraftIcon.success(player.id(), template.id()));
            service.jobService().gainExperience(player.player(), job, service.experience(template.level(), operation.weight));
        } else {
            // The result packet clears the table of the client : without it, the consumed runes would be displayed again in the inventory
            send(CraftResult.failed());
            sendToMap(CraftIcon.failed(player.id(), template.id()));
        }

        refreshTable(itemEntry, modified, modifierEntry, signatureEntry);
    }

    /**
     * Apply the rune or the potion on the item
     *
     * @param template The modified item template
     * @param modifierTemplate The rune or the potion
     * @param effects The effects of the item
     *
     * @return The operation, or null if the modifier cannot be applied on the item
     */
    private @Nullable Operation operate(ItemTemplate template, ItemTemplate modifierTemplate, SmithmagicEffects effects) {
        final Rune rune = Rune.fromTemplate(modifierTemplate);

        if (rune != null) {
            final SmithmagicService.Result result = service.applyRune(template, effects, rune);

            if (result == SmithmagicService.Result.NEUTRAL_SUCCESS) {
                send(Information.smithmagicNeutralSuccess());
            } else if (result == SmithmagicService.Result.FAILURE) {
                send(Information.smithmagicFailure());
            }

            return new Operation(result != SmithmagicService.Result.FAILURE, (int) rune.weight());
        }

        final ElementPotion potion = ElementPotion.fromTemplate(modifierTemplate);

        if (potion == null || !effects.hasNeutralDamage()) {
            return null;
        }

        return new Operation(service.applyPotion(effects, potion, job.level(), template.level()), potion.level());
    }

    @Override
    public void kamas(long quantity) {
        // Kamas cannot be used on the smithmagic
    }

    @Override
    public synchronized void item(int itemEntryId, int quantity) {
        final InventoryEntry entry;

        try {
            entry = player.inventory().get(itemEntryId);
        } catch (InventoryException e) {
            removeIngredient(itemEntryId);
            return;
        }

        if (quantity < 0) {
            remove(entry, -quantity);
            return;
        }

        if (quantity == 0 || !entry.isDefaultPosition()) {
            return;
        }

        final Slot slot = slot(entry);

        if (slot == null) {
            return;
        }

        final Ingredient current = get(slot);

        // Another item is already on the slot
        if (current != null && current.entryId != itemEntryId) {
            return;
        }

        final int maxQuantity = slot == Slot.MODIFIER ? entry.quantity() : 1;
        final int newQuantity = Math.min((current != null ? current.quantity : 0) + quantity, maxQuantity);

        set(slot, new Ingredient(itemEntryId, newQuantity));
        send(new LocalExchangeObject(entry, newQuantity));
    }

    @Override
    public void send(Object packet) {
        player.send(packet);
    }

    /**
     * Remove a quantity of an ingredient from the table
     */
    private void remove(InventoryEntry entry, int quantity) {
        for (Slot slot : Slot.values()) {
            final Ingredient current = get(slot);

            if (current == null || current.entryId != entry.id()) {
                continue;
            }

            final int newQuantity = current.quantity - quantity;

            set(slot, newQuantity > 0 ? new Ingredient(entry.id(), newQuantity) : null);
            send(new LocalExchangeObject(entry, Math.max(newQuantity, 0)));
        }
    }

    private void removeIngredient(int entryId) {
        for (Slot slot : Slot.values()) {
            final Ingredient current = get(slot);

            if (current != null && current.entryId == entryId) {
                set(slot, null);
            }
        }
    }

    /**
     * Get the slot of the table where the item can be put
     *
     * @return The slot, or null if the item cannot be used by the smithmagic
     */
    private @Nullable Slot slot(InventoryEntry entry) {
        final Item item = entry.item();
        final ItemTemplate template = item.template();

        if (template.id() == SmithmagicService.SIGNATURE_RUNE) {
            return canSign() ? Slot.SIGNATURE : null;
        }

        if (Rune.fromTemplate(template) != null) {
            return Slot.MODIFIER;
        }

        if (ElementPotion.fromTemplate(template) != null) {
            return isWeaponSkill() ? Slot.MODIFIER : null;
        }

        if (template.type() == itemType) {
            return Slot.ITEM;
        }

        return null;
    }

    /**
     * Only the weapons can be modified by an element potion (forgemagus and sculptemagus jobs)
     */
    private boolean isWeaponSkill() {
        return skill.jobId() < 60;
    }

    private boolean canSign() {
        return job.level() >= SmithmagicService.SIGNATURE_MIN_LEVEL;
    }

    /**
     * Replace the modified item by a new item with the new effects
     *
     * @return The entry of the new item
     */
    private InventoryEntry replace(InventoryEntry entry, SmithmagicEffects effects) {
        final Item newItem = service.itemService().retrieve(entry.templateId(), effects.toList());

        entry.remove(1);

        final InventoryEntry modified = player.inventory().add(newItem);

        send(new DistantExchangeObject(modified, 1));

        return modified;
    }

    private void consume(InventoryEntry entry) {
        entry.remove(1);
    }

    /**
     * Put the new item, and the remaining runes on the table
     */
    private void refreshTable(InventoryEntry oldItem, InventoryEntry newItem, InventoryEntry modifierEntry, @Nullable InventoryEntry signatureEntry) {
        send(new LocalExchangeObject(oldItem, 0));

        item = new Ingredient(newItem.id(), 1);
        send(new LocalExchangeObject(newItem, 1));

        modifier = remaining(modifier, modifierEntry);

        if (signatureEntry != null) {
            signature = remaining(signature, signatureEntry);
        }
    }

    /**
     * Update the quantity of a consumed ingredient on the table
     *
     * @return The new ingredient, or null if there is no more items on the table
     */
    private @Nullable Ingredient remaining(@Nullable Ingredient ingredient, InventoryEntry entry) {
        if (ingredient == null) {
            return null;
        }

        final int quantity = Math.min(ingredient.quantity - 1, entry.quantity());

        send(new LocalExchangeObject(entry, Math.max(quantity, 0)));

        return quantity > 0 ? new Ingredient(entry.id(), quantity) : null;
    }

    /**
     * Get the inventory entry of an ingredient
     *
     * @return The entry, or null if the ingredient is not on the table, or not available anymore
     */
    private @Nullable InventoryEntry entry(@Nullable Ingredient ingredient) {
        if (ingredient == null) {
            return null;
        }

        try {
            final InventoryEntry entry = player.inventory().get(ingredient.entryId);

            return entry.isDefaultPosition() && entry.quantity() > 0 ? entry : null;
        } catch (InventoryException e) {
            return null;
        }
    }

    private @Nullable Ingredient get(Slot slot) {
        switch (slot) {
            case ITEM:
                return item;
            case MODIFIER:
                return modifier;
            default:
                return signature;
        }
    }

    private void set(Slot slot, @Nullable Ingredient ingredient) {
        switch (slot) {
            case ITEM:
                item = ingredient;
                break;
            case MODIFIER:
                modifier = ingredient;
                break;
            default:
                signature = ingredient;
        }
    }

    private void sendToMap(Object packet) {
        final ExplorationMap map = player.map();

        if (map != null) {
            map.send(packet);
        } else {
            send(packet);
        }
    }

    private enum Slot {
        ITEM,
        MODIFIER,
        SIGNATURE,
    }

    /**
     * Result of a smithmagic operation
     */
    private static final class Operation {
        /**
         * The rune or the potion has been applied
         */
        private final boolean applied;

        /**
         * The weight used to compute the job experience
         */
        private final int weight;

        private Operation(boolean applied, int weight) {
            this.applied = applied;
            this.weight = weight;
        }
    }

    private static final class Ingredient {
        private final int entryId;
        private final int quantity;

        private Ingredient(int entryId, int quantity) {
            this.entryId = entryId;
            this.quantity = quantity;
        }
    }
}
