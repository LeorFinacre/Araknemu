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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.alignment;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.conquest.prison.PrisonService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;

/**
 * Leave the prison of the enemy city when the sentence is over
 * The player is teleported to its save position
 *
 * Usage: PRISON_LEAVE (no arguments)
 */
public final class LeavePrison implements Action {
    private final PrisonService service;

    public LeavePrison(PrisonService service) {
        this.service = service;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return service.canLeave(player.player());
    }

    @Override
    public void apply(ExplorationPlayer player) {
        service.leave(player);
    }

    public static final class Factory implements ActionFactory {
        private final PrisonService service;

        public Factory(PrisonService service) {
            this.service = service;
        }

        @Override
        public String type() {
            return "PRISON_LEAVE";
        }

        @Override
        public Action create(ResponseAction entity) {
            return new LeavePrison(service);
        }
    }
}
