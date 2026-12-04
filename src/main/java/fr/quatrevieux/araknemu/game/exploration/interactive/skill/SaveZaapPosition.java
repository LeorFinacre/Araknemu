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

import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.waypoint.GameWaypoint;
import fr.quatrevieux.araknemu.game.exploration.waypoint.WaypointService;
import fr.quatrevieux.araknemu.network.game.out.info.Information;

/**
 * Save the position of the player on the zaap : the player will come back here after losing a fight
 */
public final class SaveZaapPosition implements Skill {
    public static final int SKILL_ID = 44;

    private final WaypointService service;

    public SaveZaapPosition(WaypointService service) {
        this.service = service;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        final GameWaypoint zaap = service.zaap(object.map().id());

        if (zaap == null) {
            return false;
        }

        player.player().setSavedPosition(new Position(zaap.mapId(), zaap.cell()));
        player.send(Information.positionSaved());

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
