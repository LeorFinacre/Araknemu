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

package fr.quatrevieux.araknemu.game.listener.guild;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.guild.event.GuildJoined;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildStats;

/**
 * Send the guild information when the player joins a guild
 */
public final class SendGuildStats implements Listener<GuildJoined> {
    private final GamePlayer player;

    public SendGuildStats(GamePlayer player) {
        this.player = player;
    }

    @Override
    public void on(GuildJoined event) {
        player.send(new GuildStats(event.member()));
    }

    @Override
    public Class<GuildJoined> event() {
        return GuildJoined.class;
    }
}
