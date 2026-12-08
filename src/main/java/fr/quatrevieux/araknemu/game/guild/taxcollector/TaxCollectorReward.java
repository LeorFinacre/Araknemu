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

import fr.quatrevieux.araknemu.game.fight.ending.reward.AdditionalReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.item.Item;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Part of the fight loot collected by a tax collector
 */
public final class TaxCollectorReward implements AdditionalReward {
    private final TaxCollectorService service;
    private final GameTaxCollector taxCollector;
    private final @NonNegative long experience;
    private final @NonNegative long kamas;
    private final Map<Item, Integer> items;

    public TaxCollectorReward(TaxCollectorService service, GameTaxCollector taxCollector, @NonNegative long experience, @NonNegative long kamas, Map<Item, Integer> items) {
        this.service = service;
        this.taxCollector = taxCollector;
        this.experience = experience;
        this.kamas = kamas;
        this.items = items;
    }

    public GameTaxCollector taxCollector() {
        return taxCollector;
    }

    public @NonNegative long experience() {
        return experience;
    }

    public @NonNegative long kamas() {
        return kamas;
    }

    public Map<Item, Integer> items() {
        return Collections.unmodifiableMap(items);
    }

    @Override
    public void apply() {
        service.collect(taxCollector, experience, kamas, items);
    }

    /**
     * Format: 5;id;firstName,lastName;guildLevel;0;guildMinXp;guildXp;guildMaxXp;collectedXp;;;items;kamas
     *
     * @see <a href="https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L1273">Game.as parsePlayerData</a>
     */
    @Override
    public String render() {
        final GameGuild guild = taxCollector.guild();
        final Map<Integer, Integer> quantityByTemplate = new LinkedHashMap<>();

        for (Map.Entry<Item, Integer> entry : items.entrySet()) {
            quantityByTemplate.merge(entry.getKey().template().id(), entry.getValue(), Integer::sum);
        }

        return
            RewardType.COLLECTOR.id() + ";" +
            taxCollector.id() + ";" +
            taxCollector.firstName() + "," + taxCollector.lastName() + ";" +
            guild.level() + ";" +
            "0;" +
            guild.currentLevelExperience() + ";" +
            guild.experience() + ";" +
            guild.nextLevelExperience() + ";" +
            (experience != 0 ? experience : "") + ";" +
            ";" + // guild xp
            ";" + // mount xp
            quantityByTemplate.entrySet().stream()
                .map(entry -> entry.getKey() + "~" + entry.getValue())
                .collect(Collectors.joining(",")) + ";" +
            (kamas != 0 ? kamas : "")
        ;
    }
}
