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

package fr.quatrevieux.araknemu.game.guild.taxcollector;

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollectorItem;
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.activity.ActivityService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildBoost;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.GuildRight;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.guild.event.GuildDeleted;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffect;
import fr.quatrevieux.araknemu.game.player.inventory.PlayerInventory;
import fr.quatrevieux.araknemu.util.Asserter;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Handle guild tax collectors
 */
public final class TaxCollectorService implements PreloadableService, EventsSubscriber {
    /**
     * Number of first names available on client lang file
     */
    public static final int FIRST_NAMES_COUNT = 39;

    /**
     * Number of last names available on client lang file
     */
    public static final int LAST_NAMES_COUNT = 71;

    /**
     * Base cost, in kamas, for hiring a tax collector
     */
    public static final int BASE_HIRE_COST = 1000;

    /**
     * Additional cost, in kamas, for hiring a tax collector per guild level
     */
    public static final int HIRE_COST_PER_LEVEL = 10;

    private final TaxCollectorRepository repository;
    private final TaxCollectorItemRepository itemRepository;
    private final ItemService itemService;
    private final GuildService guildService;
    private final ExplorationMapService mapService;
    private final ActivityService activityService;
    private final GameConfiguration configuration;
    private final RandomUtil random;

    private final Map<Integer, GameTaxCollector> taxCollectors = new ConcurrentHashMap<>();
    private final Map<Integer, GameTaxCollector> taxCollectorsByMap = new ConcurrentHashMap<>();

    /**
     * Removal or loss date of tax collectors, indexed by guild id, then by sub area id
     */
    private final Map<Integer, Map<Integer, Instant>> restingSince = new ConcurrentHashMap<>();

    private boolean moveTaskStarted = false;

    public TaxCollectorService(TaxCollectorRepository repository, TaxCollectorItemRepository itemRepository, ItemService itemService, GuildService guildService, ExplorationMapService mapService, ActivityService activityService, GameConfiguration configuration) {
        this(repository, itemRepository, itemService, guildService, mapService, activityService, configuration, new RandomUtil());
    }

    public TaxCollectorService(TaxCollectorRepository repository, TaxCollectorItemRepository itemRepository, ItemService itemService, GuildService guildService, ExplorationMapService mapService, ActivityService activityService, GameConfiguration configuration, RandomUtil random) {
        this.repository = repository;
        this.itemRepository = itemRepository;
        this.itemService = itemService;
        this.guildService = guildService;
        this.mapService = mapService;
        this.activityService = activityService;
        this.configuration = configuration;
        this.random = random;
    }

    @Override
    public void init(Logger logger) {
        logger.info("Loading tax collectors...");

        taxCollectors.clear();
        taxCollectorsByMap.clear();
        restingSince.clear();

        for (TaxCollector entity : repository.byServer(configuration.id())) {
            final GameGuild guild = guildService.get(entity.guildId());

            if (guild == null) {
                logger.warn("The guild of the tax collector {} is not found : delete it", entity.id());
                itemRepository.deleteByTaxCollector(entity);
                repository.delete(entity);
                continue;
            }

            final GameTaxCollector taxCollector = new GameTaxCollector(entity, guild, loadItems(entity));

            taxCollectors.put(entity.id(), taxCollector);
            taxCollectorsByMap.put(entity.position().map(), taxCollector);

            // The map may be already loaded (i.e. preloaded)
            try {
                taxCollector.join(mapService.load(entity.position().map()));
            } catch (EntityNotFoundException e) {
                logger.warn("The map {} of the tax collector {} is not found", entity.position().map(), entity.id());
            }
        }

        logger.info("{} tax collectors loaded", taxCollectors.size());

        if (!moveTaskStarted) {
            moveTaskStarted = true;
            activityService.periodic(new MoveTaxCollectors(
                this,
                Duration.ofSeconds(configuration.activity().monsterMoveInterval()),
                configuration.activity().monsterMovePercent(),
                configuration.activity().monsterMoveDistance()
            ));
        }
    }

