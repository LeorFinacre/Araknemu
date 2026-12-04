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

package fr.quatrevieux.araknemu.game.fight.team;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.fight.JoinFightError;
import fr.quatrevieux.araknemu.game.fight.exception.JoinFightException;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterFactory;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.taxcollector.TaxCollectorFighter;
import fr.quatrevieux.araknemu.game.fight.map.FightCell;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttack;
import fr.quatrevieux.araknemu.game.spell.SpellList;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Team of an attacked tax collector
 *
 * The team contains the tax collector, and its defenders
 * Only the registered defenders can join the team
 * The team is considered as dead when the tax collector is dead, even if some defenders are still alive
 */
public final class TaxCollectorTeam implements FightTeam {
    /**
     * The team type, used by the client to display the tax collector flag
     */
    public static final int TYPE = 3;

    private final TaxCollectorAttack attack;
    private final List<FightCell> startPlaces;
    private final int number;
    private final TaxCollectorFighter taxCollector;
    private final List<Fighter> fighters = new ArrayList<>();
    private final TeamOptions options;

    @SuppressWarnings({"assignment", "argument", "return"})
    public TaxCollectorTeam(TaxCollectorAttack attack, List<FightCell> startPlaces, int number, FighterFactory fighterFactory, SpellList spells) {
        this.attack = attack;
        this.startPlaces = startPlaces;
        this.number = number;
        this.options = new DefaultTeamOptions(this);

        this.taxCollector = fighterFactory.generate(id -> new TaxCollectorFighter(id, attack.taxCollector(), this, spells));
        this.fighters.add(taxCollector);
    }

    @Override
    public Fighter leader() {
        return taxCollector;
    }

    @Override
    public int id() {
        return attack.taxCollector().id();
    }

    @Override
    public int cell() {
        return attack.taxCollector().position().cell();
    }

    @Override
    public int type() {
        return TYPE;
    }

    @Override
    public Alignment alignment() {
        return Alignment.NONE;
    }

    @Override
    public int number() {
        return number;
    }

    @Override
    public List<FightCell> startPlaces() {
        return startPlaces;
    }

    @Override
    public Collection<Fighter> fighters() {
        return Collections.unmodifiableCollection(fighters);
    }

    @Override
    public void send(Object packet) {
        for (Fighter fighter : fighters) {
            fighter.apply(new FighterOperation() {
                @Override
                public void onPlayer(PlayerFighter fighter) {
                    fighter.send(packet);
                }
            });
        }
    }

    @Override
    public boolean alive() {
        return !taxCollector.dead();
    }

    @Override
    public TeamOptions options() {
        return options;
    }

    @Override
    public void join(Fighter fighter) throws JoinFightException {
        fighter.apply(new FighterOperation() {
            @Override
            public void onPlayer(PlayerFighter fighter) {
                if (!attack.isDefender(fighter.player())) {
                    throw new JoinFightException(JoinFightError.TEAM_CLOSED);
                }

                if (fighters.size() >= startPlaces.size()) {
                    throw new JoinFightException(JoinFightError.TEAM_FULL);
                }

                fighter.setTeam(TaxCollectorTeam.this);
                fighters.add(fighter);
            }

            @Override
            public void onGenericFighter(Fighter fighter) {
                throw new JoinFightException(JoinFightError.TEAM_CLOSED);
            }
        });
    }

    @Override
    public void kick(Fighter fighter) {
        if (fighter == taxCollector) {
            throw new UnsupportedOperationException("The tax collector cannot be kicked");
        }

        fighters.remove(fighter);
    }

    /**
     * Get the tax collector fighter
     */
    public TaxCollectorFighter taxCollector() {
        return taxCollector;
    }

    /**
     * Get the related attack
     */
    public TaxCollectorAttack attack() {
        return attack;
    }
}
