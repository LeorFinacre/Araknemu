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
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.player.spouse.MarriageService;
import fr.quatrevieux.araknemu.network.game.out.info.Information;

/**
 * Pay the priest to break the marriage
 */
public final class Divorce implements Action {
    private final MarriageService service;

    public Divorce(MarriageService service) {
        this.service = service;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return player.player().properties().spouse().married() && player.inventory().kamas() >= MarriageService.DIVORCE_COST;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        player.inventory().removeKamas(MarriageService.DIVORCE_COST);
        player.send(Information.kamasLost(MarriageService.DIVORCE_COST));
        service.divorce(player.player());
    }

    public static final class Factory implements ActionFactory {
        private final MarriageService service;

        public Factory(MarriageService service) {
            this.service = service;
        }

        @Override
        public String type() {
            return "DIVORCE";
        }

        @Override
        public Action create(ResponseAction entity) {
            return new Divorce(service);
        }
    }
}
