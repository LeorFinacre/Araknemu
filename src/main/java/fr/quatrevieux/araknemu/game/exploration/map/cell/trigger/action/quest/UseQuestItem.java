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
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Use a quest item on an object of the map (like dropping a cake in a house) to validate a quest objective
 * The action is performed when the player clicks the object, and stops next to it
 *
 * If the player has the item and can validate the objective, one item is removed and the objective is validated
 * Otherwise, nothing is done
 *
 * Arguments of the trigger : "objectiveId,itemId"
 */
public final class UseQuestItem implements ClickableCellAction {
    public static final int ACTION_ID = 7;

    private final @NonNegative int cell;
    private final QuestService service;
    private final int objectiveId;
    private final int itemId;

    public UseQuestItem(@NonNegative int cell, QuestService service, int objectiveId, int itemId) {
        this.cell = cell;
        this.service = service;
        this.objectiveId = objectiveId;
        this.itemId = itemId;
    }

    @Override
    public void perform(ExplorationPlayer player) {
        if (PlayerConditions.quantity(player.player(), itemId) < 1 || !service.canComplete(player.player(), objectiveId)) {
            return;
        }

        for (InventoryEntry entry : player.player().inventory()) {
            if (entry.templateId() == itemId && entry.quantity() > 0) {
                entry.remove(1);
                player.send(ItemInformation.lost(1, itemId));
                break;
            }
        }

        service.complete(player.player(), objectiveId);
    }

    @Override
    public @NonNegative int cell() {
        return cell;
    }
}
