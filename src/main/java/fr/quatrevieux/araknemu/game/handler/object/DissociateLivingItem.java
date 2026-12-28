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

package fr.quatrevieux.araknemu.game.handler.object;

import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.item.living.LivingItemService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.object.LivingItemDissociateRequest;

/**
 * Dissociate the living item from its host
 */
public final class DissociateLivingItem extends AbstractPlayingPacketHandler<LivingItemDissociateRequest> {
    private final LivingItemService service;

    public DissociateLivingItem(LivingItemService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, GamePlayer player, LivingItemDissociateRequest packet) throws Exception {
        service.dissociate(player, player.inventory().get(packet.id()));
    }

    @Override
    public Class<LivingItemDissociateRequest> packet() {
        return LivingItemDissociateRequest.class;
    }
}
