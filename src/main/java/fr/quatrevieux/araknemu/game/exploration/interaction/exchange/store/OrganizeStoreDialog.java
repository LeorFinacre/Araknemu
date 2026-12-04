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

package fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeInteraction;
import fr.quatrevieux.araknemu.game.item.inventory.ItemEntry;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.player.store.PlayerStore;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreEntry;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.PlayerStoreItemMovement;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.PlayerStoreList;

/**
 * Dialog for organizing the store of the player : put items on sale, change prices, or take back items
 */
public final class OrganizeStoreDialog implements ExchangeInteraction {
    private final ExplorationPlayer player;
    private final PlayerStore store;

    public OrganizeStoreDialog(ExplorationPlayer player, PlayerStore store) {
        this.player = player;
        this.store = store;
    }

    @Override
    public Interaction start() {
        player.send(new ExchangeCreated(ExchangeType.PLAYER_STORE_SELL));
        player.send(new PlayerStoreList(store.entries()));

        return this;
    }

    @Override
    public void stop() {
        leave();
    }

    @Override
    public void leave() {
        player.interactions().remove();
        player.send(ExchangeLeaved.accepted());
    }

    /**
     * Get the store of the player
     */
    public PlayerStore store() {
        return store;
    }

    /**
     * Move an item between the inventory and the store, or change its price
     *
     * @param itemId The inventory entry id when the quantity is positive, or the store entry id otherwise
     * @param quantity Positive for putting the item on sale, negative for taking it back, or zero for changing the price
     * @param price The unit price
     */
    public void item(int itemId, int quantity, long price) {
        try {
            if (quantity > 0) {
                putOnSale(itemId, quantity, price);
            } else if (quantity < 0) {
                takeBack(itemId, -quantity);
            } else {
                changePrice(itemId, price);
            }
        } catch (InventoryException e) {
            // Invalid item or quantity : ignore the movement
        }
    }

    private void putOnSale(int inventoryEntryId, int quantity, long price) {
        final ItemEntry entry = player.inventory().get(inventoryEntryId);

        if (!entry.isDefaultPosition() || price <= 0) {
            throw new InventoryException("Cannot sell this item");
        }

        final int sellQuantity = Math.min(quantity, entry.quantity());

        if (sellQuantity <= 0) {
            throw new InventoryException("Invalid quantity");
        }

        entry.remove(sellQuantity);

        player.send(PlayerStoreItemMovement.updated(store.add(entry.item(), sellQuantity, price)));
    }

    private void takeBack(int storeEntryId, int quantity) {
        final PlayerStoreEntry entry = store.get(storeEntryId);

        if (entry == null) {
            throw new InventoryException("Item not found");
        }

        final int takenQuantity = Math.min(quantity, entry.quantity());

        if (takenQuantity <= 0) {
            throw new InventoryException("Invalid quantity");
        }

        entry.remove(takenQuantity);
        player.inventory().add(entry.item(), takenQuantity);

        player.send(entry.quantity() > 0 ? PlayerStoreItemMovement.updated(entry) : PlayerStoreItemMovement.removed(storeEntryId));
    }

    private void changePrice(int storeEntryId, long price) {
        final PlayerStoreEntry entry = store.get(storeEntryId);

        if (entry == null || price <= 0) {
            throw new InventoryException("Cannot change the price");
        }

        store.setPrice(entry, price);
        player.send(PlayerStoreItemMovement.updated(entry));
    }
}
