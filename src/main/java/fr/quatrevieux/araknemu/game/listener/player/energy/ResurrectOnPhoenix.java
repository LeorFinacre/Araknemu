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

package fr.quatrevieux.araknemu.game.listener.player.energy;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.event.PlayerMoveFinished;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;

/**
 * Resurrect the ghosts which reach a phoenix statue
 * This listener is registered on the maps which contain a phoenix statue
 */
public final class ResurrectOnPhoenix implements Listener<PlayerMoveFinished> {
    private final EnergyService service;

    public ResurrectOnPhoenix(EnergyService service) {
        this.service = service;
    }

    @Override
    public void on(PlayerMoveFinished event) {
        final ExplorationPlayer player = event.player();

        if (!player.player().properties().energy().ghost()) {
            return;
        }

        if (service.isNearPhoenix(event.cell().map(), event.cell().id())) {
            service.resurrect(player);
        }
    }

    @Override
    public Class<PlayerMoveFinished> event() {
        return PlayerMoveFinished.class;
    }
}
