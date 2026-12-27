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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.teleport;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.conquest.Village;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.TeleportationTarget;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.util.Splitter;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Destination of a transporter linked to the prism of a conquest village (the Brigandins transporters)
 * Only the players of the alignment which owns the village can use it. A neutral village allows everyone.
 *
 * The destination is not proposed to the players of another alignment, if the player is already on its map,
 * or if the player cannot enter its subarea (subarea reserved to the owner of another village).
 *
 * Usage: VILLAGE_TP village,map,cell (ex: "81,188,381")
 */
public final class VillageTransport implements Action {
    private final ConquestService conquestService;
    private final ExplorationMapService mapService;
    private final int villageId;
    private final Position position;

    public VillageTransport(ConquestService conquestService, ExplorationMapService mapService, int villageId, Position position) {
        this.conquestService = conquestService;
        this.mapService = mapService;
        this.villageId = villageId;
        this.position = position;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        final ExplorationMap current = player.map();

        if (current != null && current.id() == position.map()) {
            return false;
        }

        final Alignment side = player.player().properties().alignment().side();

        // The transport network is reserved to the alignment which owns the village
        if (!allowed(side)) {
            return false;
        }

        try {
            return mapService.load(position.map()).subArea().canEnter(side);
        } catch (EntityNotFoundException e) {
            return false;
        }
    }

    @Override
    public void apply(ExplorationPlayer player) {
        // The destinations are not proposed to the other alignments (see check()) : ignore a forged response
        if (!allowed(player.player().properties().alignment().side())) {
            return;
        }

        new TeleportationTarget(mapService.load(position.map()), position.cell()).ensureCellWalkable().apply(player);
    }

    /**
     * Check if the alignment can use the transport network of the village
     * Only the alignment owning the village can use it, or everyone if the village is owned by no conquering alignment
     */
    private boolean allowed(Alignment side) {
        final Village village = village();

        return village == null || !ConquestService.canConquer(village.owner()) || village.owner() == side;
    }

    private @Nullable Village village() {
        for (Village village : conquestService.villages()) {
            if (village.id() == villageId) {
                return village;
            }
        }

        return null;
    }

    public static final class Factory implements ActionFactory {
        private final ConquestService conquestService;
        private final ExplorationMapService mapService;

        public Factory(ConquestService conquestService, ExplorationMapService mapService) {
            this.conquestService = conquestService;
            this.mapService = mapService;
        }

        @Override
        public String type() {
            return "VILLAGE_TP";
        }

        @Override
        public Action create(ResponseAction entity) {
            final Splitter splitter = new Splitter(entity.arguments(), ',');

            return new VillageTransport(
                conquestService,
                mapService,
                splitter.nextInt(),
                new Position(splitter.nextNonNegativeInt(), splitter.nextNonNegativeInt())
            );
        }
    }
}
