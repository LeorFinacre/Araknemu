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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.reward;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.checkerframework.checker.index.qual.Positive;

/**
 * Take kamas from the player, like the price of an item sold by a dialog answer
 * The response is available only if the player has enough kamas
 *
 * Arguments : the kamas
 */
public final class TakeKamas implements Action {
    /**
     * Information message (Im) : kamas lost by the player
     */
    private static final int MESSAGE_LOST = 46;

    private final @Positive int kamas;

    public TakeKamas(@Positive int kamas) {
        this.kamas = kamas;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return player.inventory().kamas() >= kamas;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        player.inventory().removeKamas(kamas);
        player.send(new Information(MESSAGE_LOST, kamas));
    }

    public static final class Factory implements ActionFactory {
        @Override
        public String type() {
            return "REM_KAMAS";
        }

        @Override
        public Action create(ResponseAction entity) {
            final int kamas = Integer.parseInt(entity.arguments().trim());

            if (kamas <= 0) {
                throw new IllegalArgumentException("The kamas to take must be positive");
            }

            return new TakeKamas(kamas);
        }
    }
}
