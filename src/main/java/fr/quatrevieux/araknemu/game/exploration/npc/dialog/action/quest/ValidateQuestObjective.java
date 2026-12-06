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

import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.ArrayList;
import java.util.List;

/**
 * Validate a quest objective, like going to see a NPC, or bringing items to a NPC
 * The response is available only if the objective is part of the current step of a started quest, and not yet validated
 *
 * For the objectives which require items (show or bring items), the player must have the items,
 * and the brought items are removed from the inventory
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
        if (service.pending(player.player(), objectiveId) == null) {
            return false;
        }

        final QuestObjective objective = service.objective(objectiveId);

        return objective == null || !requiresItems(objective) || quantity(player, itemId(objective)) >= requiredQuantity(objective);
    }

    @Override
    public void apply(ExplorationPlayer player) {
        if (!check(player)) {
            return;
        }

        final QuestObjective objective = service.objective(objectiveId);

        if (objective != null && objective.type() == QuestObjective.BRING_ITEM) {
            remove(player, itemId(objective), requiredQuantity(objective));
        }

        service.validate(player.player(), objectiveId);
    }

    private static boolean requiresItems(QuestObjective objective) {
        return objective.type() == QuestObjective.SHOW_ITEM || objective.type() == QuestObjective.BRING_ITEM;
    }

    /**
     * The item template of a show or bring objective (second parameter)
     */
    private static int itemId(QuestObjective objective) {
        return Integer.parseInt(parameter(objective, 1, "0"));
    }

    /**
     * The quantity of a show or bring objective (third parameter, 1 by default)
     */
    private static int requiredQuantity(QuestObjective objective) {
        return Math.max(Integer.parseInt(parameter(objective, 2, "1")), 1);
    }

    private static String parameter(QuestObjective objective, @NonNegative int index, String defaultValue) {
        final String[] parameters = objective.parameters();

        if (index >= parameters.length || parameters[index].trim().isEmpty()) {
            return defaultValue;
        }

        return parameters[index].trim();
    }

    private static int quantity(ExplorationPlayer player, int itemId) {
        int quantity = 0;

        for (InventoryEntry entry : player.player().inventory()) {
            if (entry.templateId() == itemId) {
                quantity += entry.quantity();
            }
        }

        return quantity;
    }

    private static void remove(ExplorationPlayer player, int itemId, int quantity) {
        final List<InventoryEntry> entries = new ArrayList<>();

        for (InventoryEntry entry : player.player().inventory()) {
            if (entry.templateId() == itemId) {
                entries.add(entry);
            }
        }

        int remaining = quantity;

        for (InventoryEntry entry : entries) {
            final int toRemove = Math.min(entry.quantity(), remaining);

            if (toRemove <= 0) {
                continue;
            }

            entry.remove(toRemove);
            remaining -= toRemove;

            if (remaining <= 0) {
                return;
            }
        }
    }

    public static final class Factory implements ActionFactory {
        private final QuestService service;

        public Factory(QuestService service) {
            this.service = service;
        }

        @Override
        public String type() {
            return "VALIDATE_QUEST_OBJECTIVE";
        }

        @Override
        public Action create(ResponseAction entity) {
            return new ValidateQuestObjective(service, Integer.parseInt(entity.arguments().trim()));
        }
    }
}
