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

import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildCreationDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildInvitedDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildInviterDialog;
import fr.quatrevieux.araknemu.network.game.in.guild.GuildInvitationRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildInvitationError;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildInvitationReceived;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildInvitationSent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class InviteInGuildTest extends GuildHandlerTestCase {
    @Test
    void success() throws Exception {
        createGuild();
        ExplorationPlayer other = makeOtherExplorationPlayer();

        handlePacket(new GuildInvitationRequest("Other"));

        requestStack.assertLast(new GuildInvitationSent("Other"));
        stackOf(other.player()).assertLast(new GuildInvitationReceived(player.id(), "Bob", "My Guild"));
        assertNotNull(player.interactions().get(GuildInviterDialog.class));
        assertNotNull(other.interactions().get(GuildInvitedDialog.class));
    }

    @Test
    void withoutGuild() throws Exception {
        ExplorationPlayer other = makeOtherExplorationPlayer();

        handlePacket(new GuildInvitationRequest("Other"));

        requestStack.assertLast(GuildInvitationError.notEnoughRights());
        assertFalse(player.interactions().interacting());
        assertFalse(other.interactions().interacting());
    }

    @Test
    void notEnoughRights() throws Exception {
        service.create(makeSimpleGamePlayer(5), "Other Guild", new GuildEmblem(4, 3, 2, 1)).join(player.player());
        makeOtherExplorationPlayer();

        handlePacket(new GuildInvitationRequest("Other"));

        requestStack.assertLast(GuildInvitationError.notEnoughRights());
    }

    @Test
    void unknownPlayer() throws Exception {
        createGuild();

        handlePacket(new GuildInvitationRequest("NotFound"));

        requestStack.assertLast(GuildInvitationError.unknown());
    }

    @Test
    void targetNotExploring() throws Exception {
        createGuild();
        makeOtherPlayer();

        handlePacket(new GuildInvitationRequest("Other"));

        requestStack.assertLast(GuildInvitationError.busy());
    }

    @Test
    void targetAlreadyInGuild() throws Exception {
        createGuild();
        ExplorationPlayer other = makeOtherExplorationPlayer();
        service.create(other.player(), "Other Guild", new GuildEmblem(4, 3, 2, 1));

        handlePacket(new GuildInvitationRequest("Other"));

        requestStack.assertLast(GuildInvitationError.alreadyInGuild());
    }

    @Test
    void targetBusy() throws Exception {
        createGuild();
        ExplorationPlayer other = makeOtherExplorationPlayer();
        other.interactions().start(new GuildCreationDialog(other, service));

        handlePacket(new GuildInvitationRequest("Other"));

        requestStack.assertLast(GuildInvitationError.busy());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void selfBusy() throws Exception {
        createGuild();
        makeOtherExplorationPlayer();
        player.interactions().start(new GuildCreationDialog(player, service));
        requestStack.clear();

        handlePacket(new GuildInvitationRequest("Other"));

        requestStack.assertLast(GuildInvitationError.busy());
    }
}
