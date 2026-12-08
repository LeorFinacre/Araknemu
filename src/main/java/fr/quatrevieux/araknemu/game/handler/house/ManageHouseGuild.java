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

package fr.quatrevieux.araknemu.game.handler.house;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;
import fr.quatrevieux.araknemu.game.exploration.house.GuildHouseService;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.house.HouseGuildRequest;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;

/**
 * Manage the sharing of the house with the guild
 * The owner must be inside its house
 */
public final class ManageHouseGuild extends AbstractExploringPacketHandler<HouseGuildRequest> {
    private final HouseService service;
    private final GuildHouseService guildService;

    public ManageHouseGuild(HouseService service, GuildHouseService guildService) {
        this.service = service;
        this.guildService = guildService;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, HouseGuildRequest packet) {
        final ExplorationMap map = exploration.map();
        final GameHouse house = map != null ? service.byIndoorMap(map.id()) : null;

        if (house == null || !house.ownedBy(exploration.account().id())) {
            throw new ErrorPacket(new Noop());
        }

        final GamePlayer player = exploration.player();

        switch (packet.action()) {
            case SHARE:
                guildService.share(house, player);
                break;

            case UNSHARE:
                guildService.unshare(house, player);
                break;

            case RIGHTS:
                guildService.changeGuildRights(house, player, packet.rights());
                break;

            default:
                guildService.sendGuildInfos(house, player);
        }
    }

    @Override
    public Class<HouseGuildRequest> packet() {
        return HouseGuildRequest.class;
    }
}
