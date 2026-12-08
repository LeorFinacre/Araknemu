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

package fr.quatrevieux.araknemu.game.fight.builder;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterFactory;
import fr.quatrevieux.araknemu.game.fight.team.SimpleTeam;
import fr.quatrevieux.araknemu.game.fight.type.PvpType;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;

/**
 * Builder for an aggression between two players
 * Each team takes the alignment of its leader, to restrict the players who can join it
 */
public final class PvpBuilder implements FightBuilder {
    private final FightService service;
    private final FighterFactory fighterFactory;
    private final RandomUtil random;
    private final PvpType type;

    private @MonotonicNonNull ExplorationMap map;
    private @MonotonicNonNull GamePlayer aggressor;
    private @MonotonicNonNull GamePlayer target;

    public PvpBuilder(FightService service, FighterFactory fighterFactory, RandomUtil random, PvpType type) {
        this.service = service;
        this.fighterFactory = fighterFactory;
        this.random = random;
        this.type = type;
    }

    @Override
    public Fight build(int fightId) {
        final ExplorationMap map = this.map;
        final GamePlayer aggressor = this.aggressor;
        final GamePlayer target = this.target;

        if (map == null || aggressor == null || target == null) {
            throw new IllegalStateException("Missing mandatory data for build the fight");
        }

        final BaseBuilder builder = new BaseBuilder(service, random, type);

        builder.map(map);
        builder.addTeam((fight, number, startPlaces) -> new SimpleTeam(
            fight,
            fighterFactory.create(aggressor),
            startPlaces,
            number,
            aggressor.properties().alignment().side()
        ));
        builder.addTeam((fight, number, startPlaces) -> new SimpleTeam(
            fight,
            fighterFactory.create(target),
            startPlaces,
            number,
            target.properties().alignment().side()
        ));

        return builder.build(fightId);
    }

    /**
     * Set the fight map
     */
    public PvpBuilder map(ExplorationMap map) {
        this.map = map;

        return this;
    }

    /**
     * Set the player who starts the aggression
     */
    public PvpBuilder aggressor(GamePlayer aggressor) {
        this.aggressor = aggressor;

        return this;
    }

    /**
     * Set the aggressed player
     */
    public PvpBuilder target(GamePlayer target) {
        this.target = target;

        return this;
    }
}
