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

package fr.quatrevieux.araknemu.game.guild.taxcollector;

import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.team.TaxCollectorTeam;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Attack of a tax collector
 *
 * The attack starts with a preparation, during which the guild members can register as defenders.
 * At the end of the preparation, the defenders are teleported to the tax collector map, and join the fight.
 */
public final class TaxCollectorAttack {
    private final GameTaxCollector taxCollector;
    private final Instant start;
    private final Duration preparation;
    private final @Positive int maxDefenders;
    private final Map<Integer, GamePlayer> defenders = new LinkedHashMap<>();

    private @MonotonicNonNull Fight fight;
    private boolean started = false;
    private @Nullable TaxCollectorLoot loot = null;

    public TaxCollectorAttack(GameTaxCollector taxCollector, Instant start, Duration preparation, @Positive int maxDefenders) {
        this.taxCollector = taxCollector;
        this.start = start;
        this.preparation = preparation;
        this.maxDefenders = maxDefenders;
    }

    /**
     * The attacked tax collector
     */
    public GameTaxCollector taxCollector() {
        return taxCollector;
    }

    /**
     * Get the attack fight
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
     * The preparation duration
     */
    public Duration preparation() {
        return preparation;
    }

    /**
     * Get the remaining time of the preparation
     * Returns {@link Duration#ZERO} if the preparation is terminated
     */
    public Duration remainingTime() {
        if (started) {
            return Duration.ZERO;
        }

        final Duration remaining = preparation.minus(Duration.between(start, Instant.now()));

        return remaining.isNegative() ? Duration.ZERO : remaining;
    }

    /**
     * Check if the fight is started (i.e. the preparation is terminated)
     */
    public boolean started() {
        return started;
    }

    /**
     * Maximum number of defenders
     */
    public @Positive int maxDefenders() {
        return maxDefenders;
    }

    /**
     * Register a defender
     * Do nothing if the player is already registered
     *
     * @param player The guild member who wants to defend the tax collector
     *
     * @throws GuildException When the player cannot defend the tax collector
     */
    public synchronized void addDefender(GamePlayer player) {
        final GameGuildMember member = player.guildMember();

        if (member == null || member.guild() != taxCollector.guild()) {
            throw new GuildException(GuildException.Reason.NOT_A_MEMBER);
        }

        if (started) {
            throw new GuildException(GuildException.Reason.TAX_COLLECTOR_NOT_ATTACKED);
        }

        if (defenders.containsKey(player.id())) {
            return;
        }

        if (defenders.size() >= maxDefenders) {
            throw new GuildException(GuildException.Reason.TOO_MANY_DEFENDERS);
        }

        defenders.put(player.id(), player);
    }

    /**
     * Unregister a defender
     *
     * @return true if the player was a defender
     */
    public synchronized boolean removeDefender(GamePlayer player) {
        return defenders.remove(player.id()) != null;
    }

    /**
     * Check if the player is a registered defender
     */
    public synchronized boolean isDefender(GamePlayer player) {
        return defenders.containsKey(player.id());
    }

    /**
     * Get the registered defenders
     */
    public synchronized List<GamePlayer> defenders() {
        return new ArrayList<>(defenders.values());
    }

    /**
     * Get the attackers fighters
     */
    public Collection<Fighter> attackers() {
        final Fight fight = this.fight;

        if (fight == null) {
            return Collections.emptyList();
        }

        final List<Fighter> attackers = new ArrayList<>();

        for (FightTeam team : fight.teams()) {
            if (!(team instanceof TaxCollectorTeam)) {
                attackers.addAll(team.fighters());
            }
        }

        return attackers;
    }

    /**
     * Get the loot of the defeated tax collector
     *
     * @return The loot, or null if the tax collector is not (yet) defeated
     */
    public @Nullable TaxCollectorLoot loot() {
        return loot;
    }

    void setFight(Fight fight) {
        this.fight = fight;
    }

    synchronized void setStarted() {
        this.started = true;
    }

    void setLoot(TaxCollectorLoot loot) {
        this.loot = loot;
    }
}
