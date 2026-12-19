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

import fr.quatrevieux.araknemu.game.condition.PlayerConditions;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.ClickableCellAction;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Search an object of the map (like a pile of barrels) with an equipped tool, to find a quest item
 * The action is performed when the player clicks the object, and stops next to it
 *
 * Without the tool equipped, the error "missing item" is displayed
 * With the tool, the quest item is given if the player is on the quest step (see {@link FindQuestItem})
 *
 * Arguments of the trigger : "stepId,itemId,toolItemId"
 */
public final class SearchWithTool implements ClickableCellAction {
    public static final int ACTION_ID = 6;
    public static final int MISSING_ITEM_ERROR = 4;

    private final FindQuestItem action;
    private final int toolItemId;

    public SearchWithTool(FindQuestItem action, int toolItemId) {
        this.action = action;
        this.toolItemId = toolItemId;
    }

    @Override
    public void perform(ExplorationPlayer player) {
        if (!PlayerConditions.equipped(player.player(), toolItemId)) {
            player.send(new Error(MISSING_ITEM_ERROR));
            return;
        }

        action.perform(player);
    }

    @Override
    public @NonNegative int cell() {
        return action.cell();
    }
}
