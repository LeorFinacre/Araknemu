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

package fr.quatrevieux.araknemu.game.exploration.interactive;

import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.network.game.out.game.ObjectFrame;
import org.apache.commons.lang3.ArrayUtils;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * Interactive object placed on a map cell (i.e. a well)
 * The object state is shared by all players of the map
 */
public final class InteractiveObject {
    /**
     * The object is available (i.e. full well)
     */
    public static final int STATE_AVAILABLE = 1;

    /**
     * The object is currently used (i.e. emptying well)
     */
    public static final int STATE_IN_USE = 2;

    /**
     * The object has been used, and is waiting for respawn (i.e. empty well)
     */
    public static final int STATE_USED = 3;

    /**
     * Static frame of a used object (i.e. cut tree), without the use animation
     * Displayed to the players who join the map after the use
     */
    public static final int STATE_EMPTY = 4;

    /**
     * The object respawns (i.e. filling well)
     */
    public static final int STATE_RESPAWNING = 5;

    private final ExplorationMapCell cell;
    private final InteractiveObjectTemplate template;
    private final ScheduledExecutorService executor;

    private int state = STATE_AVAILABLE;
    private boolean interactive = true;

    public InteractiveObject(ExplorationMapCell cell, InteractiveObjectTemplate template, ScheduledExecutorService executor) {
        this.cell = cell;
        this.template = template;
        this.executor = executor;
    }

    /**
     * The cell which contains the object
     */
    public ExplorationMapCell cell() {
        return cell;
    }

    /**
     * The map which contains the object
     */
    public ExplorationMap map() {
        return cell.map();
    }

    public InteractiveObjectTemplate template() {
        return template;
    }

    /**
     * Check if the skill can be used on this object
     *
     * @param skillId The skill id
     */
    public boolean hasSkill(int skillId) {
        return ArrayUtils.contains(template.skills(), skillId);
    }

    /**
     * Get the current state (i.e. frame) of the object
     */
    public synchronized int state() {
        return state;
    }

    /**
     * Check if the object can be used by a player
     */
    public synchronized boolean interactive() {
        return interactive;
    }

    /**
     * Check if the object is available, i.e. not used and interactive
     */
    public synchronized boolean available() {
        return state == STATE_AVAILABLE && interactive;
    }

    /**
     * Start using the object : the object becomes non-interactive, and its state is changed
     * This method is atomic : only one player can use the object at the same time
     *
     * @param state The new state
     *
     * @return true if the object was available and is now used, or false if the object is not available
     */
    public synchronized boolean use(int state) {
        if (!available()) {
            return false;
        }

        change(state, false);

        return true;
    }

    /**
     * Change the object state, and send the new state to the map
     *
     * @param state The new state
     * @param interactive Does the object can be used ?
     */
    public synchronized void change(int state, boolean interactive) {
        this.state = state;
        this.interactive = interactive;

        cell.map().send(new ObjectFrame(cell.id(), state, interactive));
    }

    /**
     * Reset the object to the available state
     *
     * @param frame The frame to display on the client (i.e. the respawn animation)
     */
    public synchronized void reset(int frame) {
        state = STATE_AVAILABLE;
        interactive = true;

        cell.map().send(new ObjectFrame(cell.id(), frame, true));
    }

    /**
     * Reset the object to the available state after the template respawn delay
     * The delay is a random value between the respawn and the max respawn delays of the template
     *
     * @param frame The frame to display on the client when the object respawns
     */
    public void respawn(int frame) {
        final int min = template.respawn();
        final int max = template.respawnMax();
        final long delay = max > min ? ThreadLocalRandom.current().nextLong(min, max + 1L) : min;

        executor.schedule(() -> reset(frame), delay, TimeUnit.MILLISECONDS);
    }

    /**
     * Execute a task after a delay
     *
     * @param task The task to execute
     * @param delay The delay in milliseconds
     */
    public void schedule(Runnable task, long delay) {
        executor.schedule(task, delay, TimeUnit.MILLISECONDS);
    }

    /**
     * Get the packet for display the current object state to a player who joins the map
     * The used state is displayed with its static frame, to not replay the use animation (like a falling tree)
     */
    public synchronized ObjectFrame frame() {
        return new ObjectFrame(cell.id(), state == STATE_USED ? STATE_EMPTY : state, interactive);
    }
}
