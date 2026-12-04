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

package fr.quatrevieux.araknemu.game.handler.guild;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorService;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.RemoveTaxCollectorRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectorRemoved;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorMessage;

/**
 * Remove a tax collector placed on the current map
 */
public final class RemoveTaxCollector extends AbstractExploringPacketHandler<RemoveTaxCollectorRequest> {
    private final TaxCollectorService service;

    public RemoveTaxCollector(TaxCollectorService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, RemoveTaxCollectorRequest packet) {
        final GameGuildMember member = exploration.player().guildMember();
        final ExplorationMap map = exploration.map();

        if (member == null || map == null || !map.has(packet.spriteId())) {
            return;
        }

        final GameTaxCollector taxCollector = map.creature(packet.spriteId()).apply(new Operation<GameTaxCollector>() {
            @Override
            public GameTaxCollector onTaxCollector(GameTaxCollector taxCollector) {
                return taxCollector;
            }
        });

        if (taxCollector == null) {
            return;
        }

        try {
            service.remove(member, taxCollector);
        } catch (GuildException e) {
            // Not allowed: the action is not proposed by the client
            return;
        }

        final GameGuild guild = taxCollector.guild();

        guild.send(new GuildTaxCollectorRemoved(taxCollector));
        guild.send(TaxCollectorMessage.removed(taxCollector, map.geolocation(), exploration.player().name()));
    }

    @Override
    public Class<RemoveTaxCollectorRequest> packet() {
        return RemoveTaxCollectorRequest.class;
    }
}
