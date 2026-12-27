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
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttack;
import fr.quatrevieux.araknemu.game.fight.JoinFightError;
import fr.quatrevieux.araknemu.game.fight.exception.JoinFightException;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterFactory;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.map.FightCell;
import fr.quatrevieux.araknemu.game.monster.Monster;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Team of a conquest prism : the prism, and its defenders
 * Only the registered defenders which are not reservists can join the team
 */
public final class PrismTeam implements FightTeam {
    private final PrismAttack attack;
    private final List<FightCell> startPlaces;
    private final int number;
    private final Fighter prism;
    private final List<Fighter> fighters = new ArrayList<>();
    private final TeamOptions options;

    /**
     * @param attack The prism attack
     * @param startPlaces The team start places
     * @param number The team number
     * @param fighterFactory Factory used to create the prism fighter
     * @param monster The monster of the prism
     */
    @SuppressWarnings({"assignment", "argument", "method.invocation"})
    public PrismTeam(PrismAttack attack, List<FightCell> startPlaces, int number, FighterFactory fighterFactory, Monster monster) {
        this.attack = attack;
        this.startPlaces = startPlaces;
        this.number = number;
        this.options = new DefaultTeamOptions(this);

        this.prism = fighterFactory.create(monster, this);
        this.fighters.add(prism);
    }

    @Override
    public Fighter leader() {
        return prism;
    }

    @Override
    public int id() {
        return attack.prism().id();
    }

    @Override
    public int cell() {
        return attack.prism().position().cell();
    }

    @Override
    public int type() {
        return 0;
    }

    @Override
    public Alignment alignment() {
        return attack.prism().alignment();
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
        return !prism.dead();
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
                if (!attack.fighters().contains(fighter.player())) {
                    throw new JoinFightException(JoinFightError.TEAM_CLOSED);
                }

                if (fighters.size() >= startPlaces.size()) {
                    throw new JoinFightException(JoinFightError.TEAM_FULL);
                }

                fighter.setTeam(PrismTeam.this);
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
        if (fighter == prism) {
            throw new UnsupportedOperationException("The prism cannot be kicked");
        }

        fighters.remove(fighter);
    }

    /**
     * The prism fighter
     */
    public Fighter prism() {
        return prism;
    }

    /**
     * The prism attack
     */
    public PrismAttack attack() {
        return attack;
    }
}
