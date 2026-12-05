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
 * Base type for skills performed instantly, like opening a dialog
 */
public abstract class AbstractInstantSkill implements Skill {
    @Override
    public final boolean instant() {
        return true;
    }

    @Override
    public final void end(ExplorationPlayer player, InteractiveObject object) {
        // Instant skill : nothing to do
    }

    @Override
    public final void cancel(ExplorationPlayer player, InteractiveObject object) {
        // Instant skill : nothing to do
    }
}
