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

import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.world.util.Sender;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A party of online players
 * Parties are not persisted : they only exist while their members are connected
 *
 * The members are kept in joining order, so the oldest member becomes the leader when the leader leaves
 * Membership changes must be performed using {@link PartyService}
 */
public final class Party implements Sender, Dispatcher {
    private final @Positive int maxMembers;
    private final List<GamePlayer> members = new CopyOnWriteArrayList<>();
    /**
     * Map follower id to followed member id
     */
    private final Map<Integer, Integer> follows = new ConcurrentHashMap<>();
    private GamePlayer leader;

    Party(GamePlayer leader, @Positive int maxMembers) {
        this.leader = leader;
        this.maxMembers = maxMembers;

        members.add(leader);
    }

    /**
     * Get the party leader
     */
    public GamePlayer leader() {
        return leader;
    }

    /**
     * Check if the given player is the party leader
     */
    public boolean isLeader(GamePlayer player) {
        return leader.id() == player.id();
    }

    /**
     * Get all members of the party, in joining order
     */
    public List<GamePlayer> members() {
        return Collections.unmodifiableList(members);
    }

    /**
     * Get a member by its player id
     *
     * @param playerId The player id
     *
     * @return The member, or null if the player is not in the party
     */
    public @Nullable GamePlayer member(int playerId) {
        for (GamePlayer member : members) {
            if (member.id() == playerId) {
                return member;
            }
        }

        return null;
    }

    /**
     * Check if the player is a member of the party
     */
    public boolean contains(GamePlayer player) {
        for (GamePlayer member : members) {
            if (member.id() == player.id()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Get the number of members
     */
    public int size() {
        return members.size();
    }

    /**
     * Get the maximum number of members of the party
     */
    public @Positive int maxMembers() {
        return maxMembers;
    }

    /**
     * Check if the party has reached its maximum number of members
     */
    public boolean full() {
        return members.size() >= maxMembers;
    }

    /**
     * Send a packet to all members
     */
    @Override
    public void send(Object packet) {
        for (GamePlayer member : members) {
            member.send(packet);
        }
    }

    /**
     * Dispatch an event on all members dispatchers
     */
    @Override
    public void dispatch(Object event) {
        for (GamePlayer member : members) {
            member.dispatch(event);
        }
    }

    /**
     * Get the member followed by the given player
     *
     * @param follower The follower
     *
     * @return The followed member, or null if the player does not follow anyone
     */
    public @Nullable GamePlayer followed(GamePlayer follower) {
        final Integer followedId = follows.get(follower.id());

        return followedId != null ? member(followedId) : null;
    }

    /**
     * Get all members which follow the given member
     *
     * @param followed The followed member
     */
    public List<GamePlayer> followers(GamePlayer followed) {
        final List<GamePlayer> followers = new ArrayList<>();

        for (GamePlayer member : members) {
            final Integer followedId = follows.get(member.id());

            if (followedId != null && followedId == followed.id()) {
                followers.add(member);
            }
        }

        return followers;
    }

    /**
     * Define the member followed by the player
     */
    void follow(GamePlayer follower, GamePlayer followed) {
        follows.put(follower.id(), followed.id());
    }

    /**
     * Stop following
     *
     * @return true if the player was following a member
     */
    boolean unfollow(GamePlayer follower) {
        return follows.remove(follower.id()) != null;
    }

    /**
     * Add a new member
     */
    void add(GamePlayer player) {
        members.add(player);
    }

    /**
     * Remove a member
     */
    void remove(GamePlayer player) {
        members.removeIf(member -> member.id() == player.id());
    }

    /**
     * Change the party leader
     */
    void setLeader(GamePlayer leader) {
        this.leader = leader;
    }
}
