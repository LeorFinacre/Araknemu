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
import fr.quatrevieux.araknemu.network.game.in.alignment.PrismFightRequest;

/**
 * Register as defender of the attacked prism, leave the defense, or switch the place with another defender
 */
public final class ManagePrismDefense extends AbstractPlayingPacketHandler<PrismFightRequest> {
    private final PrismAttackService service;

    public ManagePrismDefense(PrismAttackService service) {
        this.service = service;
    }

    @Override
    protected void handle(GameSession session, GamePlayer player, PrismFightRequest packet) {
        final Integer target = packet.target();

        switch (packet.action()) {
            case JOIN -> service.defend(player);
            case LEAVE -> service.leaveDefense(player);
            case SWITCH -> {
                if (target != null) {
                    service.switchPlaces(player, target);
                }
            }
            default -> throw new IllegalArgumentException("Unsupported action " + packet.action());
        }
    }

    @Override
    public Class<PrismFightRequest> packet() {
        return PrismFightRequest.class;
    }
}
