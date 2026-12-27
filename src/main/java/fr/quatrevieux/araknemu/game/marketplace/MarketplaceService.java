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

package fr.quatrevieux.araknemu.game.marketplace;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.marketplace.MarketplaceItem;
import fr.quatrevieux.araknemu.data.living.repository.marketplace.MarketplaceItemRepository;
import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.NpcTemplate;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.MarketplaceRepository;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.account.AccountService;
import fr.quatrevieux.araknemu.game.account.GameAccount;
import fr.quatrevieux.araknemu.game.account.bank.Bank;
import fr.quatrevieux.araknemu.game.account.bank.BankService;
import fr.quatrevieux.araknemu.game.activity.ActivityService;
import fr.quatrevieux.araknemu.game.activity.SimpleTask;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.Exchange;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.marketplace.MarketplaceBuyDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.marketplace.MarketplaceSellDialog;
import fr.quatrevieux.araknemu.game.exploration.npc.ExchangeProvider;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.marketplace.event.MarketplaceItemAdded;
import fr.quatrevieux.araknemu.game.marketplace.event.MarketplaceItemBought;
import fr.quatrevieux.araknemu.game.marketplace.event.MarketplaceItemTakenBack;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.info.MarketplaceMessage;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handle the marketplaces ("hotels de vente")
 *
 * The price of a sold item is credited on the bank of the seller account,
 * and an unsold item is moved to the bank of the seller account when the sell duration is reached
 * The seller is notified at the next connection if he was not in game
 */
public final class MarketplaceService implements PreloadableService, EventsSubscriber {
    private final MarketplaceRepository marketplaceRepository;
    private final MarketplaceItemRepository itemRepository;
    private final Transformer<List<ItemTemplateEffectEntry>> effectsTransformer;
    private final ItemService itemService;
    private final AccountService accountService;
    private final BankService bankService;
    private final PlayerService playerService;
    private final ActivityService activityService;
    private final int serverId;

    private final Map<Integer, GameMarketplace> marketplaces = new ConcurrentHashMap<>();
    private final Map<Integer, List<MarketplaceItem>> notifications = new ConcurrentHashMap<>();
    private final Map<Integer, Sales> sales = new ConcurrentHashMap<>();
    private volatile boolean loaded = false;

    public MarketplaceService(MarketplaceRepository marketplaceRepository, MarketplaceItemRepository itemRepository, Transformer<List<ItemTemplateEffectEntry>> effectsTransformer, ItemService itemService, AccountService accountService, BankService bankService, PlayerService playerService, ActivityService activityService, int serverId) {
        this.marketplaceRepository = marketplaceRepository;
        this.itemRepository = itemRepository;
        this.effectsTransformer = effectsTransformer;
        this.itemService = itemService;
        this.accountService = accountService;
        this.bankService = bankService;
        this.playerService = playerService;
        this.activityService = activityService;
        this.serverId = serverId;
    }

    @Override
    public void preload(Logger logger) {
        logger.info("Loading marketplaces...");
        load();
        logger.info("{} marketplaces loaded", marketplaces.size());

        activityService.periodic(
            new SimpleTask(log -> expire(Instant.now()))
                .setDelay(Duration.ofMinutes(10))
                .setName("Marketplace expiration")
        );
    }

