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

package fr.quatrevieux.araknemu.game.listener.party;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.party.PartyMemberLocator;
import fr.quatrevieux.araknemu.game.party.event.PartyFollowChanged;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.out.info.Compass;
import fr.quatrevieux.araknemu.network.game.out.party.PartyFollow;

/**
 * Send the followed member, and point the compass to its position
 */
public final class SendFollowChanged implements Listener<PartyFollowChanged> {
    private final GamePlayer player;
    private final PartyMemberLocator locator;

    public SendFollowChanged(GamePlayer player, PartyMemberLocator locator) {
        this.player = player;
        this.locator = locator;
    }

    @Override
    public void on(PartyFollowChanged event) {
        final GamePlayer followed = event.followed();

        if (followed == null) {
            player.send(new PartyFollow(null));
            player.send(new Compass(null));
            return;
        }

        player.send(new PartyFollow(followed.id()));
        player.send(new Compass(locator.geolocation(followed)));
    }

    @Override
    public Class<PartyFollowChanged> event() {
        return PartyFollowChanged.class;
    }
}
