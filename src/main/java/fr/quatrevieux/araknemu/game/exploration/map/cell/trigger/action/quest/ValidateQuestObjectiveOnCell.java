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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.quest;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Validate a quest objective when the player stops on the cell (i.e. "find a breach on the gears of the gate of Brakmar")
 * Nothing is done if the objective cannot be completed (quest not started, other step, or already validated)
 *
 * Arguments: the quest objective id. Example: "1490"
 */
public final class ValidateQuestObjectiveOnCell implements CellAction {
    public static final int ACTION_ID = 5;

    private final @NonNegative int cell;
    private final QuestService service;
    private final int objectiveId;

    public ValidateQuestObjectiveOnCell(@NonNegative int cell, QuestService service, int objectiveId) {
        this.cell = cell;
        this.service = service;
        this.objectiveId = objectiveId;
    }

    @Override
    public void perform(ExplorationPlayer player) {
        if (service.canComplete(player.player(), objectiveId)) {
            service.complete(player.player(), objectiveId);
        }
    }

    @Override
    public @NonNegative int cell() {
        return cell;
    }
}
