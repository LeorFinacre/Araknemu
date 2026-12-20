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
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

/**
 * Find a quest item into a chest which does not belong to a house (i.e. the spy report of the Sram class quest)
 * The item is given only during the quest step, when the player does not already have it
 *
 * The chest cell is an interactive object, so the action is performed by the "open" skill, and not by a move
 *
 * Arguments: the quest step, the item template, and optionally the quantity (1 by default), separated by ",".
 * Example: "24,6779", or "703,537,10" to give 10 items
 *
 * @see fr.quatrevieux.araknemu.game.exploration.interactive.skill.OpenChest
 */
public final class FindQuestItem implements CellAction {
    public static final int ACTION_ID = 4;

    private final @NonNegative int cell;
    private final ItemService service;
    private final int stepId;
    private final int itemId;
    private final @Positive int quantity;

    public FindQuestItem(@NonNegative int cell, ItemService service, int stepId, int itemId) {
        this(cell, service, stepId, itemId, 1);
    }

    public FindQuestItem(@NonNegative int cell, ItemService service, int stepId, int itemId, @Positive int quantity) {
        this.cell = cell;
        this.service = service;
        this.stepId = stepId;
        this.itemId = itemId;
        this.quantity = quantity;
    }

    @Override
    public void perform(ExplorationPlayer player) {
        final GamePlayer current = player.player();

        if (PlayerConditions.quantity(current, itemId) > 0 || current.quests().all().stream().noneMatch(quest -> !quest.finished() && quest.stepId() == stepId)) {
            return;
        }

        player.inventory().add(service.create(itemId), quantity);
        player.send(ItemInformation.obtained(quantity, itemId));
    }

    @Override
    public @NonNegative int cell() {
        return cell;
    }
}
