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
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;

/**
 * Give experience to the player
 *
 * Arguments : the experience, fixed or depending on the player level (see {@link ScaledAmount})
 * Example : "1300,8000,18000/20" for the dopeul rewards
 */
public final class GiveExperience implements Action {
    private final ScaledAmount amount;

    public GiveExperience(ScaledAmount amount) {
        this.amount = amount;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return true;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        final GamePlayer gamePlayer = player.player();
        final long experience = amount.get(gamePlayer.properties().experience().level());

        if (experience > 0) {
            gamePlayer.properties().experience().add(experience);
            gamePlayer.send(ItemInformation.experienceEarned(experience));
        }
    }

    public static final class Factory implements ActionFactory {
        @Override
        public String type() {
            return "ADD_XP";
        }

        @Override
        public Action create(ResponseAction entity) {
            return new GiveExperience(ScaledAmount.parse(entity.arguments()));
        }
    }
}
