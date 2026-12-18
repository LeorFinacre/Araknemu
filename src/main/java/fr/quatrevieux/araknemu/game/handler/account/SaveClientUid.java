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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.handler.account;

import fr.quatrevieux.araknemu.game.account.GameAccount;
import fr.quatrevieux.araknemu.game.handler.AbstractLoggedPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.account.ClientUid;

/**
 * Save the client Uid into connection log
 */
public final class SaveClientUid extends AbstractLoggedPacketHandler<ClientUid> {
    /**
     * Size of the CONNECTION_LOG.CLIENT_UID column
     * The client only checks the checksums of the identity, not its length: a longer value is ignored
     */
    public static final int MAX_LENGTH = 255;

    @Override
    public void handle(GameSession session, GameAccount account, ClientUid packet) {
        final String uid = packet.uid();

        if (uid.isEmpty() || uid.length() > MAX_LENGTH) {
            return;
        }

        session.log().ifPresent(log -> log.setClientUid(uid));
    }

    @Override
    public Class<ClientUid> packet() {
        return ClientUid.class;
    }
}
