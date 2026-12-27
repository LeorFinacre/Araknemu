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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.event.GameStopped;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Store the passages of the maps
 */
public final class PassageService implements EventsSubscriber {
    private final ScheduledExecutorService executor;
    private final Map<Integer, Map<Integer, Passage>> passagesByMap = new ConcurrentHashMap<>();

    public PassageService(ScheduledExecutorService executor) {
        this.executor = executor;
    }

    /**
     * Get or create the passage opened by the given trigger cell
     *
     * @param map The map id
     * @param cell The trigger cell id
     * @param objects Cells of the animated objects
     * @param cells Cells which are walkable only when the passage is opened
     * @param duration The open duration
     *
     * @return The passage instance. If the passage already exists, it's returned without modification
     */
    public Passage register(int map, int cell, int[] objects, int[] cells, Duration duration) {
        return passagesByMap
            .computeIfAbsent(map, id -> new ConcurrentHashMap<>())
            .computeIfAbsent(cell, id -> new Passage(objects, cells, duration, executor))
        ;
    }

    /**
     * Check if the cell is locked by a closed passage
     *
     * @param map The map id
     * @param cell The cell id
     */
    public boolean locked(int map, int cell) {
        final Map<Integer, Passage> passages = passagesByMap.get(map);

        if (passages == null) {
            return false;
        }

        for (Passage passage : passages.values()) {
            if (passage.locks(cell)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Check if the cell is walkable, taking passages into account
     *
     * A cell of a closed passage is never walkable, and a cell of an opened passage is always walkable.
     * Other cells keep their walkable state from the map data.
     *
     * @param cell The cell to check
     */
    public boolean walkable(ExplorationMapCell cell) {
        return walkable(cell, null);
    }

    /**
     * Check if the cell is walkable for a player starting its move from the given cell, taking passages into account
     *
     * A cell of a closed passage is never walkable, and a cell of an opened passage is walkable
     * if the passage allows the origin of the move (see {@link Passage#allows(ExplorationMapCell)}).
     * Other cells keep their walkable state from the map data.
     *
     * @param cell The cell to check
     * @param from The cell where the move starts. If null, the origin is not checked
     */
    public boolean walkable(ExplorationMapCell cell, @Nullable ExplorationMapCell from) {
        final Map<Integer, Passage> passages = passagesByMap.get(cell.map().id());

        if (passages == null) {
            return cell.walkable();
        }

        for (Passage passage : passages.values()) {
            if (passage.locks(cell.id())) {
                return false;
            }

            if (passage.opens(cell.id())) {
                return from == null || passage.allows(from);
            }
        }

        return cell.walkable();
    }

    /**
     * Get packets to send to a player which join the map, to display passages state
     *
     * @param map The map
     */
    public Collection<Object> packets(ExplorationMap map) {
        final Map<Integer, Passage> passages = passagesByMap.get(map.id());

        if (passages == null) {
            return Collections.emptyList();
        }

        final Collection<Object> packets = new ArrayList<>();

        for (Passage passage : passages.values()) {
            packets.addAll(passage.packets(map));
        }

        return packets;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<GameStopped>() {
                @Override
                public void on(GameStopped event) {
                    executor.shutdownNow();
                }

                @Override
                public Class<GameStopped> event() {
                    return GameStopped.class;
                }
            },
        };
    }
}
