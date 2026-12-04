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

package fr.quatrevieux.araknemu.game.party;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PartyTest extends GameBaseCase {
    private GamePlayer leader;
    private GamePlayer other;
    private Party party;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        leader = gamePlayer(true);
        other = makeOtherPlayer();
        party = new Party(leader, 3);
    }

    @Test
    void defaults() {
        assertSame(leader, party.leader());
        assertTrue(party.isLeader(leader));
        assertFalse(party.isLeader(other));
        assertEquals(Arrays.asList(leader), party.members());
        assertEquals(1, party.size());
        assertEquals(3, party.maxMembers());
        assertFalse(party.full());
        assertTrue(party.contains(leader));
        assertFalse(party.contains(other));
    }

    @Test
    void addAndRemove() {
        party.add(other);

        assertEquals(Arrays.asList(leader, other), party.members());
        assertTrue(party.contains(other));
        assertSame(other, party.member(other.id()));
        assertNull(party.member(-5));

        party.remove(leader);

        assertEquals(Arrays.asList(other), party.members());
        assertFalse(party.contains(leader));
    }

    @Test
    void full() throws Exception {
        party.add(other);
        assertFalse(party.full());

        party.add(makeSimpleGamePlayer(10));
        assertTrue(party.full());
    }

    @Test
    void setLeader() {
        party.add(other);
        party.setLeader(other);

        assertSame(other, party.leader());
        assertTrue(party.isLeader(other));
        assertFalse(party.isLeader(leader));
    }

    @Test
    void follow() throws Exception {
        GamePlayer third = makeSimpleGamePlayer(10);
        party.add(other);
        party.add(third);

        assertNull(party.followed(other));
        assertTrue(party.followers(leader).isEmpty());

        party.follow(other, leader);
        party.follow(third, leader);

        assertSame(leader, party.followed(other));
        assertEquals(Arrays.asList(other, third), party.followers(leader));

        assertTrue(party.unfollow(other));
        assertFalse(party.unfollow(other));
        assertNull(party.followed(other));
        assertEquals(Arrays.asList(third), party.followers(leader));
    }

    @Test
    void followedNotInPartyShouldReturnNull() {
        party.add(other);
        party.follow(other, leader);
        party.remove(leader);

        assertNull(party.followed(other));
    }

    @Test
    void membersIsNotModifiable() {
        assertThrows(UnsupportedOperationException.class, () -> party.members().add(other));
    }

    @Test
    void send() {
        party.add(other);
        party.send("my packet");

        requestStack.assertLast("my packet");
    }

    @Test
    void dispatch() {
        party.add(other);

        List<GamePlayer> received = new ArrayList<>();

        leader.dispatcher().add(String.class, event -> received.add(leader));
        other.dispatcher().add(String.class, event -> received.add(other));

        party.dispatch("my event");

        assertEquals(Arrays.asList(leader, other), received);
    }
}
