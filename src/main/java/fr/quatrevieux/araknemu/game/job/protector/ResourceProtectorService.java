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

package fr.quatrevieux.araknemu.game.job.protector;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.world.entity.job.ResourceProtector;
import fr.quatrevieux.araknemu.data.world.repository.job.ResourceProtectorRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.builder.PvmBuilder;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroupFactory;
import fr.quatrevieux.araknemu.network.game.out.info.QuantityGained;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handle the resource protectors : monsters which attack the harvesters, and drop a bag of resources
 */
public final class ResourceProtectorService {
    /**
     * Number of job levels by grade of the protector
     */
    private static final int LEVELS_BY_GRADE = 20;

    /**
     * Minimal job level from which the protectors can appear
     */
    public static final int MIN_JOB_LEVEL = 20;

    private final ResourceProtectorRepository repository;
    private final MonsterService monsterService;
    private final MonsterGroupFactory groupFactory;
    private final FightService fightService;
    private final ItemService itemService;
    private final GameConfiguration.ActivityConfiguration configuration;
    private final RandomUtil random;

    private volatile @MonotonicNonNull Map<Integer, ResourceProtector> byResource;
    private volatile @MonotonicNonNull Map<Integer, ResourceProtector> byBag;

    public ResourceProtectorService(ResourceProtectorRepository repository, MonsterService monsterService, MonsterGroupFactory groupFactory, FightService fightService, ItemService itemService, GameConfiguration.ActivityConfiguration configuration, RandomUtil random) {
        this.repository = repository;
        this.monsterService = monsterService;
        this.groupFactory = groupFactory;
        this.fightService = fightService;
        this.itemService = itemService;
        this.configuration = configuration;
        this.random = random;
    }

    /**
     * Try to make a protector of the resource attack the harvester
     * The grade of the protector depends on the job level
     *
     * @param player The harvester
     * @param job The harvest job
     * @param resourceItemId The harvested resource
     *
     * @return true if the protector attacks : the harvest gives nothing
     */
    public boolean attack(ExplorationPlayer player, GameJob job, int resourceItemId) {
        final int chance = configuration.resourceProtectorChance();
        final ExplorationMap map = player.map();
        final ResourceProtector protector = byResource().get(resourceItemId);

        if (protector == null || chance <= 0 || map == null || job.level() < MIN_JOB_LEVEL) {
            return false;
        }

        // Dead players (tomb or ghost) cannot fight
        if (!player.player().properties().energy().alive() || !random.bool(chance)) {
            return false;
        }

        final List<Monster> grades = monsterService.load(protector.monsterId()).all();
        final Monster monster = grades.get(Math.min((job.level() - 1) / LEVELS_BY_GRADE, grades.size() - 1));
        final MonsterGroup group = groupFactory.createStandalone(Collections.singletonList(monster), player.cell());

        fightService.handler(PvmBuilder.class).start(
            builder -> builder
                .map(map)
                .initiator(player.player())
                .monsterGroup(group)
        );

        return true;
    }

    /**
     * Open a bag of resources : give the resources to the player
     *
     * @param player The bag owner
     * @param bagItemId The item template of the bag
     *
     * @return true if the item is a bag and the resources are given. The bag must be removed.
     */
    public boolean open(ExplorationPlayer player, int bagItemId) {
        final ResourceProtector protector = byBag().get(bagItemId);

        if (protector == null) {
            return false;
        }

        final int quantity = protector.quantity();

        if (quantity <= 0) {
            return false;
        }

        try {
            player.inventory().add(itemService.create(protector.resourceItemId()), quantity);
        } catch (InventoryException e) {
            return false;
        }

        player.send(new QuantityGained(player.id(), quantity));

        return true;
    }

    /**
     * Check if the item is a bag of resources
     */
    public boolean isBag(int itemTemplateId) {
        return byBag().containsKey(itemTemplateId);
    }

    private Map<Integer, ResourceProtector> byResource() {
        load();

        return byResource == null ? Collections.emptyMap() : byResource;
    }

    private Map<Integer, ResourceProtector> byBag() {
        load();

        return byBag == null ? Collections.emptyMap() : byBag;
    }

    private synchronized void load() {
        if (byResource != null && byBag != null) {
            return;
        }

        final Map<Integer, ResourceProtector> byResource = new HashMap<>();
        final Map<Integer, ResourceProtector> byBag = new HashMap<>();

        for (ResourceProtector protector : repository.all()) {
            byResource.put(protector.resourceItemId(), protector);
            byBag.put(protector.bagItemId(), protector);
        }

        this.byBag = byBag;
        this.byResource = byResource;
    }
}
