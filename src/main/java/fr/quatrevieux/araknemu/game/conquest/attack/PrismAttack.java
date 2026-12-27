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

package fr.quatrevieux.araknemu.game.conquest.attack;

import fr.quatrevieux.araknemu.game.conquest.GamePrism;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.team.PrismTeam;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Attack of a conquest prism
 *
 * The players of the prism alignment register as defenders during the preparation.
 * Only the first defenders fight (7 by default) : the other ones are reservists, and can take the place of a lower grade defender.
 * At the end of the preparation, the defenders are teleported into the fight.
 */
public final class PrismAttack {
    private final GamePrism prism;
    private final Instant start;
    private final Duration preparation;
    private final @Positive int maxDefenders;

    /**
     * All the registered defenders, in their order : the first ones are the fighters, the other ones the reservists
     */
    private final List<GamePlayer> defenders = new ArrayList<>();

    private @MonotonicNonNull Fight fight;
    private volatile boolean started = false;

    public PrismAttack(GamePrism prism, Instant start, Duration preparation, @Positive int maxDefenders) {
        this.prism = prism;
        this.start = start;
        this.preparation = preparation;
        this.maxDefenders = maxDefenders;
    }

    /**
     * The attacked prism
     */
    public GamePrism prism() {
        return prism;
    }

    /**
     * The attack fight
     *
     * @throws IllegalStateException When the fight is not yet created
     */
    public Fight fight() {
        final Fight fight = this.fight;

        if (fight == null) {
            throw new IllegalStateException("The attack fight is not yet created");
        }

        return fight;
    }

    /**
     * The duration of the preparation, during which the defenders can register
     */
    public Duration preparation() {
        return preparation;
    }

    /**
     * Remaining time before the teleportation of the defenders into the fight
     */
    public Duration remainingTime() {
        if (started) {
            return Duration.ZERO;
        }

        final Duration remaining = preparation.minus(Duration.between(start, Instant.now()));

        return remaining.isNegative() ? Duration.ZERO : remaining;
    }

    /**
     * Is the preparation finished ?
     * When started, the defenders cannot register anymore
     */
    public boolean started() {
        return started;
    }

    /**
     * Number of defenders which fight. The other registered defenders are reservists.
     */
    public @Positive int maxDefenders() {
        return maxDefenders;
    }

    /**
     * Register a defender
     * The defender fights if there is a free place, or is a reservist
     *
     * @return false if the preparation is finished, or if the player is already registered
     */
    public synchronized boolean addDefender(GamePlayer player) {
        if (started || defenders.contains(player)) {
            return false;
        }

        defenders.add(player);

        return true;
    }

    /**
     * Remove a registered defender
     * The first reservist takes its place
     *
     * @return false if the player is not registered
     */
    public synchronized boolean removeDefender(GamePlayer player) {
        return defenders.remove(player);
    }

    /**
     * Check if the player is a registered defender (fighter or reservist)
     */
    public synchronized boolean isDefender(GamePlayer player) {
        return defenders.contains(player);
    }

    /**
     * Check if the player is a registered defender, but cannot fight because all the places are taken
     */
    public synchronized boolean isReservist(GamePlayer player) {
        return defenders.indexOf(player) >= maxDefenders;
    }

    /**
     * Switch the places of two registered defenders : a reservist takes the place of a fighter
     *
     * A reservist can take the place of a fighter of a lower grade, and a fighter can give its place to a reservist.
     *
     * @param player The player who asks to switch
     * @param other The other defender
     *
     * @return false if the places cannot be switched
     */
    public synchronized boolean switchPlaces(GamePlayer player, GamePlayer other) {
        final int playerIndex = defenders.indexOf(player);
        final int otherIndex = defenders.indexOf(other);

        if (started || playerIndex < 0 || otherIndex < 0) {
            return false;
        }

        final boolean playerIsReservist = playerIndex >= maxDefenders;
        final boolean otherIsReservist = otherIndex >= maxDefenders;

        if (playerIsReservist == otherIsReservist) {
            return false;
        }

        // A reservist can only take the place of a lower grade fighter
        if (playerIsReservist && grade(other) >= grade(player)) {
            return false;
        }

        defenders.set(playerIndex, other);
        defenders.set(otherIndex, player);

        return true;
    }

    /**
     * All the registered defenders, fighters first
     */
    public synchronized List<GamePlayer> defenders() {
        return new ArrayList<>(defenders);
    }

    /**
     * The defenders which will fight : the first registered ones
     */
    public synchronized List<GamePlayer> fighters() {
        return new ArrayList<>(defenders.subList(0, Math.min(maxDefenders, defenders.size())));
    }

    /**
     * The players of the attacking team
     */
    public Collection<Fighter> attackers() {
        final Fight fight = this.fight;

        if (fight == null) {
            return Collections.emptyList();
        }

        final List<Fighter> attackers = new ArrayList<>();

        for (FightTeam team : fight.teams()) {
            if (!(team instanceof PrismTeam)) {
                attackers.addAll(team.fighters());
            }
        }

        return attackers;
    }

    void setFight(Fight fight) {
        this.fight = fight;
    }

    synchronized void setStarted() {
        this.started = true;
    }

    private static @NonNegative int grade(GamePlayer player) {
        return player.properties().alignment().grade();
    }
}
