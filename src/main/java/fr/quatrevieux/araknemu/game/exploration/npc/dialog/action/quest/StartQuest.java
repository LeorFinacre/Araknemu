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
import fr.quatrevieux.araknemu.game.quest.GameQuest;
import fr.quatrevieux.araknemu.game.quest.QuestService;

/**
 * Start a quest
 * The response is available only if the quest is not already started
 *
 * Arguments : the quest id, followed by ",ongoing" to keep the response available while the quest is not finished
 * (the quest is started only once, like for a fight which can be started again after a defeat)
 */
public final class StartQuest implements Action {
    private final QuestService service;
    private final int questId;
    private final boolean ongoing;
    private final boolean checkOnly;

    public StartQuest(QuestService service, int questId) {
        this(service, questId, false);
    }

    /**
     * @param ongoing Keep the response available while the quest is not finished
     */
    public StartQuest(QuestService service, int questId, boolean ongoing) {
        this(service, questId, ongoing, false);
    }

    /**
     * @param ongoing Keep the response available while the quest is not finished
     * @param checkOnly Only check if the quest can be started, without starting it (ex: the quest is started by the next question)
     */
    public StartQuest(QuestService service, int questId, boolean ongoing, boolean checkOnly) {
        this.service = service;
        this.questId = questId;
        this.ongoing = ongoing;
        this.checkOnly = checkOnly;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        if (service.quest(questId) == null) {
            return false;
        }

        final GameQuest quest = player.player().quests().get(questId);

        return quest == null || quest.restartable() || (ongoing && !quest.finished());
    }

    /**
     * Check if the quest can be started by the player (i.e. exists and not already started, or repeatable)
     * Unlike {@link StartQuest#check(ExplorationPlayer)}, an ongoing quest is never startable
     */
    public boolean startable(ExplorationPlayer player) {
        return service.quest(questId) != null && player.player().quests().canStart(questId);
    }

    @Override
    public void apply(ExplorationPlayer player) {
        if (!checkOnly && player.player().quests().canStart(questId)) {
            service.start(player.player(), questId);
        }
    }

    public static final class Factory implements ActionFactory {
        private final QuestService service;

        public Factory(QuestService service) {
            this.service = service;
        }

        @Override
        public String type() {
            return "START_QUEST";
        }

        @Override
        public Action create(ResponseAction entity) {
            // Arguments : questId[,ongoing][,check]
            final String[] arguments = entity.arguments().trim().split(",");
            boolean ongoing = false;
            boolean checkOnly = false;

            for (int i = 1; i < arguments.length; ++i) {
                ongoing |= "ongoing".equalsIgnoreCase(arguments[i].trim());
                checkOnly |= "check".equalsIgnoreCase(arguments[i].trim());
            }

            return new StartQuest(service, Integer.parseInt(arguments[0].trim()), ongoing, checkOnly);
        }
    }
}
