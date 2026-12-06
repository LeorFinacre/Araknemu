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

package fr.quatrevieux.araknemu.game.quest;

import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * The quests started by a player, in the order of start
 */
public final class PlayerQuests {
    private final Map<Integer, GameQuest> quests = new LinkedHashMap<>();
    private Set<Integer> validatedOnTalk = new HashSet<>();

    public synchronized Collection<GameQuest> all() {
        return Collections.unmodifiableCollection(quests.values());
    }

    public synchronized @Nullable GameQuest get(int questId) {
        return quests.get(questId);
    }

    public synchronized boolean has(int questId) {
        return quests.containsKey(questId);
    }

    /**
     * Check if the quest can be started : never started, or finished and repeatable after its delay
     */
    public synchronized boolean canStart(int questId) {
        final GameQuest quest = quests.get(questId);

        return quest == null || quest.restartable();
    }

    synchronized void add(GameQuest quest) {
        quests.put(quest.id(), quest);
    }

    synchronized @Nullable GameQuest remove(int questId) {
        return quests.remove(questId);
    }

    /**
     * Check if the objective has been validated when the player started to talk with the current npc
     * Allows the npc to display a specific question
     */
    public synchronized boolean validatedOnTalk(int objectiveId) {
        return validatedOnTalk.contains(objectiveId);
    }

    synchronized void setValidatedOnTalk(Set<Integer> objectives) {
        validatedOnTalk = objectives;
    }
}
