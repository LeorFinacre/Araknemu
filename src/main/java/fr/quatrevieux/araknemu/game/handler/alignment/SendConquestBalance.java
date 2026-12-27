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

package fr.quatrevieux.araknemu.game.handler.alignment;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.alignment.ConquestBalanceRequest;
import fr.quatrevieux.araknemu.network.game.out.alignment.ConquestBalance;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Send the conquest balance of the alignment of the player : on the world, and on the territory (subarea) of the current map
 * The players which do not take part into the conquest have a balance of 0
 */
public final class SendConquestBalance extends AbstractPlayingPacketHandler<ConquestBalanceRequest> {
    private final ConquestService service;
    private final ExplorationMapService mapService;

    public SendConquestBalance(ConquestService service, ExplorationMapService mapService) {
        this.service = service;
        this.mapService = mapService;
    }

    @Override
    protected void handle(GameSession session, GamePlayer player, ConquestBalanceRequest packet) {
        final Alignment alignment = player.properties().alignment().side();

        if (!ConquestService.canConquer(alignment)) {
            session.send(new ConquestBalance(0, 0));
            return;
        }

        final ExplorationMap map = currentMap(player);

        session.send(new ConquestBalance(
            (int) Math.round(service.worldBalance(alignment)),
            (int) Math.round(map != null ? service.territoryBalance(alignment, map.subArea()) : ConquestService.DEFAULT_BALANCE)
        ));
    }

    @Override
    public Class<ConquestBalanceRequest> packet() {
        return ConquestBalanceRequest.class;
    }

    private @Nullable ExplorationMap currentMap(GamePlayer player) {
        final ExplorationMap map = player.isExploring() ? player.exploration().map() : null;

        if (map != null) {
            return map;
        }

        try {
            return mapService.load(player.position().map());
        } catch (EntityNotFoundException e) {
            return null;
        }
    }
}