    @Override
    public String name() {
        return "tax_collector";
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<MapLoaded>() {
                @Override
                public void on(MapLoaded event) {
                    final GameTaxCollector taxCollector = taxCollectorsByMap.get(event.map().id());

                    if (taxCollector != null && taxCollector.attack() == null) {
                        taxCollector.join(event.map());
                    }
                }

                @Override
                public Class<MapLoaded> event() {
                    return MapLoaded.class;
                }
            },
            new Listener<GuildDeleted>() {
                @Override
                public void on(GuildDeleted event) {
                    byGuild(event.guild()).forEach(TaxCollectorService.this::delete);
                    restingSince.remove(event.guild().id());
                }

                @Override
                public Class<GuildDeleted> event() {
                    return GuildDeleted.class;
                }
            },
        };
    }

    /**
     * Get a tax collector by its id
     *
     * @param id The tax collector id (not the sprite id)
     *
     * @return The tax collector, or null if not found
     */
    public @Nullable GameTaxCollector get(int id) {
        return taxCollectors.get(id);
    }

    /**
     * Get all tax collectors of the server
     */
    public Collection<GameTaxCollector> all() {
        return taxCollectors.values();
    }

    /**
     * Get the tax collector placed on the given map
     *
     * @param mapId The map id
     *
     * @return The tax collector, or null if there is no tax collector on this map
     */
    public @Nullable GameTaxCollector byMap(int mapId) {
        return taxCollectorsByMap.get(mapId);
    }

    /**
     * Get all tax collectors of the guild
     */
    public Collection<GameTaxCollector> byGuild(GameGuild guild) {
        return taxCollectors.values().stream()
            .filter(taxCollector -> taxCollector.guild() == guild)
            .collect(Collectors.toCollection(ArrayList::new))
        ;
    }

    /**
     * Count the tax collectors of the guild
     */
    public int count(GameGuild guild) {
        return (int) taxCollectors.values().stream()
            .filter(taxCollector -> taxCollector.guild() == guild)
            .count()
        ;
    }

    /**
     * Hire a tax collector, and place it on the current position of the player
     * The hire cost is removed from the player kamas
     *
     * @param player The player who hires the tax collector
     *
     * @return The created tax collector
     *
     * @throws GuildException When the tax collector cannot be hired
     * @throws TaxCollectorRestingException When a tax collector of the guild has been recently removed or lost on the sub area
     */
    public synchronized GameTaxCollector hire(ExplorationPlayer player) {
        final GameGuildMember member = player.player().guildMember();
        final ExplorationMap map = player.map();

        if (member == null) {
            throw new GuildException(GuildException.Reason.NOT_A_MEMBER);
        }

        if (map == null) {
            throw new GuildException(GuildException.Reason.TAX_COLLECTOR_NOT_ALLOWED_ON_MAP);
        }

        final GameGuild guild = member.guild();

        if (!member.can(GuildRight.HIRE_TAX_COLLECTOR)) {
            throw new GuildException(GuildException.Reason.NOT_ENOUGH_RIGHTS);
        }

        if (!guild.valid()) {
            throw new GuildException(GuildException.Reason.NOT_ENOUGH_MEMBERS);
        }

        if (count(guild) >= guild.characteristic(GuildBoost.TAX_COLLECTORS)) {
            throw new GuildException(GuildException.Reason.TAX_COLLECTOR_LIMIT_REACHED);
        }

        if (taxCollectorsByMap.containsKey(map.id())) {
            throw new GuildException(GuildException.Reason.TAX_COLLECTOR_ALREADY_ON_MAP);
        }

        final Duration restTime = remainingRestTime(guild, map);

        if (!restTime.isZero()) {
            throw new TaxCollectorRestingException(restTime);
        }

        if (!map.canLaunchFight()) {
            throw new GuildException(GuildException.Reason.TAX_COLLECTOR_NOT_ALLOWED_ON_MAP);
        }

        final PlayerInventory inventory = player.inventory();
        final int cost = hireCost(guild);

        if (inventory.kamas() < cost) {
            throw new GuildException(GuildException.Reason.NOT_ENOUGH_KAMAS);
        }

        inventory.removeKamas(cost);

        final TaxCollector entity = repository.add(new TaxCollector(
            -1,
            configuration.id(),
            guild.id(),
            player.position(),
            Direction.SOUTH_WEST,
            random.rand(1, FIRST_NAMES_COUNT),
            random.rand(1, LAST_NAMES_COUNT),
            player.id(),
            Instant.now()
        ));

        final GameTaxCollector taxCollector = new GameTaxCollector(entity, guild);

        taxCollectors.put(entity.id(), taxCollector);
        taxCollectorsByMap.put(map.id(), taxCollector);
        taxCollector.join(map);

        return taxCollector;
    }

    /**
     * Remove a tax collector
     *
     * @param member The guild member who removes the tax collector
     * @param taxCollector The tax collector to remove
     *
     * @throws GuildException When the member is not allowed to remove the tax collector
     */
    public synchronized void remove(GameGuildMember member, GameTaxCollector taxCollector) {
        if (member.guild() != taxCollector.guild()) {
            throw new GuildException(GuildException.Reason.NOT_A_MEMBER);
        }

        if (!member.can(GuildRight.HIRE_TAX_COLLECTOR)) {
            throw new GuildException(GuildException.Reason.NOT_ENOUGH_RIGHTS);
        }

        if (busy(taxCollector)) {
            throw new GuildException(GuildException.Reason.TAX_COLLECTOR_BUSY);
        }

        startRest(taxCollector);
        delete(taxCollector);
    }

    /**
     * Get the cost, in kamas, for hiring a tax collector
     *
     * @param guild The guild which hires the tax collector
     */
    public static @Positive int hireCost(GameGuild guild) {
        return BASE_HIRE_COST + HIRE_COST_PER_LEVEL * guild.level();
    }

    /**
     * Get the remaining time before the guild can hire a tax collector on the sub area of the given map
     * The rest delay is configured per guild level, and only applies to the guild which has removed or lost a tax collector
     *
     * @param guild The guild which wants to hire a tax collector
     * @param map The map where the tax collector should be placed
     *
     * @return The remaining time, or zero if the guild can hire a tax collector
     */
    public Duration remainingRestTime(GameGuild guild, ExplorationMap map) {
        final Map<Integer, Instant> guildRests = restingSince.get(guild.id());

        if (guildRests == null) {
            return Duration.ZERO;
        }

        final int subAreaId = map.subArea().id();
        final Instant since = guildRests.get(subAreaId);

        if (since == null) {
            return Duration.ZERO;
        }

        final Duration remaining = Duration.between(
            Instant.now(),
            since.plus(configuration.guild().taxCollectorRestDelay().multipliedBy(guild.level()))
        );

        if (remaining.isNegative() || remaining.isZero()) {
            guildRests.remove(subAreaId, since);
            return Duration.ZERO;
        }

        return remaining;
    }

    /**
     * Store the collected loot into the tax collector
     *
     * @param taxCollector The tax collector
     * @param experience The collected experience
     * @param kamas The collected kamas
     * @param items The collected items, with their quantity
     */
    public synchronized void collect(GameTaxCollector taxCollector, @NonNegative long experience, @NonNegative long kamas, Map<Item, Integer> items) {
        if (taxCollectors.get(taxCollector.taxCollectorId()) != taxCollector || busy(taxCollector)) {
            return; // The tax collector has been removed, or is being harvested or attacked
        }

        final TaxCollector entity = taxCollector.entity();

        entity.setExperience(entity.experience() + experience);
        entity.setKamas(entity.kamas() + kamas);
        repository.save(entity);

        for (Map.Entry<Item, Integer> collected : items.entrySet()) {
            final int quantity = collected.getValue();

            if (quantity <= 0) {
                continue;
            }

            final Item item = collected.getKey();
            final TaxCollectorEntry entry = taxCollector.entry(item);

            if (entry != null) {
                entry.entity().setQuantity(entry.quantity() + quantity);
                itemRepository.update(entry.entity());
                continue;
            }

            final TaxCollectorItem itemEntity = itemRepository.add(new TaxCollectorItem(
                entity.id(),
                taxCollector.nextEntryId(),
                item.template().id(),
                item.effects().stream().map(ItemEffect::toTemplate).collect(Collectors.toList()),
                quantity
            ));

            taxCollector.addEntry(new TaxCollectorEntry(itemEntity, item));
        }
    }

    /**
     * Check if the guild member can harvest the tax collector
     *
     * @param member The guild member who wants to harvest
     * @param taxCollector The tax collector to harvest
     *
     * @throws GuildException When the member is not allowed to harvest, or the tax collector is not available
     */
    public void checkHarvest(GameGuildMember member, GameTaxCollector taxCollector) {
        if (member.guild() != taxCollector.guild()) {
            throw new GuildException(GuildException.Reason.NOT_A_MEMBER);
        }

        if (!member.can(GuildRight.COLLECT)) {
            throw new GuildException(GuildException.Reason.NOT_ENOUGH_RIGHTS);
        }

        if (taxCollectors.get(taxCollector.taxCollectorId()) != taxCollector || busy(taxCollector)) {
            throw new GuildException(GuildException.Reason.TAX_COLLECTOR_BUSY);
        }
    }

    /**
     * Start harvesting the tax collector
     * Only one member can harvest a tax collector at the same time
     *
     * @param member The guild member who harvests
     * @param taxCollector The tax collector to harvest
     *
     * @throws GuildException When the member is not allowed to harvest, or the tax collector is not available
     */
    public synchronized void startHarvest(GameGuildMember member, GameTaxCollector taxCollector) {
        checkHarvest(member, taxCollector);
        taxCollector.setHarvested(true);
    }

    /**
     * Take an item from the tax collector inventory
     *
     * @param taxCollector The harvested tax collector
     * @param entry The item entry to take
     * @param quantity The requested quantity
     *
     * @return The actually taken quantity
     */
    public synchronized @NonNegative int takeItem(GameTaxCollector taxCollector, TaxCollectorEntry entry, @Positive int quantity) {
        final int taken = Math.min(entry.quantity(), quantity);

        if (taken <= 0) {
            return 0;
        }

        entry.remove(taken);

        if (entry.quantity() == 0) {
            itemRepository.delete(entry.entity());
            taxCollector.removeEntry(entry);
        } else {
            itemRepository.update(entry.entity());
        }

        return taken;
    }

    /**
     * Take kamas from the tax collector
     *
     * @param taxCollector The harvested tax collector
     * @param quantity The requested quantity
     *
     * @return The actually taken quantity
     */
    public synchronized @NonNegative long takeKamas(GameTaxCollector taxCollector, @Positive long quantity) {
        final TaxCollector entity = taxCollector.entity();
        final long taken = Math.min(entity.kamas(), quantity);

        if (taken <= 0) {
            return 0;
        }

        entity.setKamas(Asserter.castNonNegative(entity.kamas() - taken));
        repository.save(entity);

        return taken;
    }

    /**
     * Terminate the harvest: the collected experience is given to the guild,
     * and the tax collector is removed (remaining items are lost)
     * The rest delay is started on the sub area
     *
     * @param taxCollector The harvested tax collector
     *
     * @return The experience given to the guild, or -1 if the tax collector is already removed
     */
    public synchronized long finishHarvest(GameTaxCollector taxCollector) {
        if (taxCollectors.get(taxCollector.taxCollectorId()) != taxCollector) {
            return -1;
        }

        final long experience = taxCollector.experience();

        if (experience > 0) {
            taxCollector.guild().addExperience(experience);
        }

        startRest(taxCollector);
        delete(taxCollector);

        return experience;
    }

    /**
     * Start the attack of the tax collector: the tax collector is removed from its map during the fight
     *
     * @param taxCollector The attacked tax collector
     * @param attack The attack
     *
     * @throws GuildException When the tax collector is not available (removed, harvested or already attacked)
     */
    public synchronized void startAttack(GameTaxCollector taxCollector, TaxCollectorAttack attack) {
        if (taxCollectors.get(taxCollector.taxCollectorId()) != taxCollector || busy(taxCollector)) {
            throw new GuildException(GuildException.Reason.TAX_COLLECTOR_BUSY);
        }

        taxCollector.setAttack(attack);
        taxCollector.leave();
    }

    /**
     * The tax collector survives the attack: it is placed again on its map
     *
     * @param taxCollector The attacked tax collector
     */
    public synchronized void stopAttack(GameTaxCollector taxCollector) {
        taxCollector.setAttack(null);

        if (taxCollectors.get(taxCollector.taxCollectorId()) != taxCollector) {
            return;
        }

        try {
            taxCollector.join(mapService.load(taxCollector.position().map()));
        } catch (EntityNotFoundException e) {
            // The map do not exist anymore: ignore
        }
    }

    /**
     * The tax collector is defeated: it is removed, and its loot is returned to be shared between the attackers
     * The rest delay is started on the sub area
     *
     * @param taxCollector The defeated tax collector
     *
     * @return The loot of the tax collector. Empty if the tax collector is already removed
     */
    public synchronized TaxCollectorLoot defeat(GameTaxCollector taxCollector) {
        if (taxCollectors.get(taxCollector.taxCollectorId()) != taxCollector) {
            return new TaxCollectorLoot(Collections.emptyMap(), 0, 0);
        }

        final Map<Item, @Positive Integer> items = new LinkedHashMap<>();

        for (TaxCollectorEntry entry : taxCollector.items()) {
            final int quantity = entry.quantity();

            if (quantity > 0) {
                items.merge(entry.item(), quantity, (a, b) -> a + b);
            }
        }

        final TaxCollectorLoot loot = new TaxCollectorLoot(items, taxCollector.kamas(), taxCollector.experience());

        startRest(taxCollector);
        delete(taxCollector);

        return loot;
    }

    /**
     * Start the rest delay of the guild on the sub area of the tax collector
     * Must be called when the tax collector is removed or lost
     */
    private void startRest(GameTaxCollector taxCollector) {
        ExplorationMap map = taxCollector.map();

        if (map == null) {
            try {
                map = mapService.load(taxCollector.position().map());
            } catch (EntityNotFoundException e) {
                return;
            }
        }

        restingSince
            .computeIfAbsent(taxCollector.guild().id(), id -> new ConcurrentHashMap<>())
            .put(map.subArea().id(), Instant.now())
        ;
    }

    /**
     * Check if the tax collector is busy (i.e. harvested or attacked)
     * A busy tax collector do not collect loot, and cannot be harvested, removed or attacked
     */
    private static boolean busy(GameTaxCollector taxCollector) {
        return taxCollector.harvested() || taxCollector.attack() != null;
    }

    private synchronized void delete(GameTaxCollector taxCollector) {
        if (taxCollectors.remove(taxCollector.taxCollectorId()) == null) {
            return;
        }

        taxCollectorsByMap.remove(taxCollector.position().map(), taxCollector);
        itemRepository.deleteByTaxCollector(taxCollector.entity());
        repository.delete(taxCollector.entity());
        taxCollector.leave();
    }

    private List<TaxCollectorEntry> loadItems(TaxCollector entity) {
        return itemRepository.byTaxCollector(entity).stream()
            .map(item -> new TaxCollectorEntry(item, itemService.retrieve(item.itemTemplateId(), item.effects())))
            .collect(Collectors.toList())
        ;
    }
}
