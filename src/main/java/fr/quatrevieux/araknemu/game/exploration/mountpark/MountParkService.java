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

package fr.quatrevieux.araknemu.game.exploration.mountpark;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner;
import fr.quatrevieux.araknemu.data.living.repository.guild.MountParkOwnerRepository;
import fr.quatrevieux.araknemu.data.world.entity.environment.MountPark;
import fr.quatrevieux.araknemu.data.world.repository.environment.MountParkRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.account.AccountService;
import fr.quatrevieux.araknemu.game.account.GameAccount;
import fr.quatrevieux.araknemu.game.account.bank.Bank;
import fr.quatrevieux.araknemu.game.account.bank.BankService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.TeleportationTarget;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.guild.event.GuildDeleted;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.mountpark.MountParkProperties;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.util.Arrays;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Handle mount parks : ownership, purchase and sale
 * A park can only be bought by the leader of a guild
 */
public final class MountParkService implements PreloadableService, EventsSubscriber {
    /**
     * Number of guild levels required for each owned park
     * A guild can own one park at level 10, two at level 20...
     */
    public static final int GUILD_LEVELS_PER_PARK = 10;

    /**
     * Item template id of the guild mount park potion
     */
    public static final int GUILD_PARK_POTION = 9035;

    private final MountParkRepository repository;
    private final MountParkOwnerRepository ownerRepository;
    private final GuildService guildService;
    private final AccountService accountService;
    private final BankService bankService;
    private final ExplorationMapService mapService;
    private final GameConfiguration configuration;

    private final Map<Integer, GameMountPark> parks = new ConcurrentHashMap<>();

    public MountParkService(MountParkRepository repository, MountParkOwnerRepository ownerRepository, GuildService guildService, AccountService accountService, BankService bankService, ExplorationMapService mapService, GameConfiguration configuration) {
        this.repository = repository;
        this.ownerRepository = ownerRepository;
        this.guildService = guildService;
        this.accountService = accountService;
        this.bankService = bankService;
        this.mapService = mapService;
        this.configuration = configuration;
    }

    @Override
    public void init(Logger logger) {
        logger.info("Loading mount parks...");

        parks.clear();

        for (MountPark entity : repository.all()) {
            parks.put(entity.mapId(), new GameMountPark(entity, null, null));
        }

        int owned = 0;

        for (MountParkOwner owner : ownerRepository.byServer(configuration.id())) {
            final GameMountPark park = parks.get(owner.mapId());
            final GameGuild guild = guildService.get(owner.guildId());

            if (park == null || guild == null) {
                logger.warn("The mount park {} or its guild {} is not found : remove the owner", owner.mapId(), owner.guildId());
                ownerRepository.delete(owner);
                continue;
            }

            park.setOwner(owner, guild);
            ++owned;
        }

        logger.info("{} mount parks loaded ({} owned)", parks.size(), owned);
    }

