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
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The quests started by a player, in the order of start
 */
public final class PlayerQuests {
    private final Map<Integer, GameQuest> quests = new LinkedHashMap<>();

    public synchronized Collection<GameQuest> all() {
        return Collections.unmodifiableCollection(quests.values());
    }

    public synchronized @Nullable GameQuest get(int questId) {
        return quests.get(questId);
    }

    public synchronized boolean has(int questId) {
        return quests.containsKey(questId);
    }

    synchronized void add(GameQuest quest) {
        quests.put(quest.id(), quest);
    }

    synchronized @Nullable GameQuest remove(int questId) {
        return quests.remove(questId);
    }
}
