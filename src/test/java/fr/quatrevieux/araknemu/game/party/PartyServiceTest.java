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

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.listener.party.LeavePartyOnDisconnect;
import fr.quatrevieux.araknemu.game.listener.party.SendFollowChanged;
import fr.quatrevieux.araknemu.game.listener.party.SendPositionToFollowers;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyJoined;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyLeaderChanged;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyLeft;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyMemberJoined;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyMemberLeft;
import fr.quatrevieux.araknemu.game.listener.party.SendPartyMemberUpdated;
import fr.quatrevieux.araknemu.game.party.event.PartyFollowChanged;
import fr.quatrevieux.araknemu.game.party.event.PartyJoined;
import fr.quatrevieux.araknemu.game.party.event.PartyLeaderChanged;
import fr.quatrevieux.araknemu.game.party.event.PartyLeft;
import fr.quatrevieux.araknemu.game.party.event.PartyMemberJoined;
import fr.quatrevieux.araknemu.game.party.event.PartyMemberLeft;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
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

class PartyServiceTest extends GameBaseCase {
    private PartyService service;
    private GamePlayer player;
    private GamePlayer other;
    private GamePlayer third;
    private List<String> events;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        service = new PartyService(container.get(GameConfiguration.class).party(), container.get(PartyMemberLocator.class));
        player = gamePlayer(true);
        other = makeOtherPlayer();
        third = makeSimpleGamePlayer(10);
        events = new ArrayList<>();

