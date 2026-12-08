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

package fr.quatrevieux.araknemu.game.exploration.ground;

import fr.arakne.utils.maps.CoordinateCell;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.activity.ActivityService;
import fr.quatrevieux.araknemu.game.activity.SimpleTask;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.ground.event.GroundItemAdded;
import fr.quatrevieux.araknemu.game.exploration.ground.event.GroundItemRemoved;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.TriggerCell;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.listener.map.ground.PickUpGroundItem;
import fr.quatrevieux.araknemu.game.listener.map.ground.SendGroundItemAdded;
import fr.quatrevieux.araknemu.game.listener.map.ground.SendGroundItemRemoved;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handle items dropped on the ground of the maps
 *
 * Only one stack of items can be dropped per cell, and the dropped items are removed after a configured delay
 * The items are only kept in memory, so they are lost on server restart
 */
public final class GroundItemService implements EventsSubscriber {
    /**
     * Maximum distance between the player and the cell where the item is dropped
     */
    public static final int MAX_DROP_DISTANCE = 3;

    private final GameConfiguration.EconomyConfiguration configuration;
    private final ActivityService activityService;

    /**
     * Ground items indexed by map id, then by cell id
     */
    private final Map<Integer, Map<Integer, GroundItem>> itemsByMap = new ConcurrentHashMap<>();

    public GroundItemService(GameConfiguration.EconomyConfiguration configuration, ActivityService activityService) {
        this.configuration = configuration;
        this.activityService = activityService;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<MapLoaded>() {
                @Override
                public void on(MapLoaded event) {
                    final ExplorationMap map = event.map();

                    map.dispatcher().add(new PickUpGroundItem(GroundItemService.this));
                    map.dispatcher().add(new SendGroundItemAdded(map));
                    map.dispatcher().add(new SendGroundItemRemoved(map));
                }

                @Override
                public Class<MapLoaded> event() {
                    return MapLoaded.class;
                }
            },
        };
    }

    /**
     * Get all items dropped on the map
     */
    public Collection<GroundItem> items(ExplorationMap map) {
        final Map<Integer, GroundItem> items = itemsByMap.get(map.id());

        return items == null ? Collections.emptyList() : Collections.unmodifiableCollection(new ArrayList<>(items.values()));
    }

    /**
     * Get the item dropped on the given cell
     *
     * @return The item, or null if there is no item on the cell
     */
    public @Nullable GroundItem get(ExplorationMapCell cell) {
        final Map<Integer, GroundItem> items = itemsByMap.get(cell.map().id());

        return items == null ? null : items.get(cell.id());
    }

    /**
     * Drop an item of the player inventory on a free cell around the player
     * The nearest free cells are used first, up to {@link GroundItemService#MAX_DROP_DISTANCE}
     *
     * @param player The player who drops the item
     * @param entryId The inventory entry id
     * @param quantity The quantity to drop
     *
     * @return The dropped item
     *
     * @throws GroundItemException When the item cannot be dropped
     */
    public synchronized GroundItem drop(ExplorationPlayer player, int entryId, int quantity) {
        final ExplorationMap map = player.map();

        if (map == null || quantity < 1) {
            throw new GroundItemException(GroundItemException.Reason.NOT_DROPPABLE);
        }

        final InventoryEntry entry;

        try {
            entry = player.inventory().get(entryId);
        } catch (InventoryException e) {
            throw new GroundItemException(GroundItemException.Reason.NOT_DROPPABLE);
        }

        if (!entry.isDefaultPosition() || quantity > entry.quantity()) {
            throw new GroundItemException(GroundItemException.Reason.NOT_DROPPABLE);
        }

        final ExplorationMapCell cell = freeCellAround(player.cell());

        if (cell == null) {
            throw new GroundItemException(GroundItemException.Reason.NO_FREE_CELL);
        }

        entry.remove(quantity);

        final GroundItem item = new GroundItem(entry.item(), quantity, cell);

        itemsByMap.computeIfAbsent(map.id(), id -> new ConcurrentHashMap<>()).put(cell.id(), item);
        map.dispatch(new GroundItemAdded(item));

        activityService.execute(
            new SimpleTask(logger -> expire(item))
                .setDelay(configuration.droppedItemLifetime())
                .setMaxTries(1)
                .setName("Remove expired ground item")
        );

        return item;
    }

    /**
     * Pick up the item dropped on the cell, if any
     * The item is added to the player inventory, without checking the weight
     *
     * @param player The player who picks up the item
     * @param cell The cell where the player stands
     *
     * @return The picked up item, or null if there is no item on the cell
     */
    public synchronized @Nullable GroundItem pickUp(ExplorationPlayer player, ExplorationMapCell cell) {
        final GroundItem item = remove(cell);

        if (item == null) {
            return null;
        }

        player.inventory().add(item.item(), item.quantity());
        cell.map().dispatch(new GroundItemRemoved(item));

        return item;
    }

    /**
     * Remove the item from the ground when its lifetime is reached
     * Does nothing if the item has already been picked up
     */
    synchronized void expire(GroundItem item) {
        final Map<Integer, GroundItem> items = itemsByMap.get(item.cell().map().id());

        if (items != null && items.remove(item.cell().id(), item)) {
            item.cell().map().dispatch(new GroundItemRemoved(item));
        }
    }

    private @Nullable GroundItem remove(ExplorationMapCell cell) {
        final Map<Integer, GroundItem> items = itemsByMap.get(cell.map().id());

        return items == null ? null : items.remove(cell.id());
    }

    /**
     * Find the nearest free cell around the given one
     * A free cell is walkable, without creature, trigger or item
     */
    private @Nullable ExplorationMapCell freeCellAround(ExplorationMapCell origin) {
        final CoordinateCell<ExplorationMapCell> originCoordinates = origin.coordinate();
        final ExplorationMap map = origin.map();

        for (int distance = 1; distance <= MAX_DROP_DISTANCE; ++distance) {
            for (int id = 0; id < map.size(); ++id) {
                final ExplorationMapCell cell = map.get(id);

                if (originCoordinates.distance(cell) == distance && canDropOn(cell)) {
                    return cell;
                }
            }
        }

        return null;
    }

    private boolean canDropOn(ExplorationMapCell cell) {
        return !(cell instanceof TriggerCell) && cell.free() && get(cell) == null;
    }
}
