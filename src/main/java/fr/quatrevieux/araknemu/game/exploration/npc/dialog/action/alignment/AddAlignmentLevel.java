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

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.player.alignment.order.AlignmentOrders;
import org.checkerframework.checker.index.qual.Positive;

/**
 * Give alignment levels to the player (ex: reward of an alignment quest)
 * The level gives the specialization of the player in its order, up to the level 100
 * The response is not available if the player is not aligned, or if its alignment level is already the maximal one
 *
 * Arguments: the number of levels to add
 */
public final class AddAlignmentLevel implements Action {
    private final @Positive int levels;

    public AddAlignmentLevel(@Positive int levels) {
        this.levels = levels;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return player.player().properties().alignment().aligned()
            && player.player().properties().alignment().level() < AlignmentOrders.MAX_LEVEL
        ;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        player.player().properties().alignment().addLevel(levels);
    }

    public static final class Factory implements ActionFactory {
        @Override
        public String type() {
            return "ALIGNMENT_LEVEL";
        }

        @Override
        public Action create(ResponseAction entity) {
            final int levels = Integer.parseInt(entity.arguments().trim());

            if (levels <= 0) {
                throw new IllegalArgumentException("Invalid alignment levels " + entity.arguments());
            }

            return new AddAlignmentLevel(levels);
        }
    }
}
