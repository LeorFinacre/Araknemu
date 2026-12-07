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

package fr.quatrevieux.araknemu.game.exploration.house;

import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import org.checkerframework.checker.index.qual.Positive;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.living.repository.account.HouseOwnerRepository;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.House;
import fr.quatrevieux.araknemu.data.world.repository.environment.HouseRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.account.AccountService;
import fr.quatrevieux.araknemu.game.account.GameAccount;
import fr.quatrevieux.araknemu.game.account.bank.Bank;
import fr.quatrevieux.araknemu.game.account.bank.BankService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.event.HouseSold;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.TeleportationTarget;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.listener.player.house.SendOwnedHouse;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildGeneralInformation;
import fr.quatrevieux.araknemu.network.game.out.house.HouseList;
import fr.quatrevieux.araknemu.network.game.out.house.HouseLockState;
import fr.quatrevieux.araknemu.network.game.out.house.HouseProperties;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handle houses : ownership, purchase, sale and lock
 */
public final class HouseService implements PreloadableService, EventsSubscriber {
    /**
     * Number of characters of the house lock code
     */
    public static final int LOCK_CODE_LENGTH = 8;

    /**
     * Code sent by the client when the player chooses to not use a code
     */
    public static final String NO_CODE = "-";

    /**
     * Pseudo displayed when the account of the owner cannot be found
     * The client displays "abandoned house" for this pseudo
     */
    public static final String UNKNOWN_OWNER = "?";

    /**
     * Item template of the hearth potion : teleport the player to its house
     */
    public static final int HEARTH_POTION = 2542;

    private final HouseRepository repository;
    private final HouseOwnerRepository ownerRepository;
    private final AccountService accountService;
    private final BankService bankService;
    private final ExplorationMapService mapService;
    private final GameConfiguration configuration;
    private final Dispatcher dispatcher;
    private final GuildService guildService;

    private final Map<Integer, GameHouse> houses = new ConcurrentHashMap<>();
    private final Map<Position, GameHouse> housesByDoor = new ConcurrentHashMap<>();
    private final Map<Integer, List<GameHouse>> housesByMap = new ConcurrentHashMap<>();
    private final Map<Integer, GameHouse> housesByIndoorMap = new ConcurrentHashMap<>();

    public HouseService(HouseRepository repository, HouseOwnerRepository ownerRepository, AccountService accountService, BankService bankService, ExplorationMapService mapService, GameConfiguration configuration, Dispatcher dispatcher, GuildService guildService) {
        this.repository = repository;
        this.ownerRepository = ownerRepository;
        this.accountService = accountService;
        this.bankService = bankService;
        this.mapService = mapService;
        this.configuration = configuration;
        this.dispatcher = dispatcher;
        this.guildService = guildService;
    }

    @Override
    public void init(Logger logger) {
        logger.info("Loading houses...");

        houses.clear();
        housesByDoor.clear();
        housesByMap.clear();
        housesByIndoorMap.clear();

        final Map<Integer, HouseOwner> owners = new HashMap<>();

        for (HouseOwner owner : ownerRepository.byServer(configuration.id())) {
            owners.put(owner.houseId(), owner);
        }

        final Map<Integer, GameAccount> accounts = accountService.getByIds(
            owners.values().stream().mapToInt(HouseOwner::accountId).distinct().toArray()
        );

        for (House entity : repository.all()) {
            final HouseOwner owner = owners.get(entity.id());
            final GameHouse house = new GameHouse(entity, owner, owner == null ? "" : pseudo(accounts.get(owner.accountId())));

            houses.put(house.id(), house);

            for (int map : house.indoorMaps()) {
                housesByIndoorMap.put(map, house);
            }

            for (Position door : house.doors()) {
                housesByDoor.put(door, house);

                final List<GameHouse> mapHouses = housesByMap.computeIfAbsent(door.map(), id -> new ArrayList<>());

                if (!mapHouses.contains(house)) {
                    mapHouses.add(house);
                }
            }
        }

        logger.info("{} houses loaded ({} owned)", houses.size(), owners.size());
    }

