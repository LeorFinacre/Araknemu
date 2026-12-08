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

package fr.quatrevieux.araknemu.game.mountpark;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.living.entity.mountpark.MountParkItem;
import fr.quatrevieux.araknemu.data.living.repository.mountpark.MountParkItemRepository;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildRight;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.mountpark.MountParkItems;
import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Handle the breeding items placed into the mount parks
 */
public final class ParkItemService {
    /**
     * Error "Impossible de modifier la structure des enclos publics."
     */
    public static final int PUBLIC_PARK_ERROR = 92;

    /**
     * Error "Impossible de modifier la structure d'un enclos qui ne vous appartient pas."
     */
    public static final int NOT_OWNER_ERROR = 93;

    /**
     * Error "L'enclos est plein pour le moment."
     */
    public static final int PARK_FULL_ERROR = 107;

    private final MountParkItemRepository repository;
    private final MountParkService parkService;
    private final ItemService itemService;
    private final GameConfiguration configuration;

    private @MonotonicNonNull Map<Integer, Map<Integer, MountParkItem>> items;

    public ParkItemService(MountParkItemRepository repository, MountParkService parkService, ItemService itemService, GameConfiguration configuration) {
        this.repository = repository;
        this.parkService = parkService;
        this.itemService = itemService;
        this.configuration = configuration;
    }

    /**
     * Check if the item is a breeding item
     */
    public boolean isBreedingItem(Item item) {
        return BreedingItemType.byItem(item.template().id()) != null;
    }

    /**
     * Get the items placed into the park
     */
    public Collection<MountParkItem> byMap(int mapId) {
        final Map<Integer, MountParkItem> parkItems = items().get(mapId);

        return parkItems == null ? Collections.emptyList() : new ArrayList<>(parkItems.values());
    }

    /**
     * Get the item placed on the cell
     *
     * @return The item, or null if there is no item on the cell
     */
    public @Nullable MountParkItem get(int mapId, int cellId) {
        final Map<Integer, MountParkItem> parkItems = items().get(mapId);

        return parkItems == null ? null : parkItems.get(cellId);
    }

    /**
     * Get the packet of the items placed into the park
     *
     * @return The packet, or null if there is no items
     */
    public @Nullable Object packet(int mapId) {
        if (parkService.get(mapId) == null) {
            return null;
        }

        final Collection<MountParkItem> parkItems = byMap(mapId);

        return parkItems.isEmpty() ? null : MountParkItems.add(parkItems);
    }

    /**
     * Place a breeding item on a cell of the park
     * The player must be member of the owner guild, with the right to arrange the parks
     *
     * @param player The player
     * @param item The breeding item to place
     * @param cellId The target cell
     *
     * @return true if the item is placed, and must be removed from the inventory
     */
    public boolean place(ExplorationPlayer player, Item item, int cellId) {
        final ExplorationMap map = player.map();
        final GameMountPark park = map == null ? null : parkService.get(map.id());

        if (map == null || park == null || !checkArrange(player, park)) {
            return false;
        }

        if (!isParkCell(park, cellId) || get(map.id(), cellId) != null) {
            return false;
        }

        if (byMap(map.id()).size() >= park.itemCapacity()) {
            player.send(new Error(PARK_FULL_ERROR));
            return false;
        }

        final int maxDurability = maxDurability(item);
        final MountParkItem parkItem = repository.add(new MountParkItem(
            map.id(),
            configuration.id(),
            Asserter.castNonNegative(cellId),
            item.template().id(),
            Asserter.castNonNegative(Math.min(durability(item, maxDurability), maxDurability)),
            Asserter.castNonNegative(maxDurability)
        ));

        items().computeIfAbsent(map.id(), id -> new ConcurrentHashMap<>()).put(cellId, parkItem);
        map.send(MountParkItems.add(parkItem));

        return true;
    }

