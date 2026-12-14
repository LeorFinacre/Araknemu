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

package fr.quatrevieux.araknemu.game.exploration.merchant;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.living.entity.player.Merchant;
import fr.quatrevieux.araknemu.data.living.repository.player.MerchantRepository;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.exchange.event.StoreItemsBought;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store.MerchantStoreDialog;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.player.store.PlayerStore;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreEntry;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.PlayerStoreItemMovement;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Character of a player in merchant mode, displayed on the map while the player is disconnected
 * Other players can buy the items of its store
 */
public final class GameMerchant implements ExplorationCreature {
    private final MerchantService service;
    private final MerchantRepository repository;
    private final Merchant entity;
    private final PlayerStore store;
    private final Sprite sprite;
    private final List<MerchantStoreDialog> customers = new CopyOnWriteArrayList<>();
    private @Nullable ExplorationMap map;
    private boolean closed = false;

    @SuppressWarnings({"assignment", "argument"})
    GameMerchant(MerchantService service, MerchantRepository repository, Merchant entity, PlayerStore store) {
        this.service = service;
        this.repository = repository;
        this.entity = entity;
        this.store = store;
        this.sprite = new MerchantSprite(this);
    }

    @Override
    public Sprite sprite() {
        return sprite;
    }

    @Override
    public int id() {
        return Sprite.Type.OFFLINE_CHARACTER.toSpriteId(entity.playerId());
    }

    @Override
    @SuppressWarnings("argument") // Ignore invalid cell
    public ExplorationMapCell cell() {
        final ExplorationMap map = this.map;

        if (map == null) {
            throw new IllegalStateException("The merchant has not join a map");
        }

        return map.get(entity.position().cell());
    }

    @Override
    public Direction orientation() {
        return entity.orientation();
    }

    @Override
    public <R> @Nullable R apply(Operation<R> operation) {
        return operation.onMerchant(this);
    }

    /**
     * The id of the player in merchant mode
     */
    public int playerId() {
        return entity.playerId();
    }

    /**
     * The store of the merchant
     */
    public PlayerStore store() {
        return store;
    }

    /**
     * The map where the merchant is displayed
     */
    public @Nullable ExplorationMap map() {
        return map;
    }

    /**
     * Get the players who are looking at the store
     */
    public List<MerchantStoreDialog> customers() {
        return customers;
    }

    /**
     * Start looking at the store
     *
     * @throws IllegalStateException When the merchant is no longer available
     */
    public synchronized void addCustomer(MerchantStoreDialog customer) {
        if (closed) {
            throw new IllegalStateException("The merchant is closed");
        }

        customers.add(customer);
    }

    /**
     * Stop looking at the store
     */
    public void removeCustomer(MerchantStoreDialog customer) {
        customers.remove(customer);
    }

    /**
     * Buy an item of the store
     * The kamas are kept on the merchant until the next login of the player
     *
     * @param buyer The buyer
     * @param entryId The store entry id
     * @param quantity The quantity to buy
     *
     * @throws IllegalArgumentException When the item is not available, or the buyer has not enough kamas
     */
    public synchronized void buy(ExplorationPlayer buyer, int entryId, @Positive int quantity) {
        final PlayerStoreEntry entry = store.get(entryId);

        if (closed || entry == null || quantity <= 0 || quantity > entry.quantity()) {
            throw new IllegalArgumentException("Item not available");
        }

        final long price = entry.price() * quantity;

        if (price > buyer.inventory().kamas()) {
            throw new IllegalArgumentException("Not enough kamas");
        }

        if (price > 0) {
            buyer.inventory().removeKamas(price);
        }

        entry.remove(quantity);
        buyer.inventory().add(entry.item(), quantity);
        buyer.dispatch(new StoreItemsBought("merchant " + sprite.name() + " (" + playerId() + ")", Collections.singletonMap(entry.item(), quantity), price));

        entity.setEarnedKamas(entity.earnedKamas() + price);
        repository.update(entity);

        final Object movement = entry.quantity() > 0
            ? PlayerStoreItemMovement.updated(entry)
            : PlayerStoreItemMovement.removed(entryId)
        ;

        for (MerchantStoreDialog customer : customers) {
            customer.send(movement);
        }

        if (store.isEmpty()) {
            service.remove(this);
        }
    }

    /**
     * Display the merchant on the map
     */
    void join(ExplorationMap map) {
        this.map = map;
        map.add(this);
    }

    /**
     * Remove the merchant from the map, and close the store of all customers
     *
     * @return The merchant entity, with the earned kamas
     */
    synchronized Merchant close() {
        closed = true;

        final ExplorationMap map = this.map;

        if (map != null) {
            this.map = null;
            map.remove(this);
        }

        for (MerchantStoreDialog customer : customers) {
            customer.leave();
        }

        return entity;
    }

    Merchant entity() {
        return entity;
    }
}
