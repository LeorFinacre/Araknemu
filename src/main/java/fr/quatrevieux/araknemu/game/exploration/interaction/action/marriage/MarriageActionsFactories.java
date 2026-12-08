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

import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ExplorationActionRegistry;
import fr.quatrevieux.araknemu.game.player.spouse.MarriageService;

/**
 * Register the answers to the priest during the wedding ceremony
 */
public final class MarriageActionsFactories implements ExplorationActionRegistry.SelfRegisterable {
    private final MarriageService service;

    public MarriageActionsFactories(MarriageService service) {
        this.service = service;
    }

    @Override
    public void register(ExplorationActionRegistry factory) {
        factory.register(ActionType.MARRIAGE_ACCEPT, (player, action, arguments) -> new AnswerMarriage(player, service, true));
        factory.register(ActionType.MARRIAGE_REFUSE, (player, action, arguments) -> new AnswerMarriage(player, service, false));
    }
}
