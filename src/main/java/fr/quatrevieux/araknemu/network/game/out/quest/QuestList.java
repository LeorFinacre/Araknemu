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

package fr.quatrevieux.araknemu.network.game.out.quest;

import fr.quatrevieux.araknemu.game.quest.GameQuest;

import java.util.Collection;

/**
 * The quests of the player, for the quests book
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Quests.as
 */
public final class QuestList {
    private final Collection<GameQuest> quests;

    public QuestList(Collection<GameQuest> quests) {
        this.quests = quests;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("QL");
        int order = 0;

        for (GameQuest quest : quests) {
            sb.append('|').append(quest.id()).append(';').append(quest.finished() ? 1 : 0).append(';').append(++order);
        }

        return sb.toString();
    }
}
