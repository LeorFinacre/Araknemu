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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.waypoint.ZaapiDialog;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.waypoint.GameWaypoint;
import fr.quatrevieux.araknemu.game.exploration.waypoint.WaypointService;
import fr.quatrevieux.araknemu.game.player.alignment.DishonorSanction;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.waypoint.ZaapiUseError;

/**
 * Use a zaapi : open the zaapi dialog
 */
public final class OpenZaapi implements Skill {
    public static final int SKILL_ID = 157;

    private final WaypointService service;
    private final ExplorationMapService mapService;

    public OpenZaapi(WaypointService service, ExplorationMapService mapService) {
        this.service = service;
        this.mapService = mapService;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        final GameWaypoint zaapi = service.zaapi(object.map().id());

        if (zaapi == null || player.interactions().busy()) {
            return false;
        }

        final PlayerAlignment alignment = player.player().properties().alignment();

        if (alignment.sanctioned(DishonorSanction.ZAAPI)) {
            player.send(Error.dishonored());
            return false;
        }

        if (!WaypointService.canUseZaapi(alignment.side(), object.map().subArea().alignment())) {
            player.send(new ZaapiUseError());
            return false;
        }

        player.interactions().start(new ZaapiDialog(player, zaapi, service, mapService));

        return true;
    }

    @Override
    public int id() {
        return SKILL_ID;
    }

    @Override
    public boolean instant() {
        return true;
    }

    @Override
    public void end(ExplorationPlayer player, InteractiveObject object) {
        // Instant skill : nothing to do
    }

    @Override
    public void cancel(ExplorationPlayer player, InteractiveObject object) {
        // Instant skill : nothing to do
    }
}
