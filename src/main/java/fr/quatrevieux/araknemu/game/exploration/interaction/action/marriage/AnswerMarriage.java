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

package fr.quatrevieux.araknemu.game.exploration.interaction.action.marriage;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.Action;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionQueue;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.player.spouse.MarriageService;

/**
 * Answer of the player to the priest during the wedding ceremony
 */
public final class AnswerMarriage implements Action {
    private final ExplorationPlayer player;
    private final MarriageService service;
    private final boolean accept;

    public AnswerMarriage(ExplorationPlayer player, MarriageService service, boolean accept) {
        this.player = player;
        this.service = service;
        this.accept = accept;
    }

    @Override
    public void start(ActionQueue queue) {
        if (accept) {
            service.accept(player);
        } else {
            service.refuse(player);
        }
    }

    @Override
    public ExplorationPlayer performer() {
        return player;
    }

    @Override
    public ActionType type() {
        return accept ? ActionType.MARRIAGE_ACCEPT : ActionType.MARRIAGE_REFUSE;
    }

    @Override
    public Object[] arguments() {
        return new Object[0];
    }
}
