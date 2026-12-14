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
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

/**
 * Validate quest objectives, like going to see a NPC, or bringing items to a NPC
 * The response is available only if all the objectives are pending (part of the current step of a started quest, and not yet validated)
 *
 * For the objectives which require items (show or bring items), the player must have the items,
 * and the brought items are removed from the inventory
 *
 * The objectives used by this action are not validated automatically when talking to the npc
 *
 * Arguments : the objective ids, separated by a comma (e.g. "951,952,953" to bring all the items of a step with a single response)
 */
public final class ValidateQuestObjective implements Action {
    private final QuestService service;
    private final int[] objectiveIds;

    public ValidateQuestObjective(QuestService service, int... objectiveIds) {
        this.service = service;
        this.objectiveIds = objectiveIds;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return objectiveIds.length > 0 && Arrays.stream(objectiveIds).allMatch(objectiveId -> service.canComplete(player.player(), objectiveId));
    }

    @Override
    public void apply(ExplorationPlayer player) {
        for (int objectiveId : objectiveIds) {
            service.complete(player.player(), objectiveId);
        }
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
            return new ValidateQuestObjective(
                service,
                Arrays.stream(StringUtils.split(entity.arguments(), ",")).map(String::trim).mapToInt(Integer::parseInt).toArray()
            );
        }
    }
}
