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

package fr.quatrevieux.araknemu.game.exploration.house.chest;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestItem;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestStorage;
import fr.quatrevieux.araknemu.data.living.repository.account.HouseChestItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.HouseChestStorageRepository;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.HouseChest;
import fr.quatrevieux.araknemu.data.world.repository.environment.HouseChestRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.account.AccountService;
import fr.quatrevieux.araknemu.game.account.GameAccount;
import fr.quatrevieux.araknemu.game.account.bank.Bank;
import fr.quatrevieux.araknemu.game.account.bank.BankService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;
import fr.quatrevieux.araknemu.game.exploration.house.GuildHouseRight;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.house.event.HouseSold;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.listener.player.exchange.chest.SaveChestItems;
import fr.quatrevieux.araknemu.network.game.out.house.ChestLockState;
import fr.quatrevieux.araknemu.network.game.out.info.PropertyError;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Handle the house chests
 *
 * Chest access rules:
 * - the owner of the house can always open its chests
 * - the members of the guild which shares the house can open the chests without code, if the right is given
 * - the other players cannot open the chests if the house forbids it to the players which are not members of the guild
 * - a chest which is not locked can be opened by anyone
 * - a locked chest requires its code
 * - the chests of a house without owner cannot be opened
 * - the public chests (i.e. the trash cans) can be opened by anyone, and cannot be locked
 *
 * When the house is sold, the content of its chests is moved to the bank of the seller, and the chests are unlocked.
 */
public final class ChestService implements PreloadableService, EventsSubscriber {
    private final HouseChestRepository repository;
    private final HouseChestStorageRepository storageRepository;
    private final HouseChestItemRepository itemRepository;
    private final HouseService houseService;
    private final ItemService itemService;
    private final AccountService accountService;
    private final BankService bankService;
    private final ExplorationMapService mapService;
    private final GameConfiguration configuration;

    private final Map<Position, GameChest> chestsByPosition = new ConcurrentHashMap<>();
    private final Map<Integer, List<GameChest>> chestsByMap = new ConcurrentHashMap<>();
    private final Map<Integer, List<GameChest>> chestsByHouse = new ConcurrentHashMap<>();

    public ChestService(HouseChestRepository repository, HouseChestStorageRepository storageRepository, HouseChestItemRepository itemRepository, HouseService houseService, ItemService itemService, AccountService accountService, BankService bankService, ExplorationMapService mapService, GameConfiguration configuration) {
        this.repository = repository;
        this.storageRepository = storageRepository;
        this.itemRepository = itemRepository;
        this.houseService = houseService;
        this.itemService = itemService;
        this.accountService = accountService;
        this.bankService = bankService;
        this.mapService = mapService;
        this.configuration = configuration;
    }

    @Override
    public void init(Logger logger) {
        logger.info("Loading house chests...");

        chestsByPosition.clear();
        chestsByMap.clear();
        chestsByHouse.clear();

        final Map<Integer, HouseChestStorage> storages = new HashMap<>();

        for (HouseChestStorage storage : storageRepository.byServer(configuration.id())) {
            storages.put(storage.chestId(), storage);
        }

        int publicChests = 0;

        for (HouseChest entity : repository.all()) {
            final GameHouse house = entity.houseId() == HouseChest.NO_HOUSE ? null : houseService.get(entity.houseId());

            if (house == null && entity.houseId() != HouseChest.NO_HOUSE) {
                continue;
            }

            final HouseChestStorage storage = storages.getOrDefault(entity.id(), new HouseChestStorage(entity.id(), configuration.id(), 0, ""));
            final GameChest chest = new GameChest(entity, house, storage);

            chestsByPosition.put(chest.position(), chest);
            chestsByMap.computeIfAbsent(chest.position().map(), id -> new ArrayList<>()).add(chest);

            if (house != null) {
                chestsByHouse.computeIfAbsent(house.id(), id -> new ArrayList<>()).add(chest);
            } else {
                ++publicChests;
            }
        }

        logger.info("{} house chests loaded ({} public chests)", chestsByPosition.size(), publicChests);
    }

