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
import fr.quatrevieux.araknemu.game.fight.fighter.taxcollector.TaxCollectorSpellList;
import fr.quatrevieux.araknemu.game.fight.team.TaxCollectorAttackersTeam;
import fr.quatrevieux.araknemu.game.fight.team.TaxCollectorTeam;
import fr.quatrevieux.araknemu.game.fight.type.TaxCollectorType;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttack;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.spell.SpellService;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;

/**
 * Builder for a tax collector attack fight
 */
public final class TaxCollectorBuilder implements FightBuilder {
    private final FightService service;
    private final FighterFactory fighterFactory;
    private final SpellService spellService;
    private final RandomUtil random;
    private final TaxCollectorType type;

    private @MonotonicNonNull ExplorationMap map;
    private @MonotonicNonNull GamePlayer initiator;
    private @MonotonicNonNull TaxCollectorAttack attack;

    public TaxCollectorBuilder(FightService service, FighterFactory fighterFactory, SpellService spellService, RandomUtil random, TaxCollectorType type) {
        this.service = service;
        this.fighterFactory = fighterFactory;
        this.spellService = spellService;
        this.random = random;
        this.type = type;
    }

    @Override
    public Fight build(int fightId) {
        final ExplorationMap map = this.map;
        final GamePlayer initiator = this.initiator;
        final TaxCollectorAttack attack = this.attack;

        if (map == null || initiator == null || attack == null) {
            throw new IllegalStateException("Missing mandatory data for build the fight");
        }

        final BaseBuilder builder = new BaseBuilder(service, random, type);
        final TaxCollectorSpellList spells = TaxCollectorSpellList.create(attack.taxCollector().guild(), spellService);

        builder.map(map);
        builder.addTeam((fight, number, startPlaces) -> new TaxCollectorAttackersTeam(
            fight,
            fighterFactory.create(initiator),
            startPlaces,
            number,
            attack.taxCollector().guild()
        ));
        builder.addTeam((fight, number, startPlaces) -> new TaxCollectorTeam(attack, startPlaces, number, fighterFactory, spells));

        return builder.build(fightId);
    }

    /**
     * Define the map where the fight takes place
     */
    public TaxCollectorBuilder map(ExplorationMap map) {
        this.map = map;

        return this;
    }

    /**
     * Define the attacker who starts the fight
     */
    public TaxCollectorBuilder initiator(GamePlayer initiator) {
        this.initiator = initiator;

        return this;
    }

    /**
     * Define the related tax collector attack
     */
    public TaxCollectorBuilder attack(TaxCollectorAttack attack) {
        this.attack = attack;

        return this;
    }
}
