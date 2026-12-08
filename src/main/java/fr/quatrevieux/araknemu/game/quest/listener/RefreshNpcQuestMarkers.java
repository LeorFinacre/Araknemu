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

package fr.quatrevieux.araknemu.game.quest.listener;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;
import fr.quatrevieux.araknemu.game.quest.NpcQuestMarkers;
import fr.quatrevieux.araknemu.game.quest.event.QuestStateChanged;
import fr.quatrevieux.araknemu.network.game.out.game.SpriteExtraClip;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Refresh the quest markers of the npcs of the current map, when a quest of the player changes
 *
 * The extra clips are changed instead of sending the sprites again, because the client keeps the extra clip of an existing sprite
 */
public final class RefreshNpcQuestMarkers implements Listener<QuestStateChanged> {
    private final ExplorationPlayer player;
    private final NpcQuestMarkers markers;

    public RefreshNpcQuestMarkers(ExplorationPlayer player, NpcQuestMarkers markers) {
        this.player = player;
        this.markers = markers;
    }

    @Override
    public void on(QuestStateChanged event) {
        final ExplorationMap map = player.map();

        if (map == null) {
            return;
        }

        final Map<Integer, List<Integer>> npcsByClip = new TreeMap<>();

        for (GameNpc npc : markers.npcs(map)) {
            npcsByClip.computeIfAbsent(markers.extraClip(npc, player), clip -> new ArrayList<>()).add(npc.id());
        }

        for (Map.Entry<Integer, List<Integer>> entry : npcsByClip.entrySet()) {
            player.send(
                entry.getKey() == -1
                    ? SpriteExtraClip.remove(entry.getValue())
                    : SpriteExtraClip.add(entry.getKey(), entry.getValue())
            );
        }
    }

    @Override
    public Class<QuestStateChanged> event() {
        return QuestStateChanged.class;
    }
}
