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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.characteristic;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Reset the characteristics of the player for free, like the "Fée Risette" of Incarnam
 * All the base characteristics are reset (including the scrolls), and the boost points of all the levels are given back
 * The action can be limited to a maximal level : the response is not displayed to the higher level players
 *
 * Usage: RESET_STATS with the maximal level as argument, like "30", or without argument for no limit
 */
public final class ResetCharacteristics implements Action {
    private final int maxLevel;
    private final @NonNegative int pointsPerLevel;

    /**
     * @param maxLevel The maximal level of the player, or 0 for no limit
     * @param pointsPerLevel Number of boost points given per level
     */
    public ResetCharacteristics(int maxLevel, @NonNegative int pointsPerLevel) {
        this.maxLevel = maxLevel;
        this.pointsPerLevel = pointsPerLevel;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return maxLevel <= 0 || player.player().properties().experience().level() <= maxLevel;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        final int level = player.player().properties().experience().level();

        player.player().properties().characteristics().reset((level - 1) * pointsPerLevel);
    }

    public int maxLevel() {
        return maxLevel;
    }

    public static final class Factory implements ActionFactory {
        private final GameConfiguration.PlayerConfiguration configuration;

        public Factory(GameConfiguration.PlayerConfiguration configuration) {
            this.configuration = configuration;
        }

        @Override
        public String type() {
            return "RESET_STATS";
        }

        @Override
        public Action create(ResponseAction entity) {
            final String arguments = entity.arguments().trim();

            return new ResetCharacteristics(
                arguments.isEmpty() ? 0 : Integer.parseInt(arguments),
                configuration.characteristicPointsOnLevelUp()
            );
        }
    }
}
