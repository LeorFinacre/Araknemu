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
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorRestingException;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorService;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.HireTaxCollectorRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildBoosts;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectors;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorMessage;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorRestingMessage;
import fr.quatrevieux.araknemu.network.game.out.info.Error;

/**
 * Hire a tax collector on the current position of the player
 */
public final class HireTaxCollector extends AbstractExploringPacketHandler<HireTaxCollectorRequest> {
    private final TaxCollectorService service;

    public HireTaxCollector(TaxCollectorService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, HireTaxCollectorRequest packet) {
        final GameTaxCollector taxCollector;

        try {
            taxCollector = service.hire(exploration);
        } catch (GuildException e) {
            sendError(exploration, e.reason());
            return;
        } catch (TaxCollectorRestingException e) {
            exploration.send(TaxCollectorRestingMessage.cannotHireNow());
            exploration.send(TaxCollectorRestingMessage.remainingTime(e.remainingMinutes()));
            return;
        }

        final GameGuild guild = taxCollector.guild();
        final ExplorationMap map = taxCollector.map();

        guild.send(new GuildTaxCollectors(taxCollector));

        if (map != null) {
            guild.send(TaxCollectorMessage.hired(taxCollector, map.geolocation(), exploration.player().name()));
        }

        exploration.send(new GuildBoosts(guild, service.count(guild)));
    }

    @Override
    public Class<HireTaxCollectorRequest> packet() {
        return HireTaxCollectorRequest.class;
    }

    private void sendError(ExplorationPlayer exploration, GuildException.Reason reason) {
        switch (reason) {
            case NOT_ENOUGH_KAMAS:
                exploration.send(Error.cantHireTaxCollectorNotEnoughKamas());
                break;

            case TAX_COLLECTOR_ALREADY_ON_MAP:
                exploration.send(Error.taxCollectorAlreadyOnMap());
                break;

            case TAX_COLLECTOR_NOT_ALLOWED_ON_MAP:
                exploration.send(Error.cantPlaceTaxCollectorOnMap());
                break;

            default:
                // Other errors are prevented by the client: ignore the request
        }
    }
}
