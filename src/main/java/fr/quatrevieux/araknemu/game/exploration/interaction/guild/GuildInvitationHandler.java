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

package fr.quatrevieux.araknemu.game.exploration.interaction.guild;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.request.Invitation;
import fr.quatrevieux.araknemu.game.exploration.interaction.request.InvitationHandler;
import fr.quatrevieux.araknemu.game.exploration.interaction.request.RequestDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.request.TargetRequestDialog;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.GuildRight;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildInvitationAccepted;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildInvitationError;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildInvitationReceived;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildInvitationSent;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildJoinedMessage;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMembers;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Handle invitation of a player into a guild
 */
public final class GuildInvitationHandler implements InvitationHandler {
    private final GuildService service;

    public GuildInvitationHandler(GuildService service) {
        this.service = service;
    }

    @Override
    public boolean check(Invitation invitation) {
        final GameGuildMember inviter = inviter(invitation);

        if (inviter == null || !inviter.can(GuildRight.INVITE)) {
            invitation.initiator().send(GuildInvitationError.notEnoughRights());
            return false;
        }

        if (service.member(invitation.target().player()) != null) {
            invitation.initiator().send(GuildInvitationError.alreadyInGuild());
            return false;
        }

        if (invitation.target().interactions().busy()) {
            invitation.initiator().send(GuildInvitationError.busy());
            return false;
        }

        return true;
    }

    @Override
    public void acknowledge(Invitation invitation) {
        final GameGuildMember inviter = inviter(invitation);
        final ExplorationPlayer initiator = invitation.initiator();
        final ExplorationPlayer target = invitation.target();

        if (inviter == null) {
            return;
        }

        initiator.send(new GuildInvitationSent(target.player().name()));
        target.send(new GuildInvitationReceived(initiator.id(), initiator.player().name(), inviter.guild().name()));
    }

    @Override
    public void refuse(Invitation invitation, RequestDialog dialog) {
        if (dialog.self() == invitation.target()) {
            invitation.initiator().send(GuildInvitationError.refused(invitation.target().player().name()));
            invitation.target().send(GuildInvitationError.cancelled());
        } else {
            invitation.send(GuildInvitationError.cancelled());
        }
    }

    @Override
    public void accept(Invitation invitation, TargetRequestDialog dialog) {
        final GameGuildMember inviter = inviter(invitation);

        // The inviter has left the guild, or has lost its rights
        if (inviter == null || !inviter.can(GuildRight.INVITE)) {
            invitation.send(GuildInvitationError.cancelled());
            return;
        }

        final GameGuildMember member;

        try {
            member = inviter.guild().join(invitation.target().player());
        } catch (GuildException e) {
            invitation.initiator().send(GuildInvitationError.alreadyInGuild());
            invitation.target().send(GuildInvitationError.cancelled());
            return;
        }

        invitation.initiator().send(new GuildInvitationAccepted(member.name()));
        invitation.target().send(new GuildJoinedMessage());
        inviter.guild().send(new GuildMembers(member));
    }

    @Override
    public RequestDialog initiatorDialog(Invitation invitation) {
        return new GuildInviterDialog(invitation);
    }

    @Override
    public TargetRequestDialog targetDialog(Invitation invitation) {
        return new GuildInvitedDialog(invitation);
    }

    private @Nullable GameGuildMember inviter(Invitation invitation) {
        return service.member(invitation.initiator().player());
    }
}
