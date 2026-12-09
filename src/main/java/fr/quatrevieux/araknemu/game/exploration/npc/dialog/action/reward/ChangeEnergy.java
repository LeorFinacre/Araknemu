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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.reward;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Add or remove energy points of the player
 * If the energy reaches 0, the player becomes a tomb (like the Incarnam quest 190)
 *
 * Arguments : the energy points, negative to remove them
 * Example : "-10000" to kill the player, "10000" to recover all the energy
 */
public final class ChangeEnergy implements Action {
    private final EnergyService service;
    private final @NonNegative int points;
    private final boolean lose;

    public ChangeEnergy(EnergyService service, int points) {
        this.service = service;
        this.points = Math.max(points, Math.max(-points, 0));
        this.lose = points < 0;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return player.player().properties().energy().alive();
    }

    @Override
    public void apply(ExplorationPlayer player) {
        if (lose) {
            service.lose(player.player(), points);
        } else {
            service.recover(player.player(), points);
        }
    }

    public static final class Factory implements ActionFactory {
        private final EnergyService service;

        public Factory(EnergyService service) {
            this.service = service;
        }

        @Override
        public String type() {
            return "ENERGY";
        }

        @Override
        public Action create(ResponseAction entity) {
            return new ChangeEnergy(service, Integer.parseInt(entity.arguments().trim()));
        }
    }
}
