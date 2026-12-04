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

package fr.quatrevieux.araknemu.game.handler.party;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildCreationDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.party.PartyInvitedDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.party.PartyInviterDialog;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.in.party.PartyInvitationRequest;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.party.PartyInvitationError;
import fr.quatrevieux.araknemu.network.game.out.party.PartyInvitationSent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class InviteInPartyTest extends PartyHandlerTestCase {
    @Test
    void success() throws Exception {
        ExplorationPlayer other = makeOtherExplorationPlayer();

        handlePacket(new PartyInvitationRequest("Other"));

        requestStack.assertLast(new PartyInvitationSent("Bob", "Other"));
        stackOf(other.player()).assertLast(new PartyInvitationSent("Bob", "Other"));
        assertNotNull(player.interactions().get(PartyInviterDialog.class));
        assertNotNull(other.interactions().get(PartyInvitedDialog.class));
    }

    @Test
    void successFromAMemberOfAnExistingParty() throws Exception {
        ExplorationPlayer other = makeOtherExplorationPlayer();
        service.join(makeSimpleGamePlayer(10), player.player());
        requestStack.clear();

        handlePacket(new PartyInvitationRequest("Other"));

        requestStack.assertLast(new PartyInvitationSent("Bob", "Other"));
        assertNotNull(other.interactions().get(PartyInvitedDialog.class));
    }

    @Test
    void unknownPlayer() throws Exception {
        handlePacket(new PartyInvitationRequest("NotFound"));

        requestStack.assertLast(PartyInvitationError.notFound("NotFound"));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void self() throws Exception {
        handlePacket(new PartyInvitationRequest("Bob"));

        requestStack.assertLast(Error.cantDoOnCurrentState());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void targetNotExploring() throws Exception {
        makeOtherPlayer();

        handlePacket(new PartyInvitationRequest("Other"));

        requestStack.assertLast(Error.cantDoOnCurrentState());
    }

    @Test
    void targetAlreadyInParty() throws Exception {
        ExplorationPlayer other = makeOtherExplorationPlayer();
        service.join(makeSimpleGamePlayer(10), other.player());

        handlePacket(new PartyInvitationRequest("Other"));

        requestStack.assertLast(PartyInvitationError.alreadyInParty());
        assertFalse(player.interactions().interacting());
        assertFalse(other.interactions().interacting());
    }

    @Test
    void partyFull() throws Exception {
        setConfigValue("party.maxMembers", "2");
        makeOtherExplorationPlayer();

        GamePlayer member = makeSimpleGamePlayer(10);
        service.join(player.player(), member);
        requestStack.clear();

        handlePacket(new PartyInvitationRequest("Other"));

        requestStack.assertLast(PartyInvitationError.full());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void targetBusy() throws Exception {
        ExplorationPlayer other = makeOtherExplorationPlayer();
        other.interactions().start(new GuildCreationDialog(other, container.get(GuildService.class)));

        handlePacket(new PartyInvitationRequest("Other"));

        requestStack.assertLast(Error.cantDoOnCurrentState());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void selfBusy() throws Exception {
        makeOtherExplorationPlayer();
        player.interactions().start(new GuildCreationDialog(player, container.get(GuildService.class)));
        requestStack.clear();

        handlePacket(new PartyInvitationRequest("Other"));

        requestStack.assertLast(Error.cantDoOnCurrentState());
    }
}
