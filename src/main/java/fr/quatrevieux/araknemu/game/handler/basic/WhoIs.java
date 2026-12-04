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

package fr.quatrevieux.araknemu.game.handler.basic;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.basic.WhoIsRequest;
import fr.quatrevieux.araknemu.network.game.out.basic.WhoIsError;
import fr.quatrevieux.araknemu.network.game.out.basic.WhoIsResponse;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Send information about a connected player (account pseudo, character name and current area)
 * The player can be found by its character name, or by its account pseudo
 */
public final class WhoIs extends AbstractPlayingPacketHandler<WhoIsRequest> {
    private final PlayerService playerService;
    private final ExplorationMapService mapService;

    public WhoIs(PlayerService playerService, ExplorationMapService mapService) {
        this.playerService = playerService;
        this.mapService = mapService;
    }

    @Override
    protected void handle(GameSession session, GamePlayer player, WhoIsRequest packet) {
        final GamePlayer target = packet.name().isEmpty() ? player : find(packet.name());

        if (target == null) {
            session.send(new WhoIsError(packet.name()));
            return;
        }

        session.send(new WhoIsResponse(target.account().pseudo(), target.name(), areaId(target)));
    }

    @Override
    public Class<WhoIsRequest> packet() {
        return WhoIsRequest.class;
    }

    /**
     * Find an online player by its character name, or by its account pseudo
     */
    private @Nullable GamePlayer find(String name) {
        if (playerService.isOnline(name)) {
            return playerService.get(name);
        }

        return playerService
            .filter(other -> name.equalsIgnoreCase(other.account().pseudo()))
            .findFirst()
            .orElse(null)
        ;
    }

    /**
     * Get the area id of the current map of the player
     *
     * @return The area id, or -1 if the map cannot be loaded
     */
    private int areaId(GamePlayer player) {
        final ExplorationMap currentMap = player.isExploring() ? player.exploration().map() : null;

        if (currentMap != null) {
            return currentMap.subArea().area().id();
        }

        try {
            return mapService.load(player.position().map()).subArea().area().id();
        } catch (EntityNotFoundException e) {
            return -1;
        }
    }
}