    @Override
    public String name() {
        return "mount_park";
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<GuildDeleted>() {
                @Override
                public void on(GuildDeleted event) {
                    removeGuildParks(event.guild());
                }

                @Override
                public Class<GuildDeleted> event() {
                    return GuildDeleted.class;
                }
            },
        };
    }

    /**
     * Get the mount park of the given map
     *
     * @return The park, or null if there is no park on the map
     */
    public @Nullable GameMountPark get(int mapId) {
        return parks.get(mapId);
    }

    /**
     * Ensure the target cell is walkable, and not inside the mount park of the target map
     * Used when the cell is not explicitly chosen, to avoid landing inside a park (ex: admin teleportation keeping the current cell)
     * If the map has no park, or no cell outside the park is walkable, this method works like {@link TeleportationTarget#ensureCellWalkable()}
     */
    public TeleportationTarget outsidePark(TeleportationTarget target) {
        final GameMountPark park = get(target.map().id());

        if (park == null || park.cells().length == 0) {
            return target.ensureCellWalkable();
        }

        final Set<Integer> parkCells = parkCells(target.map().id());

        return target.ensureCellWalkable(cell -> !parkCells.contains(cell));
    }

    /**
     * Get the cells inside the mount park of the map
     * Used to avoid spawning monsters inside a park (ex: the militiamen of the cities)
     *
     * @param mapId The map id
     *
     * @return The cells of the park, or an empty set if the map has no park
     */
    public Set<Integer> parkCells(int mapId) {
        final GameMountPark park = get(mapId);

        if (park == null) {
            return Collections.emptySet();
        }

        return Arrays.stream(park.cells()).boxed().collect(Collectors.toSet());
    }

    /**
     * Count the parks owned by the given guild
     */
    public int countByGuild(GameGuild guild) {
        return (int) parks.values().stream().filter(park -> park.ownedBy(guild.id())).count();
    }

    /**
     * Get the parks owned by the given guild
     */
    public Collection<GameMountPark> byGuild(GameGuild guild) {
        return parks.values().stream().filter(park -> park.ownedBy(guild.id())).collect(Collectors.toList());
    }

    /**
     * Get the maximum number of parks the guild can own
     */
    public static int maxParks(GameGuild guild) {
        return guild.level() / GUILD_LEVELS_PER_PARK;
    }

    /**
     * Check if the guild is old enough to buy a park
     * The minimal age is configured by guild.mountPark.minAge, and 0 disables the check
     */
    public boolean oldEnough(GameGuild guild) {
        final Duration minAge = configuration.guild().mountParkMinAge();

        return minAge.isZero() || !guild.creationDate().plus(minAge).isAfter(Instant.now());
    }

    /**
     * Check if the player can buy the park, without checking its kamas
     *
     * @return {@link PurchaseResult#SUCCESS} if the park can be bought, or the reason why it cannot
     */
    public PurchaseResult checkPurchase(GameMountPark park, GamePlayer buyer) {
        if (park.isPublic()) {
            return PurchaseResult.PUBLIC;
        }

        final GameGuildMember member = buyer.guildMember();

        if (member == null) {
            return PurchaseResult.NO_GUILD;
        }

        if (!member.isBoss()) {
            return PurchaseResult.NOT_LEADER;
        }

        if (!park.forSale() || park.ownedBy(member.guild().id())) {
            return PurchaseResult.NOT_FOR_SALE;
        }

        if (countByGuild(member.guild()) >= maxParks(member.guild())) {
            return PurchaseResult.LIMIT_REACHED;
        }

        if (!oldEnough(member.guild())) {
            return PurchaseResult.GUILD_TOO_YOUNG;
        }

        return PurchaseResult.SUCCESS;
    }

    /**
     * Buy a park for the guild of the buyer
     *
     * The kamas are removed from the buyer, and credited on the bank of the previous seller (if any).
     * The park state is sent to players on the map.
     *
     * @param park The park to buy
     * @param buyer The buyer. Must be the leader of its guild.
     * @param price The price accepted by the buyer
     *
     * @return The purchase result. The park is bought only on {@link PurchaseResult#SUCCESS}
     */
    public synchronized PurchaseResult buy(GameMountPark park, GamePlayer buyer, long price) {
        final PurchaseResult result = checkPurchase(park, buyer);
        final GameGuildMember member = buyer.guildMember();

        if (result != PurchaseResult.SUCCESS || member == null) {
            return result;
        }

        final long currentPrice = park.price();

        if (currentPrice <= 0 || currentPrice != price) {
            return PurchaseResult.NOT_FOR_SALE;
        }

        if (buyer.inventory().kamas() < currentPrice) {
            return PurchaseResult.NOT_ENOUGH_KAMAS;
        }

        final MountParkOwner previous = park.owner();
        final MountParkOwner owner = new MountParkOwner(park.mapId(), configuration.id(), member.guild().id(), buyer.account().id(), 0);

        buyer.inventory().removeKamas(currentPrice);
        ownerRepository.add(owner);
        park.setOwner(owner, member.guild());

        if (previous != null) {
            paySeller(previous.accountId(), currentPrice);
        }

        refresh(park);

        return PurchaseResult.SUCCESS;
    }

    /**
     * Check if the player can sell the park
     *
     * @return {@link SaleResult#SUCCESS} if the park can be sold, or the reason why it cannot
     */
    public SaleResult checkSale(GameMountPark park, GamePlayer seller) {
        if (park.isPublic()) {
            return SaleResult.PUBLIC;
        }

        final GameGuildMember member = seller.guildMember();

        if (member == null || !member.isBoss() || !park.ownedBy(member.guild().id())) {
            return SaleResult.NOT_OWNER;
        }

        return SaleResult.SUCCESS;
    }

    /**
     * Put the park on sale, or remove it from sale
     * The kamas of the sale will be credited on the bank of the seller account
     *
     * @param park The park
     * @param seller The seller. Must be the leader of the owner guild.
     * @param price The sale price. 0 to remove the park from sale.
     *
     * @return The sale result. The price is changed only on {@link SaleResult#SUCCESS}
     */
    public synchronized SaleResult sell(GameMountPark park, GamePlayer seller, @NonNegative long price) {
        final SaleResult result = checkSale(park, seller);
        final MountParkOwner owner = park.owner();

        if (result != SaleResult.SUCCESS || owner == null) {
            return result;
        }

        owner.setSalePrice(price);
        owner.setAccountId(seller.account().id());
        ownerRepository.add(owner);

        refresh(park);

        return SaleResult.SUCCESS;
    }

    /**
     * Teleport the player to a park owned by its guild, using a guild park potion
     * The potion is consumed only if the player is teleported
     *
     * @param player The player to teleport
     * @param mapId The map of the park
     *
     * @return true if the player is teleported
     */
    public boolean teleportToGuildPark(ExplorationPlayer player, int mapId) {
        final GameGuildMember member = player.player().guildMember();

        if (member == null) {
            player.send(new Error(135));
            return false;
        }

        final GameMountPark park = parks.get(mapId);

        if (park == null || !park.ownedBy(member.guild().id())) {
            player.send(new Error(100));
            return false;
        }

        // Already on the park map : the potion is not consumed
        if (player.position().map() == mapId) {
            return false;
        }

        final InventoryEntry potion = player.inventory().stream()
            .filter(entry -> entry.templateId() == GUILD_PARK_POTION)
            .findFirst()
            .orElse(null)
        ;

        if (potion == null) {
            player.send(new Error(159));
            return false;
        }

        final ExplorationMap map;

        try {
            map = mapService.load(park.mapId());
        } catch (EntityNotFoundException e) {
            return false;
        }

        new TeleportationTarget(map, park.mountCell()).ensureCellWalkable().apply(player);
        potion.remove(1);

        return true;
    }

    /**
     * Get the packet to send to a player who joins the given map
     *
     * @return The park properties packet, or null if there is no park on the map
     */
    public @Nullable Object packet(int mapId) {
        final GameMountPark park = parks.get(mapId);

        return park != null ? new MountParkProperties(park) : null;
    }

    /**
     * The guild is deleted : its parks have no more owner
     */
    private synchronized void removeGuildParks(GameGuild guild) {
        for (GameMountPark park : parks.values()) {
            final MountParkOwner owner = park.owner();

            if (owner == null || owner.guildId() != guild.id()) {
                continue;
            }

            ownerRepository.delete(owner);
            park.setOwner(null, null);
            refresh(park);
        }
    }

    /**
     * Send the park state to players on its map
     */
    private void refresh(GameMountPark park) {
        try {
            mapService.load(park.mapId()).send(new MountParkProperties(park));
        } catch (EntityNotFoundException e) {
            // The map does not exist : nobody to notify
        }
    }

    /**
     * Credit the price on the bank of the seller account
     */
    private void paySeller(int accountId, @NonNegative long price) {
        if (price <= 0) {
            return;
        }

        final GameAccount seller = accountService.getByIds(new int[] {accountId}).get(accountId);

        if (seller == null) {
            return;
        }

        final Bank bank = bankService.load(seller);

        bank.addKamas(price);
        bank.save();
    }

    /**
     * Result of a park purchase
     */
    public static enum PurchaseResult {
        SUCCESS,
        /**
         * Public parks cannot be bought
         */
        PUBLIC,
        /**
         * The buyer has no guild
         */
        NO_GUILD,
        /**
         * Only the guild leader can buy a park
         */
        NOT_LEADER,
        /**
         * The park is not for sale, its price has changed, or it is already owned by the guild
         */
        NOT_FOR_SALE,
        /**
         * The guild already owns the maximum number of parks
         */
        LIMIT_REACHED,
        /**
         * The guild is not old enough to buy a park (see guild.mountPark.minAge)
         */
        GUILD_TOO_YOUNG,
        /**
         * The buyer has not enough kamas
         */
        NOT_ENOUGH_KAMAS,
    }

    /**
     * Result of a park sale
     */
    public static enum SaleResult {
        SUCCESS,
        /**
         * Public parks cannot be sold
         */
        PUBLIC,
        /**
         * The seller is not the leader of the owner guild
         */
        NOT_OWNER,
    }
}
