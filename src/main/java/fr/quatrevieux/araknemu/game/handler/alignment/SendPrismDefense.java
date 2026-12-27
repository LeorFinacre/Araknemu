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

package fr.quatrevieux.araknemu.game.handler.alignment;

import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackService;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.alignment.PrismDefenseRequest;

/**
 * Send the defense information of the prism of the current subarea, when the "Defense" tab of the conquest panel is opened
 * Nothing is done when the tab is closed
 */
public final class SendPrismDefense extends AbstractPlayingPacketHandler<PrismDefenseRequest> {
    private final PrismAttackService service;

    public SendPrismDefense(PrismAttackService service) {
        this.service = service;
    }

    @Override
    protected void handle(GameSession session, GamePlayer player, PrismDefenseRequest packet) {
        if (packet.join()) {
            service.requestDefenseInformation(player);
        }
    }

    @Override
    public Class<PrismDefenseRequest> packet() {
        return PrismDefenseRequest.class;
    }
}
