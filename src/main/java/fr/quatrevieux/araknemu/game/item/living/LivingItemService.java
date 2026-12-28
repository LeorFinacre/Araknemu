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

package fr.quatrevieux.araknemu.game.item.living;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.listener.player.living.RefreshLivingItemsMoods;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.InventorySlots;
import fr.quatrevieux.araknemu.game.world.creature.accessory.AccessoryType;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.object.SpriteAccessories;
import org.checkerframework.common.value.qual.IntRange;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handle the living items (Obvijevans) : association to an equipped item, dissociation, skin and meals
 *
 * @see LivingItem
 */
public final class LivingItemService implements EventsSubscriber {
    private final ItemService itemService;
    private final Clock clock;

    public LivingItemService(ItemService itemService, Clock clock) {
        this.itemService = itemService;
        this.clock = clock;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    event.player().dispatcher().add(new RefreshLivingItemsMoods(event.player(), LivingItemService.this));
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
        };
    }

    /**
     * Get the living item of an inventory entry : the Obvijevan itself, or the one associated to the item
     */
    public static Optional<LivingItem> living(InventoryEntry entry) {
        return LivingItem.parse(entry.templateId(), entry.item().type().id(), entry.effects());
    }

    /**
     * Associate the living item to the item equipped on the given position
     * The host must be of the type liked by the living item, and must not have a living item yet
     * One living item is removed from the inventory, and its state is moved to the host
     *
     * @return false if the association is not possible : the error is sent to the player
     */
    public boolean associate(GamePlayer player, InventoryEntry living, @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int position) {
        final Optional<LivingItem> state = living(living)
            .filter(item -> living.item().type().id() == LivingItem.ITEM_TYPE)
        ;
        final Optional<InventoryEntry> host = position < 0 ? Optional.empty() : player.inventory().bySlot(position);

        if (!state.isPresent() || !host.isPresent() || living.position() != -1) {
            player.send(Error.livingItemNeedsHost());
            return false;
        }

        final InventoryEntry hostEntry = host.get();

        if (hostEntry.item().type().id() != state.get().type() || living(hostEntry).isPresent()) {
            player.send(Error.livingItemNeedsHost());
            return false;
        }

        final LivingItem associated = state.get().withMoodAt(now()).associated(living.templateId());

        living.remove(1);
        update(player, hostEntry, associated);

        return true;
    }

    /**
     * Dissociate the living item from its host : the living item is created back into the inventory
     *
     * @return false if the item has no associated living item
     */
    public boolean dissociate(GamePlayer player, InventoryEntry host) {
        final Optional<LivingItem> state = living(host).filter(item -> item.template() > 0);

        if (!state.isPresent()) {
            return false;
        }

        final LivingItem living = state.get().withMoodAt(now());

        update(player, host, null);
        player.inventory().add(itemService.retrieve(living.template(), LivingItem.replace(new ArrayList<>(), living.associated(0))));

        return true;
    }

    /**
     * Change the skin of the living item, associated or not
     *
     * @return false if the skin is not available
     */
    public boolean changeSkin(GamePlayer player, InventoryEntry entry, int skin) {
        final Optional<LivingItem> state = living(entry);

        if (!state.isPresent() || skin < 1 || skin > state.get().level()) {
            return false;
        }

        update(player, entry, state.get().withMoodAt(now()).withSkin(skin));

        return true;
    }

    /**
     * Feed the living item associated to the host with an item of its type
     * The food must not be equipped, nor be a living item or a host. One food item is destroyed.
     *
     * @return false if the meal is refused
     */
    public boolean feed(GamePlayer player, InventoryEntry host, InventoryEntry food) {
        final Optional<LivingItem> state = living(host).filter(item -> item.template() > 0);

        if (!state.isPresent() || !isFood(host, food, state.get())) {
            return false;
        }

        final LocalDateTime now = now();

        if (!state.get().acceptsMealAt(now)) {
            player.send(Error.livingItemNotHungry());
            return false;
        }

        final int foodLevel = food.item().template().level();

        food.remove(1);
        update(player, host, state.get().feed(foodLevel, now));

        return true;
    }

    /**
     * Update the mood of the living items of the player, if it has changed with the time
     */
    public void refreshMoods(GamePlayer player) {
        final LocalDateTime now = now();
        final List<InventoryEntry> entries = new ArrayList<>();

        player.inventory().forEach(entries::add);

        for (InventoryEntry entry : entries) {
            living(entry)
                .filter(state -> state.moodAt(now) != state.mood())
                .ifPresent(state -> update(player, entry, state.withMoodAt(now)))
            ;
        }
    }

    /**
     * Check if the item can be eaten by the living item : an item of its type, not equipped, which is not the host nor a living item
     */
    private boolean isFood(InventoryEntry host, InventoryEntry food, LivingItem living) {
        if (food.id() == host.id() || food.position() != -1) {
            return false;
        }

        return food.item().type().id() == living.type() && !living(food).isPresent();
    }

    private void update(GamePlayer player, InventoryEntry entry, @Nullable LivingItem living) {
        entry.replace(itemService.retrieve(entry.templateId(), LivingItem.replace(entry.effects(), living)));

        if (!AccessoryType.isAccessorySlot(entry.position()) || !player.isExploring()) {
            return;
        }

        final ExplorationMap map = player.exploration().map();

        if (map != null) {
            map.send(new SpriteAccessories(player.id(), player.spriteInfo().accessories()));
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock).truncatedTo(ChronoUnit.MINUTES);
    }
}
