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

package fr.quatrevieux.araknemu.game.handler.emote;

import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.emote.SetEmoteRequest;
import fr.quatrevieux.araknemu.network.game.out.emote.CannotUseEmote;

/**
 * Play an emote on exploration
 */
public final class PlayEmote extends AbstractExploringPacketHandler<SetEmoteRequest> {
    @Override
    protected void handle(GameSession session, ExplorationPlayer exploration, SetEmoteRequest packet) {
        final Emote emote = Emote.byId(packet.emote());

        if (emote == null || !exploration.player().emotes().has(emote)) {
            session.send(new CannotUseEmote());
            return;
        }

        exploration.useEmote(emote);
    }

    @Override
    public Class<SetEmoteRequest> packet() {
        return SetEmoteRequest.class;
    }
}
