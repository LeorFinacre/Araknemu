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

package fr.quatrevieux.araknemu.game.exploration.interaction.action;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;

/**
 * Start an interaction (ex: a dialog) once the pending game actions are terminated
 *
 * Cell actions are performed at the end of the move, while the move is still the current game action :
 * starting an interaction at this moment fails because the player is busy.
 * Pushing this action on the queue starts the interaction just after the move.
 */
public final class StartInteraction implements Action {
    private final ExplorationPlayer player;
    private final Interaction interaction;

    public StartInteraction(ExplorationPlayer player, Interaction interaction) {
        this.player = player;
        this.interaction = interaction;
    }

    @Override
    public void start(ActionQueue queue) {
        if (!player.interactions().busy()) {
            player.interactions().start(interaction);
        }
    }

    @Override
    public ExplorationPlayer performer() {
        return player;
    }

    @Override
    public ActionType type() {
        return ActionType.NONE;
    }

    @Override
    public Object[] arguments() {
        return new Object[0];
    }
}
