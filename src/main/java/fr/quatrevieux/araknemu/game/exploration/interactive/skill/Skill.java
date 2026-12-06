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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;

/**
 * A skill which can be used on an interactive object (i.e. draw water on a well)
 */
public interface Skill {
    /**
     * Animation value for playing the animation of the equipped tool (like the harvest animations)
     */
    public static final int TOOL_ANIMATION = -1;

    /**
     * The skill id, as defined in the client "skills" lang file
     */
    public int id();

    /**
     * Start using the skill on the object
     * The object state should be changed to mark it as used
     *
     * @param player The player
     * @param object The used object
     *
     * @return true if the skill has been started, or false if the object cannot be used
     */
    public boolean start(ExplorationPlayer player, InteractiveObject object);

    /**
     * The skill duration is elapsed : perform the skill effect
     *
     * @param player The player
     * @param object The used object
     */
    public void end(ExplorationPlayer player, InteractiveObject object);

    /**
     * The skill use is cancelled before its end : the object should be released
     *
     * @param player The player
     * @param object The used object
     */
    public void cancel(ExplorationPlayer player, InteractiveObject object);

    /**
     * Check if the skill is performed instantly, without action duration
     * An instant skill performs its effect on {@link Skill#start(ExplorationPlayer, InteractiveObject)} (e.g. open a dialog),
     * so no game action is sent to the map, and the end and cancel methods are never called
     */
    public default boolean instant() {
        return false;
    }

    /**
     * The duration of the skill animation, in milliseconds
     * By default, the duration of the interactive object template is used
     *
     * @param player The player who uses the skill
     * @param object The used object
     */
    public default int duration(ExplorationPlayer player, InteractiveObject object) {
        return object.template().duration();
    }

    /**
     * The animation played by the player during the skill action
     * By default, the animation of the interactive object template is used
     *
     * @param player The player who uses the skill
     * @param object The used object
     *
     * @return The animation id, or {@link Skill#TOOL_ANIMATION} to play the animation of the equipped tool
     */
    public default int animation(ExplorationPlayer player, InteractiveObject object) {
        return object.template().animation();
    }

    /**
     * The maximal distance, in cells, between the player and the object to use the skill
     * By default, the player must be on an adjacent cell
     *
     * @param player The player who uses the skill
     * @param object The used object
     */
    public default int range(ExplorationPlayer player, InteractiveObject object) {
        return 1;
    }
}
