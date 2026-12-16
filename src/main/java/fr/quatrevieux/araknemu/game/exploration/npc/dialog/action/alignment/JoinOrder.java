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
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.game.player.alignment.order.AlignmentOrders;

/**
 * Join an order of the alignment of the player (ex: "Ordre du Coeur Vaillant")
 * The response is not available if the order is not one of the alignment of the player, or if it is already joined
 *
 * Arguments: the order id (key of A.o in the alignment lang file) : 2 to 4 for Bonta, 6 to 8 for Brakmar
 */
public final class JoinOrder implements Action {
    private final int order;

    public JoinOrder(int order) {
        this.order = order;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        final PlayerAlignment alignment = player.player().properties().alignment();

        return alignment.aligned()
            && AlignmentOrders.canJoin(alignment.side(), order)
            && alignment.order() != order
        ;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        player.player().properties().alignment().joinOrder(order);
    }

    public static final class Factory implements ActionFactory {
        @Override
        public String type() {
            return "JOIN_ORDER";
        }

        @Override
        public Action create(ResponseAction entity) {
            final int order = Integer.parseInt(entity.arguments().trim());

            if (AlignmentOrders.side(order) == null) {
                throw new IllegalArgumentException("Invalid order " + entity.arguments());
            }

            return new JoinOrder(order);
        }
    }
}
