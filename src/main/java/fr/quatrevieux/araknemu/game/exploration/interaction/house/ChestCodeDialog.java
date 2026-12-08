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
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.ChestService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.GameChest;
import fr.quatrevieux.araknemu.network.game.out.house.KeyCodeClosed;
import fr.quatrevieux.araknemu.network.game.out.house.KeyCodeResult;
import fr.quatrevieux.araknemu.network.game.out.house.OpenKeyCode;

/**
 * Dialog for enter the code of a house chest, or change it
 */
public final class ChestCodeDialog implements KeyCodeDialog {
    private final ExplorationPlayer player;
    private final GameChest chest;
    private final ChestService service;
    private final HouseCodeDialog.Mode mode;

    public ChestCodeDialog(ExplorationPlayer player, GameChest chest, ChestService service, HouseCodeDialog.Mode mode) {
        this.player = player;
        this.chest = chest;
        this.service = service;
        this.mode = mode;
    }

    @Override
    public ChestCodeDialog start() {
        player.send(new OpenKeyCode(mode == HouseCodeDialog.Mode.UNLOCK ? OpenKeyCode.TYPE_UNLOCK : OpenKeyCode.TYPE_CHANGE, HouseService.LOCK_CODE_LENGTH));

        return this;
    }

    @Override
    public void stop() {
        player.send(new KeyCodeClosed());
    }

    /**
     * Get the chest of the dialog
     */
    public GameChest chest() {
        return chest;
    }

    /**
     * Get the dialog mode
     */
    public HouseCodeDialog.Mode mode() {
        return mode;
    }

    /**
     * {@inheritDoc}
     *
     * On unlock mode, the chest is opened if the code is valid.
     * On change mode, the chest lock is changed.
     */
    @Override
    public void submit(String code) {
        player.interactions().remove();
        stop();

        if (mode == HouseCodeDialog.Mode.CHANGE) {
            player.send(new KeyCodeResult(service.lock(chest, player, code)));
            return;
        }

        if (chest.locked() && !chest.checkCode(code)) {
            player.send(new KeyCodeResult(false));
            return;
        }

        service.open(chest, player);
    }
}
