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

package fr.quatrevieux.araknemu.game.exploration.interaction.house;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.network.game.out.house.KeyCodeClosed;
import fr.quatrevieux.araknemu.network.game.out.house.KeyCodeResult;
import fr.quatrevieux.araknemu.network.game.out.house.OpenKeyCode;

/**
 * Dialog for entering the code of a house
 * The code is used to enter a locked house, or to change the lock of the house
 */
public final class HouseCodeDialog implements Interaction {
    private final ExplorationPlayer player;
    private final GameHouse house;
    private final HouseService service;
    private final Mode mode;

    public HouseCodeDialog(ExplorationPlayer player, GameHouse house, HouseService service, Mode mode) {
        this.player = player;
        this.house = house;
        this.service = service;
        this.mode = mode;
    }

    @Override
    public HouseCodeDialog start() {
        player.send(new OpenKeyCode(mode == Mode.UNLOCK ? OpenKeyCode.TYPE_UNLOCK : OpenKeyCode.TYPE_CHANGE, HouseService.LOCK_CODE_LENGTH));

        return this;
    }

    @Override
    public void stop() {
        player.send(new KeyCodeClosed());
    }

    /**
     * Get the house of the dialog
     */
    public GameHouse house() {
        return house;
    }

    /**
     * Get the dialog mode
     */
    public Mode mode() {
        return mode;
    }

    /**
     * Submit the code entered by the player, and close the dialog
     *
     * On unlock mode, the player enters the house if the code is valid.
     * On change mode, the house lock is changed.
     *
     * @param code The entered code
     */
    public void submit(String code) {
        player.interactions().remove();
        stop();

        if (mode == Mode.CHANGE) {
            player.send(new KeyCodeResult(service.lock(house, player.player(), code)));
            return;
        }

        if (house.locked() && !house.checkCode(code)) {
            player.send(new KeyCodeResult(false));
            return;
        }

        service.enter(player, house);
    }

    public static enum Mode {
        /**
         * Enter the code to unlock the house
         */
        UNLOCK,

        /**
         * Change the code of the house
         */
        CHANGE,
    }
}
