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
import fr.quatrevieux.araknemu.game.conquest.PrismSprite;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttack;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterFactory;
import fr.quatrevieux.araknemu.game.fight.team.PrismTeam;
import fr.quatrevieux.araknemu.game.fight.team.SimpleTeam;
import fr.quatrevieux.araknemu.game.fight.type.PrismType;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;

/**
 * Builder for the attack of a conquest prism
 *
 * The first team is the attackers one : only the players of the initiator alignment can join it
 * The second team is the prism one, with its defenders
 */
public final class PrismBuilder implements FightBuilder {
    private final FightService service;
    private final FighterFactory fighterFactory;
    private final MonsterService monsterService;
    private final RandomUtil random;
    private final PrismType type;

    private @MonotonicNonNull ExplorationMap map;
    private @MonotonicNonNull GamePlayer initiator;
    private @MonotonicNonNull PrismAttack attack;

    public PrismBuilder(FightService service, FighterFactory fighterFactory, MonsterService monsterService, RandomUtil random, PrismType type) {
        this.service = service;
        this.fighterFactory = fighterFactory;
        this.monsterService = monsterService;
        this.random = random;
        this.type = type;
    }

    @Override
    public Fight build(int fightId) {
        final ExplorationMap map = this.map;
        final GamePlayer initiator = this.initiator;
        final PrismAttack attack = this.attack;

        if (map == null || initiator == null || attack == null) {
            throw new IllegalStateException("Missing mandatory data for build the fight");
        }

        final BaseBuilder builder = new BaseBuilder(service, random, type);
        final Monster monster = monsterService.load(PrismSprite.monsterId(attack.prism().alignment())).get(attack.prism().level());

        builder.map(map);
        builder.addTeam((fight, number, startPlaces) -> new SimpleTeam(
            fight,
            fighterFactory.create(initiator),
            startPlaces,
            number,
            initiator.properties().alignment().side()
        ));
        builder.addTeam((fight, number, startPlaces) -> new PrismTeam(attack, startPlaces, number, fighterFactory, monster));

        return builder.build(fightId);
    }

    /**
     * Define the map of the prism, where the fight takes place
     */
    public PrismBuilder map(ExplorationMap map) {
        this.map = map;

        return this;
    }

    /**
     * Define the player who attacks the prism
     */
    public PrismBuilder initiator(GamePlayer initiator) {
        this.initiator = initiator;

        return this;
    }

    /**
     * Define the prism attack
     */
    public PrismBuilder attack(PrismAttack attack) {
        this.attack = attack;

        return this;
    }
}
