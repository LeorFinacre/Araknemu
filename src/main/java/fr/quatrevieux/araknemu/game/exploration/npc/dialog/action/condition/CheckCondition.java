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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.condition;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.condition.PlayerCondition;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;

/**
 * Display the response only if the player condition is valid
 * The argument is a player condition, like the questions conditions
 */
public final class CheckCondition implements Action {
    private final PlayerCondition condition;

    public CheckCondition(PlayerCondition condition) {
        this.condition = condition;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return condition.check(player.player());
    }

    @Override
    public void apply(ExplorationPlayer player) {
        // Only a condition: nothing to do
    }

    public static final class Factory implements ActionFactory {
        private final ConditionParser parser;

        public Factory(ConditionParser parser) {
            this.parser = parser;
        }

        @Override
        public String type() {
            return "CONDITION";
        }

        @Override
        public Action create(ResponseAction entity) {
            return new CheckCondition(parser.parse(entity.arguments()));
        }
    }
}
