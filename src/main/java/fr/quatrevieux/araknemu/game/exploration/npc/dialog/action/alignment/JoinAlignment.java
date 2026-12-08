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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.alignment;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;

/**
 * Join an alignment : the honor and dishonor points are reset, and the PvP mode is disabled
 * The response is not available if the player already belongs to this alignment
 *
 * Arguments: the alignment id (0 for neutral, 1 for Bontarian, 2 for Brakmarian, 3 for Mercenary)
 */
public final class JoinAlignment implements Action {
    private final Alignment side;

    public JoinAlignment(Alignment side) {
        this.side = side;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return player.player().properties().alignment().side() != side;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        final PlayerAlignment alignment = player.player().properties().alignment();

        alignment.change(side);
    }

    public static final class Factory implements ActionFactory {
        @Override
        public String type() {
            return "ALIGNMENT";
        }

        @Override
        public Action create(ResponseAction entity) {
            final int id = Integer.parseInt(entity.arguments().trim());

            if (id < 0 || id >= Alignment.values().length - 1) {
                throw new IllegalArgumentException("Invalid alignment " + entity.arguments());
            }

            return new JoinAlignment(Alignment.byId(id));
        }
    }
}
