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

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.alignment.ConquestBonusRequest;
import fr.quatrevieux.araknemu.network.game.out.alignment.ConquestBonus;

/**
 * Send the territory bonus of the alignment of the player, and the multiplier given by its grade
 * The players which do not take part into the conquest have no bonus
 */
public final class SendConquestBonus extends AbstractPlayingPacketHandler<ConquestBonusRequest> {
    private final ConquestService service;

    public SendConquestBonus(ConquestService service) {
        this.service = service;
    }

    @Override
    protected void handle(GameSession session, GamePlayer player, ConquestBonusRequest packet) {
        final PlayerAlignment alignment = player.properties().alignment();
        final Alignment side = alignment.side();

        if (!ConquestService.canConquer(side)) {
            session.send(ConquestBonus.none());
            return;
        }

        // The malus is not documented : it's always 0
        session.send(new ConquestBonus(service.bonus(side), ConquestService.rankMultiplier(alignment.grade()), 0));
    }

    @Override
    public Class<ConquestBonusRequest> packet() {
        return ConquestBonusRequest.class;
    }
}