        record(player);
        record(other);
        record(third);
    }

    @Test
    void listeners() {
        Listener[] listeners = service.listeners();

        assertEquals(1, listeners.length);
        assertEquals(PlayerLoaded.class, listeners[0].event());

        listeners[0].on(new PlayerLoaded(player));

        assertTrue(player.dispatcher().has(LeavePartyOnDisconnect.class));
        assertTrue(player.dispatcher().has(SendPartyJoined.class));
        assertTrue(player.dispatcher().has(SendPartyMemberJoined.class));
        assertTrue(player.dispatcher().has(SendPartyLeft.class));
        assertTrue(player.dispatcher().has(SendPartyMemberLeft.class));
        assertTrue(player.dispatcher().has(SendPartyLeaderChanged.class));
        assertTrue(player.dispatcher().has(SendFollowChanged.class));
        assertTrue(player.dispatcher().has(SendPositionToFollowers.class));
        assertTrue(player.dispatcher().has(new SendPartyMemberUpdated(player, service).listeners()[0].getClass()));
    }

    @Test
    void joinShouldCreatePartyWithInviterAsLeader() {
        Party party = service.join(player, other);

        assertSame(player, party.leader());
        assertEquals(Arrays.asList(player, other), party.members());
        assertEquals(8, party.maxMembers());
        assertSame(party, service.get(player));
        assertSame(party, service.get(other));
        assertTrue(service.inParty(player));
        assertTrue(service.inParty(other));
        assertFalse(service.inParty(third));
        assertNull(service.get(third));

        assertEquals(Arrays.asList(
            player.name() + ":joined",
            other.name() + ":joined"
        ), events);
    }

    @Test
    void joinExistingParty() {
        Party party = service.join(player, other);
        events.clear();

        // Any member can invite
        assertSame(party, service.join(other, third));

        assertEquals(Arrays.asList(player, other, third), party.members());
        assertSame(party, service.get(third));
        assertSame(player, party.leader());

        assertEquals(Arrays.asList(
            player.name() + ":memberJoined:" + third.name(),
            other.name() + ":memberJoined:" + third.name(),
            third.name() + ":joined"
        ), events);
    }

    @Test
    void joinSamePlayer() {
        assertReason(PartyException.Reason.SAME_PLAYER, () -> service.join(player, player));
        assertFalse(service.inParty(player));
    }

    @Test
    void joinTargetAlreadyInParty() {
        service.join(other, third);

        assertReason(PartyException.Reason.ALREADY_IN_PARTY, () -> service.join(player, third));
        assertFalse(service.inParty(player));
    }

    @Test
    void joinFullParty() throws Exception {
        setConfigValue("party.maxMembers", "2");
        service = new PartyService(container.get(GameConfiguration.class).party(), container.get(PartyMemberLocator.class));

        service.join(player, other);

        assertReason(PartyException.Reason.FULL, () -> service.join(player, third));
        assertFalse(service.inParty(third));
    }

    @Test
    void leaveNotInParty() {
        service.leave(player);

        assertTrue(events.isEmpty());
    }

    @Test
    void leaveMember() {
        Party party = service.join(player, other);
        service.join(player, third);
        events.clear();

        service.leave(third);

        assertEquals(Arrays.asList(player, other), party.members());
        assertFalse(service.inParty(third));
        assertSame(player, party.leader());

        assertEquals(Arrays.asList(
            third.name() + ":left:null",
            player.name() + ":memberLeft:" + third.name(),
            other.name() + ":memberLeft:" + third.name()
        ), events);
    }

    @Test
    void leaveLeaderShouldDesignateOldestMember() {
        Party party = service.join(player, other);
        service.join(player, third);
        events.clear();

        service.leave(player);

        assertEquals(Arrays.asList(other, third), party.members());
        assertSame(other, party.leader());
        assertFalse(service.inParty(player));

        assertEquals(Arrays.asList(
            player.name() + ":left:null",
            other.name() + ":memberLeft:" + player.name(),
            third.name() + ":memberLeft:" + player.name(),
            other.name() + ":leader:" + other.name(),
            third.name() + ":leader:" + other.name()
        ), events);
    }

    @Test
    void leaveShouldDissolvePartyWhenOnlyOneMemberRemains() {
        Party party = service.join(player, other);
        events.clear();

        service.leave(player);

        assertTrue(party.members().isEmpty());
        assertFalse(service.inParty(player));
        assertFalse(service.inParty(other));

        assertEquals(Arrays.asList(
            player.name() + ":left:null",
            other.name() + ":left:null"
        ), events);
    }

    @Test
    void kick() {
        Party party = service.join(player, other);
        service.join(player, third);
        events.clear();

        service.kick(player, third.id());

        assertEquals(Arrays.asList(player, other), party.members());
        assertFalse(service.inParty(third));

        assertEquals(Arrays.asList(
            third.name() + ":left:" + player.name(),
            player.name() + ":memberLeft:" + third.name(),
            other.name() + ":memberLeft:" + third.name()
        ), events);
    }

    @Test
    void kickShouldDissolvePartyWhenOnlyOneMemberRemains() {
        service.join(player, other);
        events.clear();

        service.kick(player, other.id());

        assertFalse(service.inParty(player));
        assertFalse(service.inParty(other));

        assertEquals(Arrays.asList(
            other.name() + ":left:" + player.name(),
            player.name() + ":left:null"
        ), events);
    }

    @Test
    void kickErrors() {
        assertReason(PartyException.Reason.NOT_IN_PARTY, () -> service.kick(player, other.id()));

        service.join(player, other);

        assertReason(PartyException.Reason.NOT_LEADER, () -> service.kick(other, player.id()));
        assertReason(PartyException.Reason.SAME_PLAYER, () -> service.kick(player, player.id()));
        assertReason(PartyException.Reason.NOT_IN_PARTY, () -> service.kick(player, third.id()));

        assertTrue(service.inParty(other));
    }

    @Test
    void follow() {
        Party party = service.join(player, other);
        service.join(player, third);
        events.clear();

        service.follow(other, player.id());

        assertSame(player, party.followed(other));
        assertEquals(Arrays.asList(other), party.followers(player));
        assertEquals(Arrays.asList(other.name() + ":follow:" + player.name()), events);
    }

    @Test
    void followShouldReplacePreviousFollowedMember() {
        Party party = service.join(player, other);
        service.join(player, third);
        service.follow(other, player.id());

        service.follow(other, third.id());

        assertSame(third, party.followed(other));
        assertTrue(party.followers(player).isEmpty());
    }

    @Test
    void followErrors() {
        assertReason(PartyException.Reason.NOT_IN_PARTY, () -> service.follow(player, other.id()));

        service.join(player, other);

        assertReason(PartyException.Reason.SAME_PLAYER, () -> service.follow(player, player.id()));
        assertReason(PartyException.Reason.NOT_IN_PARTY, () -> service.follow(player, third.id()));
    }

    @Test
    void unfollow() {
        Party party = service.join(player, other);
        service.follow(other, player.id());
        events.clear();

        service.unfollow(other);

        assertNull(party.followed(other));
        assertEquals(Arrays.asList(other.name() + ":follow:null"), events);

        events.clear();
        service.unfollow(other);
        assertTrue(events.isEmpty());

        assertReason(PartyException.Reason.NOT_IN_PARTY, () -> service.unfollow(third));
    }

    @Test
    void followAll() {
        Party party = service.join(player, other);
        service.join(player, third);
        events.clear();

        service.followAll(player, other.id());

        assertSame(other, party.followed(player));
        assertSame(other, party.followed(third));
        assertNull(party.followed(other));
        assertEquals(Arrays.asList(player, third), party.followers(other));
        assertEquals(Arrays.asList(
            player.name() + ":follow:" + other.name(),
            third.name() + ":follow:" + other.name()
        ), events);
    }

    @Test
    void followAllMe() {
        Party party = service.join(player, other);
        service.join(player, third);
        events.clear();

        service.followAll(player, player.id());

        assertEquals(Arrays.asList(other, third), party.followers(player));
        assertNull(party.followed(player));
    }

    @Test
    void unfollowAll() {
        Party party = service.join(player, other);
        service.join(player, third);
        service.followAll(player, player.id());
        service.follow(player, other.id());
        events.clear();

        service.unfollowAll(player, player.id());

        assertTrue(party.followers(player).isEmpty());
        assertSame(other, party.followed(player));
        assertEquals(Arrays.asList(
            other.name() + ":follow:null",
            third.name() + ":follow:null"
        ), events);
    }

    @Test
    void followAllErrors() {
        assertReason(PartyException.Reason.NOT_IN_PARTY, () -> service.followAll(player, player.id()));

        service.join(player, other);

        assertReason(PartyException.Reason.NOT_LEADER, () -> service.followAll(other, other.id()));
        assertReason(PartyException.Reason.NOT_LEADER, () -> service.unfollowAll(other, other.id()));
        assertReason(PartyException.Reason.NOT_IN_PARTY, () -> service.followAll(player, third.id()));
        assertReason(PartyException.Reason.NOT_IN_PARTY, () -> service.unfollowAll(player, third.id()));
    }

    @Test
    void leaveShouldStopFollowersOfTheMember() {
        Party party = service.join(player, other);
        service.join(player, third);
        service.follow(other, third.id());
        service.follow(third, other.id());
        events.clear();

        service.leave(third);

        assertNull(party.followed(other));
        assertEquals(Arrays.asList(
            third.name() + ":left:null",
            other.name() + ":follow:null",
            player.name() + ":memberLeft:" + third.name(),
            other.name() + ":memberLeft:" + third.name()
        ), events);
    }

    private void assertReason(PartyException.Reason reason, org.junit.jupiter.api.function.Executable executable) {
        assertEquals(reason, assertThrows(PartyException.class, executable).reason());
    }

    private void record(GamePlayer recorded) {
        recorded.dispatcher().add(new JoinedRecorder(recorded));
        recorded.dispatcher().add(new MemberJoinedRecorder(recorded));
        recorded.dispatcher().add(new LeftRecorder(recorded));
        recorded.dispatcher().add(new MemberLeftRecorder(recorded));
        recorded.dispatcher().add(new LeaderRecorder(recorded));
        recorded.dispatcher().add(new FollowRecorder(recorded));
    }

    private abstract class Recorder<E> implements Listener<E> {
        private final GamePlayer recorded;

        private Recorder(GamePlayer recorded) {
            this.recorded = recorded;
        }

        @Override
        public final void on(E event) {
            events.add(recorded.name() + ":" + format(event));
        }

        abstract String format(E event);
    }

    private final class JoinedRecorder extends Recorder<PartyJoined> {
        private JoinedRecorder(GamePlayer recorded) { super(recorded); }
        @Override String format(PartyJoined event) { return "joined"; }
        @Override public Class<PartyJoined> event() { return PartyJoined.class; }
    }

    private final class MemberJoinedRecorder extends Recorder<PartyMemberJoined> {
        private MemberJoinedRecorder(GamePlayer recorded) { super(recorded); }
        @Override String format(PartyMemberJoined event) { return "memberJoined:" + event.member().name(); }
        @Override public Class<PartyMemberJoined> event() { return PartyMemberJoined.class; }
    }

    private final class LeftRecorder extends Recorder<PartyLeft> {
        private LeftRecorder(GamePlayer recorded) { super(recorded); }
        @Override String format(PartyLeft event) { return "left:" + (event.kickedBy() == null ? "null" : event.kickedBy().name()); }
        @Override public Class<PartyLeft> event() { return PartyLeft.class; }
    }

    private final class MemberLeftRecorder extends Recorder<PartyMemberLeft> {
        private MemberLeftRecorder(GamePlayer recorded) { super(recorded); }
        @Override String format(PartyMemberLeft event) { return "memberLeft:" + event.member().name(); }
        @Override public Class<PartyMemberLeft> event() { return PartyMemberLeft.class; }
    }

    private final class LeaderRecorder extends Recorder<PartyLeaderChanged> {
        private LeaderRecorder(GamePlayer recorded) { super(recorded); }
        @Override String format(PartyLeaderChanged event) { return "leader:" + event.party().leader().name(); }
        @Override public Class<PartyLeaderChanged> event() { return PartyLeaderChanged.class; }
    }

    private final class FollowRecorder extends Recorder<PartyFollowChanged> {
        private FollowRecorder(GamePlayer recorded) { super(recorded); }
        @Override String format(PartyFollowChanged event) { return "follow:" + (event.followed() == null ? "null" : event.followed().name()); }
        @Override public Class<PartyFollowChanged> event() { return PartyFollowChanged.class; }
    }
}