    @Override
    public String name() {
        return "house";
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    event.player().dispatcher().add(new SendOwnedHouse(event.player(), HouseService.this));
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
        };
    }

    /**
     * Get a house by its id
     *
     * @return The house, or null if not found
     */
    public @Nullable GameHouse get(int id) {
        return houses.get(id);
    }

    /**
     * Get the house of the door at the given position
     *
     * @param mapId The map of the door
     * @param cellId The cell of the door
     *
     * @return The house, or null if there is no house door at this position
     */
    public @Nullable GameHouse byDoor(@NonNegative int mapId, @NonNegative int cellId) {
        return housesByDoor.get(new Position(mapId, cellId));
    }

    /**
     * Get all houses which have a door on the given map
     */
    public Collection<GameHouse> byMap(int mapId) {
        return Collections.unmodifiableCollection(housesByMap.getOrDefault(mapId, Collections.emptyList()));
    }

    /**
     * Get the house which contains the given indoor map
     *
     * @return The house, or null if the map is not inside a house
     */
    public @Nullable GameHouse byIndoorMap(int mapId) {
        return housesByIndoorMap.get(mapId);
    }

    /**
     * Put a visitor out of the house of the owner
     * The owner and the visitor must be on the same map, inside the house
     *
     * @return true if the visitor is put out
     */
    public boolean kick(ExplorationPlayer owner, ExplorationPlayer visitor) {
        final ExplorationMap map = owner.map();

        if (map == null || owner == visitor || visitor.map() != map) {
            return false;
        }

        final GameHouse house = byIndoorMap(map.id());

        if (house == null || !house.ownedBy(owner.account().id())) {
            return false;
        }

        if (!exit(visitor, house)) {
            return false;
        }

        visitor.send(new Information(18, owner.player().name()));

        return true;
    }

    /**
     * Teleport the player in its house, using a hearth potion
     *
     * @return true if the player is teleported
     */
    public boolean hearth(ExplorationPlayer player) {
        final GameHouse house = byAccount(player.account().id());

        if (house == null) {
            player.send(new fr.quatrevieux.araknemu.network.game.out.info.Error(61));
            return false;
        }

        return enter(player, house);
    }

    /**
     * Teleport the player outside the house, next to its first door
     *
     * @return false if the door map cannot be loaded
     */
    public boolean exit(ExplorationPlayer player, GameHouse house) {
        final Position[] doors = house.doors();

        if (doors.length == 0) {
            return false;
        }

        final Position door = doors[0];
        final ExplorationMap map;

        try {
            map = mapService.load(door.map());
        } catch (EntityNotFoundException e) {
            return false;
        }

        if (door.cell() >= map.size()) {
            return false;
        }

        final ExplorationMapCell doorCell = map.get(door.cell());
        int target = door.cell();
        int targetDistance = Integer.MAX_VALUE;

        // The door cell is not walkable : use the nearest free cell
        for (int cell = 0; cell < map.size(); ++cell) {
            final ExplorationMapCell candidate = map.get(cell);
            final int distance = doorCell.coordinate().distance(candidate);

            if (distance > 0 && distance < targetDistance && candidate.free()) {
                target = cell;
                targetDistance = distance;
            }
        }

        new TeleportationTarget(map, target).apply(player);

        return true;
    }

    /**
     * Get the house owned by the given account
     *
     * @return The house, or null if the account has no house
     */
    public @Nullable GameHouse byAccount(int accountId) {
        for (GameHouse house : houses.values()) {
            if (house.ownedBy(accountId)) {
                return house;
            }
        }

        return null;
    }

    /**
     * Get all the houses owned by the given account
     */
    public List<GameHouse> allByAccount(int accountId) {
        final List<GameHouse> owned = new ArrayList<>();

        for (GameHouse house : houses.values()) {
            if (house.ownedBy(accountId)) {
                owned.add(house);
            }
        }

        return owned;
    }

    /**
     * Maximum number of houses owned by an account
     *
     * @see GameConfiguration.EconomyConfiguration#maxHousesPerAccount()
     */
    public @Positive int maxHousesPerAccount() {
        return configuration.economy().maxHousesPerAccount();
    }

    /**
     * Get all the houses shared with the given guild
     */
    public List<GameHouse> byGuild(int guildId) {
        final List<GameHouse> shared = new ArrayList<>();

        for (GameHouse house : houses.values()) {
            if (guildId > 0 && house.guildId() == guildId) {
                shared.add(house);
            }
        }

        return shared;
    }

    /**
     * Get the guild which shares the house
     *
     * @return The guild, or null if the house is not shared
     */
    public @Nullable GameGuild guild(GameHouse house) {
        final int guildId = house.guildId();

        return guildId > 0 ? guildService.get(guildId) : null;
    }

    /**
     * Check if the player can rest in a house shared with its guild
     */
    public boolean guildRestPlace(GamePlayer player, int mapId) {
        final GameGuildMember member = player.guildMember();

        if (member == null) {
            return false;
        }

        for (GameHouse house : byGuild(member.guild().id())) {
            if (house.hasGuildRight(GuildHouseRight.RESPAWN) && house.indoor(mapId)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Buy a house
     *
     * The kamas are removed from the buyer, and credited on the bank of the previous owner (if any).
     * The house state is sent to players on the maps of its doors.
     *
     * @param house The house to buy
     * @param buyer The buyer
     * @param price The price accepted by the buyer
     *
     * @return The purchase result. The house is bought only on {@link PurchaseResult#SUCCESS}
     */
    public synchronized PurchaseResult buy(GameHouse house, GamePlayer buyer, long price) {
        final GameAccount account = buyer.account();

        if (allByAccount(account.id()).size() >= maxHousesPerAccount()) {
            return PurchaseResult.HOUSE_LIMIT_REACHED;
        }

        final long currentPrice = house.price();

        if (currentPrice <= 0 || currentPrice != price) {
            return PurchaseResult.WRONG_PRICE;
        }

        if (buyer.inventory().kamas() < currentPrice) {
            return PurchaseResult.NOT_ENOUGH_KAMAS;
        }

        final HouseOwner previous = house.owner();
        final HouseOwner owner = new HouseOwner(house.id(), configuration.id(), account.id(), 0, "", 0, 0);

        buyer.inventory().removeKamas(currentPrice);
        ownerRepository.add(owner);
        house.setOwner(owner, account.pseudo());

        if (previous != null) {
            paySeller(house, previous.accountId(), currentPrice);
            dispatcher.dispatch(new HouseSold(house, previous.accountId()));
        }

        buyer.send(HouseList.owned(house));
        refresh(house);

        return PurchaseResult.SUCCESS;
    }

    /**
     * Put the house on sale, or remove it from sale
     *
     * @param house The house
     * @param seller The player who sells the house. Must be the owner.
     * @param price The sale price. 0 to remove the house from sale.
     *
     * @return true on success, or false if the player is not the owner
     */
    public synchronized boolean sell(GameHouse house, GamePlayer seller, @NonNegative long price) {
        final HouseOwner owner = house.owner();

        if (owner == null || owner.accountId() != seller.account().id()) {
            return false;
        }

        owner.setSalePrice(price);
        ownerRepository.add(owner);

        seller.send(HouseList.owned(house));
        refresh(house);

        return true;
    }

    /**
     * Lock the house with a code, or remove the lock
     *
     * @param house The house
     * @param player The player who locks the house. Must be the owner.
     * @param code The new code. Use {@link HouseService#NO_CODE} to remove the lock.
     *
     * @return true on success, or false if the player is not the owner, or if the code is invalid
     */
    public synchronized boolean lock(GameHouse house, GamePlayer player, String code) {
        final HouseOwner owner = house.owner();

        if (owner == null || owner.accountId() != player.account().id() || code.isEmpty() || code.length() > LOCK_CODE_LENGTH) {
            return false;
        }

        owner.setLockCode(NO_CODE.equals(code) ? "" : code);
        ownerRepository.add(owner);

        player.send(HouseList.owned(house));
        refresh(house);

        return true;
    }

    /**
     * Teleport the player inside the house
     *
     * @return false if the entrance map cannot be loaded
     */
    public boolean enter(ExplorationPlayer player, GameHouse house) {
        final Position entrance = house.entrance();
        final ExplorationMap map;

        try {
            map = mapService.load(entrance.map());
        } catch (EntityNotFoundException e) {
            return false;
        }

        new TeleportationTarget(map, entrance.cell()).apply(player);

        return true;
    }

    /**
     * Save the owner of the house, and send the house state to players on the maps of its doors
     */
    void saveOwner(GameHouse house, HouseOwner owner) {
        ownerRepository.add(owner);
        refresh(house);
    }

    /**
     * Get the packets to send to a player who joins the given map
     *
     * When the owner enters its house, the guild information are also sent, so the client
     * displays the guild house configuration on the house menu
     *
     * @param mapId The map
     * @param viewer The player who joins the map. Used to know if the guild emblem must be displayed.
     */
    public Collection<Object> packets(int mapId, @Nullable GamePlayer viewer) {
        final Collection<Object> packets = new ArrayList<>();

        for (GameHouse house : byMap(mapId)) {
            packets.add(new HouseProperties(house, displayedGuild(house, viewer)));
            packets.add(new HouseLockState(house));
        }

        if (viewer != null) {
            final GameHouse indoor = byIndoorMap(mapId);
            final GameGuildMember member = viewer.guildMember();

            if (indoor != null && member != null && indoor.ownedBy(viewer.account().id())) {
                packets.add(new GuildGeneralInformation(member.guild()));
            }
        }

        return packets;
    }

    /**
     * Get the packets to send to a player who joins the given map, without guild emblems
     */
    public Collection<Object> packets(int mapId) {
        return packets(mapId, null);
    }

    /**
     * Get the guild to display on the door of the house for the given player
     *
     * @return The guild, or null if no guild must be displayed
     */
    public @Nullable GameGuild displayedGuild(GameHouse house, @Nullable GamePlayer viewer) {
        final GameGuild guild = guild(house);

        if (guild == null) {
            return null;
        }

        final boolean member = viewer != null && house.sharedWith(viewer.guildMember());

        return house.hasGuildRight(member ? GuildHouseRight.DOORSIGN_GUILD : GuildHouseRight.DOORSIGN_OTHERS) ? guild : null;
    }

    /**
     * Send the house state to players on the maps of its doors
     */
    private void refresh(GameHouse house) {
        final Set<Integer> maps = new LinkedHashSet<>();

        for (Position door : house.doors()) {
            if (!maps.add(door.map())) {
                continue;
            }

            final ExplorationMap map;

            try {
                map = mapService.load(door.map());
            } catch (EntityNotFoundException e) {
                continue;
            }

            for (ExplorationCreature creature : map.creatures()) {
                if (creature instanceof ExplorationPlayer) {
                    final ExplorationPlayer viewer = (ExplorationPlayer) creature;

                    viewer.send(new HouseProperties(house, displayedGuild(house, viewer.player())));
                }
            }

            map.send(new HouseLockState(house));
        }
    }

    /**
     * Credit the price on the bank of the previous owner, and notify him if he is online
     */
    private void paySeller(GameHouse house, int accountId, @NonNegative long price) {
        final GameAccount seller = accountService.getByIds(new int[] {accountId}).get(accountId);

        if (seller == null) {
            return;
        }

        if (price > 0) {
            final Bank bank = bankService.load(seller);

            bank.addKamas(price);
            bank.save();
        }

        seller.session().ifPresent(session -> session.send(HouseList.removed(house)));
    }

    private static String pseudo(@Nullable GameAccount account) {
        return account != null ? account.pseudo() : UNKNOWN_OWNER;
    }

    /**
     * Result of a house purchase
     */
    public static enum PurchaseResult {
        SUCCESS,
        /**
         * The buyer already owns the maximum number of houses
         */
        HOUSE_LIMIT_REACHED,
        /**
         * The house is not for sale, or its price has changed
         */
        WRONG_PRICE,
        /**
         * The buyer has not enough kamas
         */
        NOT_ENOUGH_KAMAS,
    }
}
