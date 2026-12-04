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

package fr.quatrevieux.araknemu.game.handler.guild;

import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildCreationDialog;
import fr.quatrevieux.araknemu.network.game.in.guild.LeaveGuildCreation;
import fr.quatrevieux.araknemu.network.game.out.guild.CloseGuildCreation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CancelGuildCreationTest extends GuildHandlerTestCase {
    @Test
    void success() throws Exception {
        player.interactions().start(new GuildCreationDialog(player, service));

        handlePacket(new LeaveGuildCreation());

        requestStack.assertLast(new CloseGuildCreation());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void withoutDialog() {
        assertThrows(IllegalArgumentException.class, () -> handlePacket(new LeaveGuildCreation()));
    }
}
