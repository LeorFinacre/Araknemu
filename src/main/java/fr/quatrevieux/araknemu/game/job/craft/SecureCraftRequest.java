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

package fr.quatrevieux.araknemu.game.job.craft;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeInteraction;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.player.InitiatorExchangeRequestDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.player.TargetExchangeRequestDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.request.Invitation;
import fr.quatrevieux.araknemu.game.exploration.interaction.request.InvitationHandler;
import fr.quatrevieux.araknemu.game.exploration.interaction.request.RequestDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.request.TargetRequestDialog;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeRequestError;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeRequested;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Request of a secure craft between a crafter in public mode and a customer
 */
public final class SecureCraftRequest implements ExchangeInteraction, InvitationHandler {
    private final Invitation invitation;
    private final ExchangeType type;
    private final int skillId;
    private final CraftPublicModeService service;

    @SuppressWarnings("method.invocation")
    public SecureCraftRequest(ExplorationPlayer initiator, ExplorationPlayer target, ExchangeType type, int skillId, CraftPublicModeService service) {
        this.type = type;
        this.skillId = skillId;
        this.service = service;
        this.invitation = invitation(initiator, target);
    }

    @Override
    public @Nullable Interaction start() {
        return invitation.start();
    }

    @Override
    public void stop() {
        invitation.stop();
    }

    @Override
    public void leave() {
        invitation.cancel(initiatorDialog(invitation));
    }

    @Override
    public void acknowledge(Invitation invitation) {
        // The client displays the message depending on its own window : the target receives the other type
        final ExchangeType targetType = type == ExchangeType.MULTI_CRAFT_CRAFTER ? ExchangeType.MULTI_CRAFT_CUSTOMER : ExchangeType.MULTI_CRAFT_CRAFTER;

        invitation.initiator().send(new ExchangeRequested(invitation.initiator(), invitation.target(), type));
        invitation.target().send(new ExchangeRequested(invitation.initiator(), invitation.target(), targetType));
    }

    @Override
    public void refuse(Invitation invitation, RequestDialog dialog) {
        invitation.send(ExchangeLeaved.cancelled());
    }

    @Override
    public void accept(Invitation invitation, TargetRequestDialog dialog) {
        final ExplorationPlayer crafter = crafter(invitation);
        final ExplorationPlayer customer = crafter == invitation.initiator() ? invitation.target() : invitation.initiator();
        final GameJob job = service.crafterJob(crafter, skillId);
        final JobSkill skill = job == null ? null : job.skills().stream().filter(jobSkill -> jobSkill.id() == skillId).findFirst().orElse(null);

        if (job == null || skill == null) {
            invitation.send(ExchangeLeaved.cancelled());
            return;
        }

        SecureCraft.start(crafter, customer, job, skill, service);
    }

    @Override
    public RequestDialog initiatorDialog(Invitation invitation) {
        return new InitiatorExchangeRequestDialog(invitation);
    }

    @Override
    public TargetRequestDialog targetDialog(Invitation invitation) {
        return new TargetExchangeRequestDialog(invitation);
    }

    @Override
    public boolean check(Invitation invitation) {
        if (!invitation.initiator().restrictions().canExchange() || !invitation.target().restrictions().canExchange()) {
            return error(invitation, ExchangeRequestError.Error.CANT_EXCHANGE);
        }

        if (invitation.target().interactions().busy()) {
            if (invitation.target().interactions().get(Interaction.class) instanceof ExchangeInteraction) {
                return error(invitation, ExchangeRequestError.Error.ALREADY_EXCHANGE);
            }

            return error(invitation, ExchangeRequestError.Error.CANT_EXCHANGE);
        }

        final ExplorationMap map = invitation.initiator().map();

        if (map == null || !map.equals(invitation.target().map())) {
            return error(invitation, ExchangeRequestError.Error.CANT_EXCHANGE);
        }

        if (service.crafterJob(crafter(invitation), skillId) == null) {
            return error(invitation, ExchangeRequestError.Error.CANT_EXCHANGE);
        }

        return true;
    }

    private ExplorationPlayer crafter(Invitation invitation) {
        return type == ExchangeType.MULTI_CRAFT_CRAFTER ? invitation.initiator() : invitation.target();
    }

    private boolean error(Invitation invitation, ExchangeRequestError.Error error) {
        invitation.initiator().send(new ExchangeRequestError(error));

        return false;
    }
}
