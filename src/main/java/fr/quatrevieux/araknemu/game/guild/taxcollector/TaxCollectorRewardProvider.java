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

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterRewardItem;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.AdditionalReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.AdditionalRewardsProvider;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmXpProvider;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildBoost;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Compute the part of the loot collected by the tax collector placed on the fight map
 *
 * Since the 1.23 version, the tax collector does not take anything from the players:
 * - it gains its own experience, computed like a winner player of the guild level with the guild wisdom,
 *   divided by the configured divider. This experience is given to the guild on harvest
 * - it collects a part of the monsters kamas, divided by the same divider
 * - it rolls the monsters drops with the guild prospecting, until its pods are full
 *
 * Only fights won by players are collected
 *
 * The tax collector service is resolved lazily to break the circular dependency with the fight service
 */
public final class TaxCollectorRewardProvider implements AdditionalRewardsProvider {
    private final Supplier<TaxCollectorService> service;
    private final PvmXpProvider xpProvider;
    private final ItemService itemService;
    private final GameConfiguration.GuildConfiguration configuration;
    private final double dropRate;
    private final RandomUtil random;

    public TaxCollectorRewardProvider(Supplier<TaxCollectorService> service, PvmXpProvider xpProvider, ItemService itemService, GameConfiguration.GuildConfiguration configuration, double dropRate) {
        this(service, xpProvider, itemService, configuration, dropRate, new RandomUtil());
    }

    public TaxCollectorRewardProvider(Supplier<TaxCollectorService> service, PvmXpProvider xpProvider, ItemService itemService, GameConfiguration.GuildConfiguration configuration, double dropRate, RandomUtil random) {
        this.service = service;
        this.xpProvider = xpProvider;
        this.itemService = itemService;
        this.configuration = configuration;
        this.dropRate = dropRate;
        this.random = random;
    }

    @Override
    public List<AdditionalReward> generate(EndFightResults results, List<DropReward> rewards) {
        final TaxCollectorService service = this.service.get();
        final GameTaxCollector taxCollector = service.byMap(results.fight().map().id());

        if (taxCollector == null || !playersWin(results)) {
            return Collections.emptyList();
        }

        final GameGuild guild = taxCollector.guild();
        final int divider = configuration.taxCollectorRewardDivider();
        final ExtractLoot loot = results.applyToLoosers(new ExtractLoot());

        return Collections.singletonList(new TaxCollectorReward(
            service,
            taxCollector,
            xpProvider.computeXp(results, guild.level(), guild.characteristic(GuildBoost.WISDOM)) / divider,
            random.rand(loot.minKamas, loot.maxKamas) / divider,
            dropItems(taxCollector, loot.items)
        ));
    }

    private boolean playersWin(EndFightResults results) {
        for (Fighter fighter : results.winners()) {
            final IsPlayer operation = fighter.apply(new IsPlayer());

            if (operation.player) {
                return true;
            }
        }

        return false;
    }

    private Map<Item, Integer> dropItems(GameTaxCollector taxCollector, List<MonsterRewardItem> drops) {
        final GameGuild guild = taxCollector.guild();
        final int prospecting = guild.characteristic(GuildBoost.PROSPECTING);
        final int pods = guild.characteristic(GuildBoost.PODS);
        final Map<Item, Integer> items = new HashMap<>();

        int weight = taxCollector.weight();

        for (MonsterRewardItem drop : drops) {
            if (prospecting < drop.discernment() || random.decimal(100) > drop.rate() * dropRate) {
                continue;
            }

            final Item item = itemService.create(drop.itemTemplateId());
            final int itemWeight = item.template().weight();

            // Pods full for this item: try lighter ones
            if (weight + itemWeight > pods) {
                continue;
            }

            weight += itemWeight;
            items.merge(item, 1, Integer::sum);
        }

        return items;
    }

    private static final class IsPlayer implements FighterOperation {
        private boolean player = false;

        @Override
        public void onPlayer(PlayerFighter fighter) {
            player = true;
        }
    }

    private static final class ExtractLoot implements FighterOperation {
        private @NonNegative int minKamas = 0;
        private @NonNegative int maxKamas = 0;
        private final List<MonsterRewardItem> items = new ArrayList<>();

        @Override
        public void onMonster(MonsterFighter fighter) {
            minKamas += fighter.reward().kamas().min();
            maxKamas += fighter.reward().kamas().max();
            // The items with conditions (like the quest items) are reserved to the players
            fighter.reward().items().stream()
                .filter(item -> item.conditions().isEmpty())
                .forEach(items::add)
            ;
        }
    }
}
