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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.quest;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.quest.QuestService;

/**
 * Validate a quest objective, like going to see a NPC, or bringing items to a NPC
 * The response is available only if the objective is pending (part of the current step of a started quest, and not yet validated)
 *
 * For the objectives which require items (show or bring items), the player must have the items,
 * and the brought items are removed from the inventory
 *
 * The objectives used by this action are not validated automatically when talking to the npc
 *
 * Arguments : the objective id
 */
public final class ValidateQuestObjective implements Action {
    private final QuestService service;
    private final int objectiveId;

    public ValidateQuestObjective(QuestService service, int objectiveId) {
        this.service = service;
        this.objectiveId = objectiveId;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return service.canComplete(player.player(), objectiveId);
    }

    @Override
    public void apply(ExplorationPlayer player) {
        service.complete(player.player(), objectiveId);
    }

    public static final class Factory implements ActionFactory {
        private final QuestService service;

        public Factory(QuestService service) {
            this.service = service;
        }

        @Override
        public String type() {
            return "QUEST_OBJ";
        }

        @Override
        public Action create(ResponseAction entity) {
            return new ValidateQuestObjective(service, Integer.parseInt(entity.arguments().trim()));
        }
    }
}
