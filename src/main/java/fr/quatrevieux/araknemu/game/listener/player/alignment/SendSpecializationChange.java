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

package fr.quatrevieux.araknemu.game.listener.player.alignment;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.alignment.event.SpecializationChanged;
import fr.quatrevieux.araknemu.network.game.out.alignment.ChangeSpecialization;

/**
 * Send the new specialization when it changes (new alignment level or new order), with a message to the player
 */
public final class SendSpecializationChange implements Listener<SpecializationChanged> {
    private final GamePlayer player;

    public SendSpecializationChange(GamePlayer player) {
        this.player = player;
    }

    @Override
    public void on(SpecializationChanged event) {
        player.send(new ChangeSpecialization(event.specialization()));
    }

    @Override
    public Class<SpecializationChanged> event() {
        return SpecializationChanged.class;
    }
}
