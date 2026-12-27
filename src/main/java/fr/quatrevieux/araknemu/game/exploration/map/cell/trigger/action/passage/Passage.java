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

import fr.arakne.utils.maps.constant.CellMovement;
import fr.arakne.utils.maps.serializer.CellData;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.network.game.out.game.ObjectFrame;
import fr.quatrevieux.araknemu.network.game.out.game.UpdateCells;
import org.apache.commons.lang3.ArrayUtils;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

/**
 * A passage which can be temporarily opened (i.e. a cave hidden by a rock)
 *
 * When opened, the objects are animated, and the passage cells become walkable.
 * After the open duration, the passage is closed : objects are animated again, and cells become non-walkable
 */
public final class Passage {
    /**
     * Frame of the object while opening the passage
     */
    public static final int FRAME_OPENING = 2;

    /**
     * Frame of the object when the passage is opened
     */
    public static final int FRAME_OPENED = 3;

    /**
     * Frame of the object while closing the passage
     */
    public static final int FRAME_CLOSING = 4;

    private final int[] objects;
    private final int[] cells;
    private final Duration duration;
    private final ScheduledExecutorService executor;
    private volatile Predicate<ExplorationMapCell> origin = cell -> true;

    private boolean opened = false;
    private @Nullable ScheduledFuture<?> closeTask;

    /**
     * @param objects Cells of the animated objects
     * @param cells Cells which are walkable only when the passage is opened
     * @param duration The open duration
     * @param executor Executor used to close the passage
     */
    public Passage(int[] objects, int[] cells, Duration duration, ScheduledExecutorService executor) {
        this.objects = objects;
        this.cells = cells;
        this.duration = duration;
        this.executor = executor;
    }

    /**
     * Open the passage
     * If the passage is already opened, nothing is done
     *
     * @param map The map of the passage
     *
     * @return true if the passage has been opened, or false if it's already opened
     */
    public synchronized boolean open(ExplorationMap map) {
        if (opened) {
            return false;
        }

        opened = true;

        // Cells must be updated before objects frames : the client redraws updated cells, which resets the objects frames
        map.send(cellsUpdate(map));

        for (int object : objects) {
            map.send(new ObjectFrame(object, FRAME_OPENING));
        }

        closeTask = executor.schedule(() -> close(map), duration.toMillis(), TimeUnit.MILLISECONDS);

        return true;
    }

    /**
     * Close the passage
     * If the passage is already closed, nothing is done
     *
     * @param map The map of the passage
     */
    public synchronized void close(ExplorationMap map) {
        if (!opened) {
            return;
        }

        opened = false;

        final ScheduledFuture<?> closeTask = this.closeTask;

        if (closeTask != null) {
            closeTask.cancel(false);
            this.closeTask = null;
        }

        map.send(cellsUpdate(map));

        for (int object : objects) {
            map.send(new ObjectFrame(object, FRAME_CLOSING));
        }
    }

    /**
     * Check if the passage is opened
     */
    public synchronized boolean opened() {
        return opened;
    }

    /**
     * Check if the given cell is locked by the passage
     *
     * @param cell The cell id to check
     *
     * @return true if the cell is a passage cell, and the passage is closed
     */
    public synchronized boolean locks(int cell) {
        return !opened && ArrayUtils.contains(cells, cell);
    }

    /**
     * Check if the given cell is made walkable by the passage
     *
     * @param cell The cell id to check
     *
     * @return true if the cell is a passage cell, and the passage is opened
     */
    public synchronized boolean opens(int cell) {
        return opened && ArrayUtils.contains(cells, cell);
    }

    /**
     * Make the passage one way : when opened, the cells are walkable only by the players coming from the given cells
     * (i.e. the bars of a prison, which let the prisoners go out, but forbid to enter)
     *
     * @param origin Check the cell where the player starts its move
     *
     * @return The passage instance
     */
    public Passage oneWay(Predicate<ExplorationMapCell> origin) {
        this.origin = origin;

        return this;
    }

    /**
     * Check if a player can cross the opened passage when it starts its move from the given cell
     *
     * @param from The cell where the player starts its move
     */
    public boolean allows(ExplorationMapCell from) {
        return origin.test(from);
    }

    /**
     * Get packets to send to a player which join the map, to display the current passage state
     *
     * @param map The map of the passage
     */
    public synchronized Collection<Object> packets(ExplorationMap map) {
        final Collection<Object> packets = new ArrayList<>();

        // Cells must be updated before objects frames : the client redraws updated cells, which resets the objects frames
        if (cells.length > 0) {
            packets.add(cellsUpdate(map));
        }

        if (opened) {
            for (int object : objects) {
                packets.add(new ObjectFrame(object, FRAME_OPENED));
            }
        }

        return packets;
    }

    /**
     * Create the packet for update walkable state of the passage cells, depending on the passage state
     */
    private UpdateCells cellsUpdate(ExplorationMap map) {
        final CellData[] mapCells = map.template().cells();
        final UpdateCells.Data[] data = new UpdateCells.Data[cells.length];

        for (int i = 0; i < cells.length; ++i) {
            final int cell = cells[i];
            CellMovement movement = CellMovement.NOT_WALKABLE;

            if (opened) {
                movement = cell >= 0 && cell < mapCells.length && mapCells[cell].movement().walkable()
                    ? mapCells[cell].movement()
                    : CellMovement.DEFAULT
                ;
            }

            data[i] = UpdateCells.Data.fromProperties(cell, false, UpdateCells.MOVEMENT.set(movement));
        }

        return new UpdateCells(data);
    }
}
