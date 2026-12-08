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

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeFactory;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeInteraction;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildException;

/**
 * Create exchanges with a tax collector
 * Only the harvest (i.e. {@link ExchangeType#COLLECTOR}) is supported
 */
public final class TaxCollectorExchangeFactory implements ExchangeFactory<GameTaxCollector> {
    private final TaxCollectorService service;

    public TaxCollectorExchangeFactory(TaxCollectorService service) {
        this.service = service;
    }

    @Override
    public ExchangeInteraction create(ExchangeType type, ExplorationPlayer initiator, GameTaxCollector target) {
        if (type != ExchangeType.COLLECTOR) {
            throw new IllegalArgumentException("Unsupported type " + type);
        }

        final GameGuildMember member = initiator.player().guildMember();

        if (member == null) {
            throw new GuildException(GuildException.Reason.NOT_A_MEMBER);
        }

        service.checkHarvest(member, target);

        return new TaxCollectorExchangeParty(initiator, target, service).dialog();
    }
}