    /**
     * Remove a breeding item from the park, and give it back to the player with its remaining durability
     *
     * @return false if the item cannot be removed
     */
    public boolean remove(ExplorationPlayer player, int cellId) {
        final ExplorationMap map = player.map();
        final GameMountPark park = map == null ? null : parkService.get(map.id());
        final MountParkItem parkItem = map == null ? null : get(map.id(), cellId);

        if (map == null || park == null || parkItem == null || !checkArrange(player, park)) {
            return false;
        }

        final Map<Integer, MountParkItem> parkItems = items().get(map.id());

        if (parkItems == null || parkItems.remove(cellId) == null) {
            return false;
        }

        repository.delete(parkItem);
        map.send(MountParkItems.remove(cellId));

        final List<ItemTemplateEffectEntry> effects = itemService.create(parkItem.itemTemplateId()).template().effects().stream()
            .map(effect -> effect.effect() == Effect.BREAKABLE_ITEM_POINTS ? resistance(parkItem) : effect)
            .collect(Collectors.toList())
        ;

        player.player().inventory().add(itemService.retrieve(parkItem.itemTemplateId(), effects));

        return true;
    }

    /**
     * A mount touched the item : decrease its durability
     * The "classic" items, and the items of the public parks do not lose durability
     */
    public void wear(ExplorationMap map, MountParkItem item) {
        if (item.durability() == 0 || !BreedingItemType.breakable(item.itemTemplateId())) {
            return;
        }

        final GameMountPark park = parkService.get(map.id());

        if (park == null || park.isPublic()) {
            return;
        }

        item.setDurability(Asserter.castNonNegative(item.durability() - 1));
        repository.save(item);
        map.send(MountParkItems.add(item));
    }

    /**
     * Check if the player can place or remove items into the park
     */
    public static boolean canArrange(ExplorationPlayer player, GameMountPark park) {
        if (park.isPublic() || park.owner() == null) {
            return false;
        }

        final GameGuildMember member = player.player().guildMember();

        return member != null && park.ownedBy(member.guild().id()) && member.can(GuildRight.ARRANGE_MOUNT_PARK);
    }

    /**
     * Check if the player can place or remove items into the park, and send the error otherwise
     */
    private static boolean checkArrange(ExplorationPlayer player, GameMountPark park) {
        if (park.isPublic()) {
            player.send(new Error(PUBLIC_PARK_ERROR));
            return false;
        }

        if (!canArrange(player, park)) {
            player.send(new Error(NOT_OWNER_ERROR));
            return false;
        }

        return true;
    }

    private static boolean isParkCell(GameMountPark park, int cellId) {
        for (int cell : park.cells()) {
            if (cell == cellId) {
                return true;
            }
        }

        return false;
    }

    /**
     * The maximum durability of the item, given by the resistance effect of the template
     */
    private static int maxDurability(Item item) {
        return item.template().effects().stream()
            .filter(effect -> effect.effect() == Effect.BREAKABLE_ITEM_POINTS)
            .mapToInt(effect -> Asserter.castNonNegative(Math.max(effect.min(), effect.max())))
            .findFirst()
            .orElse(0)
        ;
    }

    /**
     * The resistance effect of a removed item, displayed as "current / max" by the client
     * The arguments are : max, current, max
     */
    private static ItemTemplateEffectEntry resistance(MountParkItem parkItem) {
        return new ItemTemplateEffectEntry(
            Effect.BREAKABLE_ITEM_POINTS,
            parkItem.maxDurability(),
            parkItem.durability(),
            parkItem.maxDurability(),
            "0d0+" + parkItem.durability()
        );
    }

    /**
     * The current durability of the item
     * The arguments are max, current, max ; an item without the max argument has its full durability
     */
    private static int durability(Item item, int maxDurability) {
        return item.specials().stream()
            .filter(effect -> effect.effect() == Effect.BREAKABLE_ITEM_POINTS)
            .mapToInt(effect -> effect.arguments()[2] == 0 ? maxDurability : effect.arguments()[1])
            .findFirst()
            .orElse(maxDurability)
        ;
    }

    private synchronized Map<Integer, Map<Integer, MountParkItem>> items() {
        if (items != null) {
            return items;
        }

        final Map<Integer, Map<Integer, MountParkItem>> loaded = new ConcurrentHashMap<>();

        for (MountParkItem item : repository.byServer(configuration.id())) {
            loaded.computeIfAbsent(item.mapId(), id -> new ConcurrentHashMap<>()).put(item.cellId(), item);
        }

        return items = loaded;
    }
}
