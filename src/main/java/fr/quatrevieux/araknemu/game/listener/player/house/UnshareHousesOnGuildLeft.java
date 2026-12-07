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

package fr.quatrevieux.araknemu.game.listener.player.house;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.exploration.house.GuildHouseService;
import fr.quatrevieux.araknemu.game.guild.event.GuildLeft;
import fr.quatrevieux.araknemu.game.player.GamePlayer;

/**
 * Stop sharing the houses of the player with its guild when it leaves the guild
 */
public final class UnshareHousesOnGuildLeft implements Listener<GuildLeft> {
    private final GamePlayer player;
    private final GuildHouseService service;

    public UnshareHousesOnGuildLeft(GamePlayer player, GuildHouseService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    public void on(GuildLeft event) {
        service.unshareAll(event.guild().id(), player.account().id());
    }

    @Override
    public Class<GuildLeft> event() {
        return GuildLeft.class;
    }
}
