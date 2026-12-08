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
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.util.Asserter;

/**
 * Pay the Amakna administration to leave Bonta or Brakmar, and become neutral
 *
 * The response is available only for a Bontarian or Brakmarian player of the given grade, without dishonor,
 * whose alignment did not change during the last {@link PlayerAlignment#CHANGE_DELAY_DAYS} days, and who can pay {@link PlayerAlignment#neutralCost()}
 *
 * Arguments: the grade of the player (one response per grade, with its own cost)
 */
public final class BecomeNeutral implements Action {
    private final int grade;

    public BecomeNeutral(int grade) {
        this.grade = grade;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        final PlayerAlignment alignment = player.player().properties().alignment();
        final Alignment side = alignment.side();

        if (side != Alignment.BONTARIAN && side != Alignment.BRAKMARIAN) {
            return false;
        }

        if (alignment.grade() != grade || alignment.dishonor() > 0) {
            return false;
        }

        return alignment.daysSinceLastChange() >= PlayerAlignment.CHANGE_DELAY_DAYS
            && player.inventory().kamas() >= alignment.neutralCost()
        ;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        final PlayerAlignment alignment = player.player().properties().alignment();
        final long cost = alignment.neutralCost();

        if (cost > 0) {
            player.inventory().removeKamas(Asserter.castPositive(cost));
            player.send(Information.kamasLost(cost));
        }

        alignment.change(Alignment.NEUTRAL);
    }

    public static final class Factory implements ActionFactory {
        @Override
        public String type() {
            return "NEUTRAL";
        }

        @Override
        public Action create(ResponseAction entity) {
            return new BecomeNeutral(Integer.parseInt(entity.arguments().trim()));
        }
    }
}
