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

package fr.quatrevieux.araknemu.game.listener.player.energy;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.energy.PlayerEnergy;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.out.ServerMessage;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Send the energy recovered while offline, and warn the player if his energy is low
 */
public final class SendEnergyOnGameJoined implements Listener<GameJoined> {
    private final GamePlayer player;
    private final @NonNegative int recovered;
    private final @NonNegative int lowThreshold;

    /**
     * @param player The player
     * @param recovered The energy points recovered while offline
     * @param lowThreshold Under this value, the player is warned
     */
    public SendEnergyOnGameJoined(GamePlayer player, @NonNegative int recovered, @NonNegative int lowThreshold) {
        this.player = player;
        this.recovered = recovered;
        this.lowThreshold = lowThreshold;
    }

    @Override
    public void on(GameJoined event) {
        final PlayerEnergy energy = player.properties().energy();

        if (recovered > 0) {
            player.send(Information.energyRecoveredByResting(recovered));
        }

        if (energy.alive() && energy.current() < lowThreshold) {
            player.send(ServerMessage.lowEnergy(energy.current()));
        }
    }

    @Override
    public Class<GameJoined> event() {
        return GameJoined.class;
    }
}
