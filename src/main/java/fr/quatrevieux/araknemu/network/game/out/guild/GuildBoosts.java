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

package fr.quatrevieux.araknemu.network.game.out.guild;

import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildBoost;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorService;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Tax collectors characteristics and boosts of the guild
 *
 * Format: gIB[max tax collectors]|[tax collectors count]|[life]|[damage bonus]|[pods]|[prospecting]|[wisdom]|[max tax collectors]|[boost points]|[hire cost]|[spell];[level]|...
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L237
 */
public final class GuildBoosts {
    private final GameGuild guild;
    private final int taxCollectorsCount;

    public GuildBoosts(GameGuild guild, int taxCollectorsCount) {
        this.guild = guild;
        this.taxCollectorsCount = taxCollectorsCount;
    }

    @Override
    public String toString() {
        final int maxTaxCollectors = guild.characteristic(GuildBoost.TAX_COLLECTORS);

        return "gIB" +
            maxTaxCollectors + "|" +
            taxCollectorsCount + "|" +
            (100 * guild.level()) + "|" +
            guild.level() + "|" +
            guild.characteristic(GuildBoost.PODS) + "|" +
            guild.characteristic(GuildBoost.PROSPECTING) + "|" +
            guild.characteristic(GuildBoost.WISDOM) + "|" +
            maxTaxCollectors + "|" +
            guild.boostPoints() + "|" +
            TaxCollectorService.hireCost(guild) + "|" +
            guild.spells().entrySet().stream().map(GuildBoosts::formatSpell).collect(Collectors.joining("|"))
        ;
    }

    private static String formatSpell(Map.Entry<Integer, Integer> spell) {
        return spell.getKey() + ";" + spell.getValue();
    }
}
