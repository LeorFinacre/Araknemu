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
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.game.exploration.event.MapJoined;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.quest.QuestService;

/**
 * Validate the "discover a map" and "discover a sub area" objectives when the player joins a map
 */
public final class ValidateMapObjectives implements Listener<MapJoined> {
    private final GamePlayer player;
    private final QuestService service;

    public ValidateMapObjectives(GamePlayer player, QuestService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    public void on(MapJoined event) {
        final ExplorationMap map = event.map();

        for (QuestObjective objective : service.pendingObjectives(player)) {
            final int target = QuestService.intParameter(objective, 0, -1);

            if (
                (objective.type() == QuestObjective.DISCOVER_MAP && target == map.id())
                || (objective.type() == QuestObjective.DISCOVER_AREA && target == map.subArea().id())
            ) {
                service.complete(player, objective.id());
            }
        }
    }

    @Override
    public Class<MapJoined> event() {
        return MapJoined.class;
    }
}