    @Override
    public String name() {
        return "house_chest";
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<HouseSold>() {
                @Override
                public void on(HouseSold event) {
                    empty(event.house(), event.sellerAccountId());
                }

                @Override
                public Class<HouseSold> event() {
                    return HouseSold.class;
                }
            },
        };
    }

    /**
     * Get a chest by its position
     *
     * @return The chest, or null if there is no chest at this position
     */
    public @Nullable GameChest get(@NonNegative int mapId, @NonNegative int cellId) {
        return chestsByPosition.get(new Position(mapId, cellId));
    }

    /**
     * Get all chests of the map
     */
    public Collection<GameChest> byMap(int mapId) {
        return Collections.unmodifiableCollection(chestsByMap.getOrDefault(mapId, Collections.emptyList()));
    }

    /**
     * Get all chests of the house
     */
    public Collection<GameChest> byHouse(GameHouse house) {
        return Collections.unmodifiableCollection(chestsByHouse.getOrDefault(house.id(), Collections.emptyList()));
    }

    /**
     * Check if the player can open the chest without entering its code
     */
    public boolean canOpenWithoutCode(GameChest chest, ExplorationPlayer player) {
        final GameHouse house = chest.house();

        return house == null
            || house.freeAccess(player.account().id(), player.player().guildMember(), GuildHouseRight.ALLOW_CHESTS_GUILD)
            || !chest.locked()
        ;
    }

    /**
     * Check if the access to the chest is forbidden to the player
     * The house may forbid the access to its chests to the players which are not members of its guild
     */
    public boolean forbidden(GameChest chest, ExplorationPlayer player) {
        final GameHouse house = chest.house();

        return house != null && house.forbidden(player.account().id(), player.player().guildMember(), GuildHouseRight.FORBID_CHESTS_OTHERS);
    }

    /**
     * Open the chest storage
     *
     * @param chest The chest to open
     * @param player The player
     *
     * @return false if the chest cannot be opened (house without owner, or chest used by another player)
     *         A public chest can always be opened if it is not used
     */
    public boolean open(GameChest chest, ExplorationPlayer player) {
        final GameHouse house = chest.house();

        if ((house != null && !house.owned()) || forbidden(chest, player)) {
            return false;
        }

        if (!chest.use(player)) {
            player.send(PropertyError.storageAlreadyUsed());
            return false;
        }

        final ChestInventory inventory = new ChestInventory(this, chest, configuration.economy().houseChestMaxItems());

        inventory.dispatcher().register(new SaveChestItems(itemRepository));
        player.interactions().start(new ChestExchangeParty(player, inventory).dialog());

        return true;
    }

    /**
     * Lock the chest with a code, or remove the lock
     *
     * @param chest The chest
     * @param player The player who locks the chest. Must be the owner of the house.
     * @param code The new code. Use {@link HouseService#NO_CODE} to remove the lock.
     *
     * @return true on success, or false if the player is not the owner, or if the code is invalid
     */
    public synchronized boolean lock(GameChest chest, ExplorationPlayer player, String code) {
        final GameHouse house = chest.house();

        if (house == null || !house.ownedBy(player.account().id()) || code.isEmpty() || code.length() > HouseService.LOCK_CODE_LENGTH) {
            return false;
        }

        chest.storage().setLockCode(HouseService.NO_CODE.equals(code) ? "" : code);
        save(chest);
        refresh(chest);

        return true;
    }

    /**
     * Get the packets to send to a player who joins the given map
     */
    public Collection<Object> packets(int mapId) {
        return byMap(mapId).stream()
            .filter(chest -> !chest.isPublic())
            .map(ChestLockState::new)
            .collect(Collectors.toList())
        ;
    }

    /**
     * Save the chest state (kamas and lock code)
     */
    void save(GameChest chest) {
        storageRepository.add(chest.storage());
    }

    /**
     * Load the items stored into the chest
     */
    List<ChestEntry> loadItems(ChestInventory inventory) {
        return itemRepository
            .byChest(inventory.chest().storage())
            .stream()
            .map(entity -> new ChestEntry(inventory, entity, itemService.retrieve(entity.itemTemplateId(), entity.effects())))
            .collect(Collectors.toList())
        ;
    }

    /**
     * Move the content of the house chests to the bank of the seller, and unlock the chests
     * If the seller account does not exist anymore, the content is lost
     */
    private synchronized void empty(GameHouse house, int sellerAccountId) {
        final Collection<GameChest> chests = byHouse(house);

        if (chests.isEmpty()) {
            return;
        }

        final GameAccount seller = accountService.getByIds(new int[] {sellerAccountId}).get(sellerAccountId);
        final Bank bank = seller != null ? bankService.load(seller) : null;

        for (GameChest chest : chests) {
            empty(chest, bank);
        }

        if (bank != null) {
            bank.save();
        }
    }

    /**
     * Close the chest if it is used, move its content to the bank (if given), and unlock it
     */
    private void empty(GameChest chest, @Nullable Bank bank) {
        final ExplorationPlayer user = chest.user();

        if (user != null) {
            user.interactions().stop();
        }

        for (HouseChestItem item : itemRepository.byChest(chest.storage())) {
            final int quantity = item.quantity();

            if (bank != null && quantity > 0) {
                bank.add(itemService.retrieve(item.itemTemplateId(), item.effects()), quantity);
            }

            itemRepository.delete(item);
        }

        final HouseChestStorage storage = chest.storage();
        final long kamas = storage.kamas();

        if (bank != null && kamas > 0) {
            bank.addKamas(kamas);
        }

        storage.setKamas(0);
        storage.setLockCode("");
        save(chest);
        refresh(chest);
    }

    /**
     * Send the chest lock state to the players on its map
     */
    private void refresh(GameChest chest) {
        try {
            final ExplorationMap map = mapService.load(chest.position().map());

            map.send(new ChestLockState(chest));
        } catch (EntityNotFoundException e) {
            // The map is not available: nothing to refresh
        }
    }
}
