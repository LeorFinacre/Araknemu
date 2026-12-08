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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.marriage;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.dialog.NpcDialog;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.player.spouse.MarriageService;
import fr.quatrevieux.araknemu.network.game.out.info.Error;

/**
 * Start the wedding ceremony with the priest
 * The response is displayed only to the players who are not married
 */
public final class Marry implements Action {
    private final MarriageService service;

    public Marry(MarriageService service) {
        this.service = service;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return !player.player().properties().spouse().married();
    }

    @Override
    public void apply(ExplorationPlayer player) {
        final NpcDialog dialog = player.interactions().get(NpcDialog.class);
        final int priest = dialog.npc().id();

        dialog.stop();

        if (!service.start(player, priest)) {
            player.send(Error.cantDoOnCurrentState());
        }
    }

    public static final class Factory implements ActionFactory {
        private final MarriageService service;

        public Factory(MarriageService service) {
            this.service = service;
        }

        @Override
        public String type() {
            return "MARRY";
        }

        @Override
        public Action create(ResponseAction entity) {
            return new Marry(service);
        }
    }
}
