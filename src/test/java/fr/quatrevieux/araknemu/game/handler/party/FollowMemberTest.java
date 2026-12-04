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

import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.game.party.Party;
import fr.quatrevieux.araknemu.game.party.PartyMemberLocator;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.in.party.FollowMemberRequest;
import fr.quatrevieux.araknemu.network.game.out.info.Compass;
import fr.quatrevieux.araknemu.network.game.out.party.PartyFollow;
import fr.quatrevieux.araknemu.network.game.out.party.PartyFollowError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FollowMemberTest extends PartyHandlerTestCase {
    private GamePlayer other;
    private GamePlayer third;
    private Party party;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        other = makeOtherPlayer();
        third = makeSimpleGamePlayer(10);
        party = service.join(player.player(), other);
        service.join(player.player(), third);
        requestStack.clear();
        stackOf(other).clear();
    }

    @Test
    void follow() throws Exception {
        handlePacket(new FollowMemberRequest(true, other.id(), false));

        assertSame(other, party.followed(player.player()));
        requestStack.assertAll(
            new PartyFollow(other.id()),
            new Compass(container.get(PartyMemberLocator.class).geolocation(other))
        );
    }

    @Test
    void stopFollow() throws Exception {
        service.follow(player.player(), other.id());
        requestStack.clear();

        handlePacket(new FollowMemberRequest(false, other.id(), false));

        assertNull(party.followed(player.player()));
        requestStack.assertAll(new PartyFollow(null), new Compass(null));
    }

    @Test
    void followNotInParty() throws Exception {
        handlePacket(new FollowMemberRequest(true, 404, false));

        requestStack.assertLast(new PartyFollowError());
    }

    @Test
    void followMeAll() throws Exception {
        handlePacket(new FollowMemberRequest(true, player.id(), true));

        assertEquals(Arrays.asList(other, third), party.followers(player.player()));
        stackOf(other).assertAll(new PartyFollow(player.id()), new Compass(new Geolocation(-4, 3)));
        requestStack.assertAll(new PartyFollow(player.id()));
    }

    @Test
    void stopFollowMeAll() throws Exception {
        service.followAll(player.player(), player.id());
        requestStack.clear();
        stackOf(other).clear();

        handlePacket(new FollowMemberRequest(false, player.id(), true));

        assertTrue(party.followers(player.player()).isEmpty());
        stackOf(other).assertAll(new PartyFollow(null), new Compass(null));
        requestStack.assertAll(new PartyFollow(null));
    }

    @Test
    void followHimAll() throws Exception {
        handlePacket(new FollowMemberRequest(true, other.id(), true));

        assertEquals(Arrays.asList(player.player(), third), party.followers(other));
        requestStack.assertAll(
            new PartyFollow(other.id()),
            new Compass(container.get(PartyMemberLocator.class).geolocation(other))
        );
        stackOf(other).assertEmpty();
    }

    @Test
    void followAllNotLeader() throws Exception {
        service.leave(player.player());
        service.join(other, player.player());
        requestStack.clear();

        handlePacket(new FollowMemberRequest(true, other.id(), true));

        requestStack.assertLast(new PartyFollowError());
    }
}
