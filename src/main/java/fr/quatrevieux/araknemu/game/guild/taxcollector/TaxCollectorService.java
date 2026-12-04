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
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.PreloadableService;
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
import fr.quatrevieux.araknemu.game.player.inventory.PlayerInventory;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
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
    private final GuildService guildService;
    private final ExplorationMapService mapService;
    private final GameConfiguration configuration;
    private final RandomUtil random;

    private final Map<Integer, GameTaxCollector> taxCollectors = new ConcurrentHashMap<>();
    private final Map<Integer, GameTaxCollector> taxCollectorsByMap = new ConcurrentHashMap<>();

    public TaxCollectorService(TaxCollectorRepository repository, GuildService guildService, ExplorationMapService mapService, GameConfiguration configuration) {
        this(repository, guildService, mapService, configuration, new RandomUtil());
    }

    public TaxCollectorService(TaxCollectorRepository repository, GuildService guildService, ExplorationMapService mapService, GameConfiguration configuration, RandomUtil random) {
        this.repository = repository;
        this.guildService = guildService;
        this.mapService = mapService;
        this.configuration = configuration;
        this.random = random;
    }

    @Override
    public void init(Logger logger) {
        logger.info("Loading tax collectors...");

        taxCollectors.clear();
        taxCollectorsByMap.clear();

        for (TaxCollector entity : repository.byServer(configuration.id())) {
            final GameGuild guild = guildService.get(entity.guildId());

            if (guild == null) {
                logger.warn("The guild of the tax collector {} is not found : delete it", entity.id());
                repository.delete(entity);
                continue;
            }

            final GameTaxCollector taxCollector = new GameTaxCollector(entity, guild);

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

                    if (taxCollector != null) {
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

    private synchronized void delete(GameTaxCollector taxCollector) {
        if (taxCollectors.remove(taxCollector.taxCollectorId()) == null) {
            return;
        }

        taxCollectorsByMap.remove(taxCollector.position().map(), taxCollector);
        repository.delete(taxCollector.entity());
        taxCollector.leave();
    }
}