    @Override
    public String name() {
        return "marketplace";
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    notifySeller(event.player());
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
        };
    }

    /**
     * Get all the marketplaces
     */
    public Collection<GameMarketplace> all() {
        load();

        return marketplaces.values();
    }

    /**
     * Get the marketplace held by the npc template
     *
     * @return The marketplace, or null if the npc do not hold a marketplace
     */
    public @Nullable GameMarketplace get(int npcTemplateId) {
        load();

        return marketplaces.get(npcTemplateId);
    }

    /**
     * Get the exchange provider for the given exchange type (HDV_SELL or HDV_BUY)
     */
    public ExchangeProvider provider(ExchangeType type) {
        return new Provider(type);
    }

    /**
     * Put an item of the inventory on sale
     *
     * @param marketplace The marketplace
     * @param seller The seller
     * @param itemEntryId The inventory entry id of the item
     * @param lotIndex The lot size index, starting at 1
     * @param price The price of the lot
     *
     * @return The created listing
     *
     * @throws MarketplaceException When the item cannot be put on sale
     */
    public MarketplaceListing sell(GameMarketplace marketplace, ExplorationPlayer seller, int itemEntryId, int lotIndex, long price) {
        final int quantity = GameMarketplace.lotSize(lotIndex);

        if (quantity <= 0 || price <= 0) {
            throw new MarketplaceException(MarketplaceException.Reason.INVALID);
        }

        final InventoryEntry entry;

        try {
            entry = seller.inventory().get(itemEntryId);
        } catch (InventoryException e) {
            throw new MarketplaceException(MarketplaceException.Reason.INVALID);
        }

        if (!entry.isDefaultPosition() || entry.quantity() < quantity) {
            throw new MarketplaceException(MarketplaceException.Reason.INVALID);
        }

        if (!marketplace.accepts(entry.item())) {
            throw new MarketplaceException(MarketplaceException.Reason.BAD_ITEM);
        }

        final int accountId = seller.account().id();

        if (!marketplace.canSell(accountId)) {
            throw new MarketplaceException(MarketplaceException.Reason.TOO_MANY_ITEMS);
        }

        final long tax = marketplace.tax(price, marketplace.taxRate(seller));

        if (tax > seller.inventory().kamas()) {
            throw new MarketplaceException(MarketplaceException.Reason.CANNOT_PAY_TAX);
        }

        if (tax > 0) {
            seller.inventory().removeKamas(tax);
        }

        final Item item = entry.item();

        entry.remove(quantity);

        final MarketplaceListing listing = marketplace.add(accountId, item, quantity, price, Instant.now());

        seller.dispatch(new MarketplaceItemAdded(marketplace, listing, tax));

        return listing;
    }

    /**
     * Take back an item put on sale by the player account
     * The item is moved to the inventory, and the tax is not refunded
     *
     * @param marketplace The marketplace
     * @param player The seller
     * @param listingId The listing id
     *
     * @return The removed listing
     *
     * @throws MarketplaceException When the listing is not found
     */
    public MarketplaceListing takeBack(GameMarketplace marketplace, ExplorationPlayer player, int listingId) {
        final MarketplaceListing listing = marketplace.listing(player.account().id(), listingId);

        if (listing == null || !marketplace.remove(listing)) {
            throw new MarketplaceException(MarketplaceException.Reason.INVALID);
        }

        itemRepository.delete(listing.entity());
        player.inventory().add(listing.item(), listing.quantity());
        player.dispatch(new MarketplaceItemTakenBack(marketplace, listing));

        return listing;
    }

    /**
     * Buy the cheapest lot of a line
     *
     * @param marketplace The marketplace
     * @param buyer The buyer
     * @param lineId The line id
     * @param lotIndex The lot size index, starting at 1
     * @param price The price expected by the buyer
     *
     * @return The bought listing
     *
     * @throws MarketplaceException When the lot cannot be bought
     */
    public MarketplaceListing buy(GameMarketplace marketplace, ExplorationPlayer buyer, int lineId, int lotIndex, long price) {
        final int quantity = GameMarketplace.lotSize(lotIndex);

        if (quantity <= 0) {
            throw new MarketplaceException(MarketplaceException.Reason.INVALID);
        }

        final MarketplaceListing listing;

        synchronized (marketplace) {
            final MarketplaceListing cheapest = marketplace.cheapest(lineId, quantity);

            if (cheapest == null || cheapest.price() != price) {
                throw new MarketplaceException(MarketplaceException.Reason.UNAVAILABLE);
            }

            if (buyer.inventory().kamas() < cheapest.price()) {
                throw new MarketplaceException(MarketplaceException.Reason.NOT_ENOUGH_KAMAS);
            }

            if (!marketplace.remove(cheapest)) {
                throw new MarketplaceException(MarketplaceException.Reason.UNAVAILABLE);
            }

            listing = cheapest;
        }

        buyer.inventory().removeKamas(listing.price());
        buyer.inventory().add(listing.item(), listing.quantity());

        sales.computeIfAbsent(listing.templateId(), templateId -> new Sales()).add(listing.price() / listing.quantity());

        paySeller(listing);
        buyer.dispatch(new MarketplaceItemBought(marketplace, listing));

        return listing;
    }

    /**
     * Get the average unit price of an item template
     * The price is computed from the sales since the server start, or from the items on sale if there is no sale
     *
     * @return The price, or 0 if unknown
     */
    public @NonNegative long averagePrice(int templateId) {
        final Sales total = sales.get(templateId);

        if (total != null) {
            return total.average();
        }

        long sum = 0;
        long count = 0;

        for (GameMarketplace marketplace : marketplaces.values()) {
            for (MarketplaceListing listing : marketplace.all()) {
                if (listing.templateId() == templateId) {
                    sum += listing.price() / listing.quantity();
                    ++count;
                }
            }
        }

        return count > 0 ? Math.max(sum / count, 0) : 0;
    }

    /**
     * Move the unsold items to the bank of their seller
     *
     * @param now The current time
     */
    public void expire(Instant now) {
        for (GameMarketplace marketplace : marketplaces.values()) {
            for (MarketplaceListing listing : marketplace.expired(now)) {
                if (!marketplace.remove(listing)) {
                    continue;
                }

                // Unsold items of the bot are destroyed
                if (listing.accountId() == MarketplaceBot.ACCOUNT_ID) {
                    itemRepository.delete(listing.entity());
                    continue;
                }

                final Bank bank = bank(listing.accountId());

                if (bank != null) {
                    bank.add(listing.item(), listing.quantity(), -1);
                }

                final GamePlayer seller = onlinePlayer(listing.accountId());

                if (seller != null) {
                    itemRepository.delete(listing.entity());
                    seller.send(MarketplaceMessage.itemExpired());
                } else {
                    deferNotification(listing.entity(), MarketplaceItem.State.EXPIRED);
                }
            }
        }
    }

    /**
     * Load the marketplaces and the items on sale
     */
    private synchronized void load() {
        if (loaded) {
            return;
        }

        for (Marketplace marketplace : marketplaceRepository.all()) {
            marketplaces.put(marketplace.npcTemplateId(), new GameMarketplace(marketplace, serverId, itemRepository, effectsTransformer));
        }

        for (MarketplaceItem item : itemRepository.byServer(serverId)) {
            if (item.state() != MarketplaceItem.State.ON_SALE) {
                notifications.computeIfAbsent(item.accountId(), id -> new ArrayList<>()).add(item);
                continue;
            }

            final GameMarketplace marketplace = marketplaces.get(item.marketplaceId());

            if (marketplace != null) {
                marketplace.load(item, itemService.retrieve(item.itemTemplateId(), item.effects()));
            }
        }

        loaded = true;
    }

    /**
     * Credit the price of a sold item on the bank of the seller, and notify him
     */
    private void paySeller(MarketplaceListing listing) {
        // The kamas of the sales of the bot are destroyed
        if (listing.accountId() == MarketplaceBot.ACCOUNT_ID) {
            itemRepository.delete(listing.entity());
            return;
        }

        final Bank bank = bank(listing.accountId());

        if (bank != null) {
            bank.addKamas(listing.price());
            bank.save();
        }

        final GamePlayer seller = onlinePlayer(listing.accountId());

        if (seller != null) {
            itemRepository.delete(listing.entity());
            seller.send(MarketplaceMessage.itemSold(listing.price(), listing.templateId(), listing.quantity()));
        } else {
            deferNotification(listing.entity(), MarketplaceItem.State.SOLD);
        }
    }

    /**
     * Keep the item until the next connection of the seller, to notify him
     */
    private void deferNotification(MarketplaceItem item, MarketplaceItem.State state) {
        item.setState(state);
        itemRepository.update(item);
        notifications.computeIfAbsent(item.accountId(), id -> new ArrayList<>()).add(item);
    }

    /**
     * Send the sales and the expirations which occurred while the player was not in game
     */
    private void notifySeller(GamePlayer player) {
        final Collection<MarketplaceItem> items = notifications.remove(player.account().id());

        if (items == null) {
            return;
        }

        for (MarketplaceItem item : items) {
            if (item.state() == MarketplaceItem.State.SOLD) {
                player.send(MarketplaceMessage.itemSoldOffline(item.price(), item.itemTemplateId(), item.quantity()));
            } else {
                player.send(MarketplaceMessage.itemExpired());
            }

            itemRepository.delete(item);
        }
    }

    private @Nullable GamePlayer onlinePlayer(int accountId) {
        return playerService.filter(player -> player.account().id() == accountId).findFirst().orElse(null);
    }

    private @Nullable Bank bank(int accountId) {
        final GameAccount account = accountService.getByIds(new int[] {accountId}).get(accountId);

        return account != null ? bankService.load(account) : null;
    }

    /**
     * Sum of the unit prices of the sales of an item template
     */
    private static final class Sales {
        private long sum = 0;
        private long count = 0;

        public synchronized void add(long unitPrice) {
            sum += unitPrice;
            ++count;
        }

        public synchronized @NonNegative long average() {
            return count > 0 ? Math.max(sum / count, 0) : 0;
        }
    }

    private final class Provider implements ExchangeProvider {
        private final ExchangeType type;

        private Provider(ExchangeType type) {
            this.type = type;
        }

        @Override
        public Optional<ExchangeProvider.Factory> load(NpcTemplate template) {
            final GameMarketplace marketplace = get(template.id());

            if (marketplace == null) {
                return Optional.empty();
            }

            return Optional.of(new ExchangeProvider.Factory() {
                @Override
                public Exchange create(ExplorationPlayer initiator, GameNpc npc) {
                    return () -> type == ExchangeType.HDV_SELL
                        ? new MarketplaceSellDialog(initiator, npc, marketplace, MarketplaceService.this)
                        : new MarketplaceBuyDialog(initiator, npc, marketplace, MarketplaceService.this)
                    ;
                }

                @Override
                public ExchangeType type() {
                    return type;
                }
            });
        }
    }
}
