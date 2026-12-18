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

package fr.quatrevieux.araknemu.game.fight.challenge;

import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.network.game.out.fight.challenge.FightChallengeInfo;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Challenges of a fight
 * This object is attached to the fight : {@link Fight#attachment(Class)}
 */
public final class FightChallenges {
    private final Fight fight;
    private final FightTeam team;
    private final List<FightChallenge> challenges = new ArrayList<>();

    private boolean finished = false;

    /**
     * @param fight The fight
     * @param team The team of the players which must realize the challenges
     */
    public FightChallenges(Fight fight, FightTeam team) {
        this.fight = fight;
        this.team = team;
    }

    public Fight fight() {
        return fight;
    }

    /**
     * The team of the players which must realize the challenges
     */
    public FightTeam team() {
        return team;
    }

    /**
     * All the drawn challenges
     */
    public List<FightChallenge> all() {
        return Collections.unmodifiableList(challenges);
    }

    /**
     * Add a drawn challenge
     */
    public void add(FightChallenge challenge) {
        challenges.add(challenge);
    }

    /**
     * Send the challenges to the team
     */
    public void start() {
        for (FightChallenge challenge : challenges) {
            team.send(new FightChallengeInfo(challenge));
        }
    }

    /**
     * Apply an action on each running challenge
     */
    public void forEachRunning(Consumer<FightChallenge> action) {
        for (FightChallenge challenge : challenges) {
            if (challenge.running()) {
                action.accept(challenge);
            }
        }
    }

    /**
     * Check the remaining challenges at the end of the fight
     * The challenges fail if the team has lost. This method can be called several times.
     *
     * @param results The fight results
     */
    public void finish(EndFightResults results) {
        if (finished) {
            return;
        }

        finished = true;

        final boolean won = results.winners().stream().anyMatch(fighter -> fighter.team() == team);

        forEachRunning(challenge -> {
            if (won && challenge.rule().succeeded(challenge)) {
                challenge.succeed();
            } else {
                challenge.fail(null);
            }
        });
    }

    /**
     * Total experience bonus, in percent, of the succeed challenges
     */
    public @NonNegative int experienceBonus() {
        int bonus = 0;

        for (FightChallenge challenge : challenges) {
            if (challenge.succeeded()) {
                bonus += challenge.experienceBonus();
            }
        }

        return bonus;
    }

    /**
     * Total drop bonus, in percent, of the succeed challenges
     */
    public @NonNegative int dropBonus() {
        int bonus = 0;

        for (FightChallenge challenge : challenges) {
            if (challenge.succeeded()) {
                bonus += challenge.dropBonus();
            }
        }

        return bonus;
    }

    /**
     * The characters of the team (players, without invocations)
     */
    public List<Fighter> characters() {
        return team.fighters().stream()
            .filter(this::isCharacter)
            .collect(Collectors.toList())
        ;
    }

    /**
     * The enemies of the team, without invocations
     */
    public List<Fighter> enemies() {
        final List<Fighter> enemies = new ArrayList<>();

        for (FightTeam other : fight.teams()) {
            if (other != team) {
                addMainFighters(enemies, other.fighters());
            }
        }

        return enemies;
    }

    /**
     * The alive enemies of the team, without invocations
     */
    public List<Fighter> aliveEnemies() {
        return enemies().stream().filter(fighter -> !fighter.dead()).collect(Collectors.toList());
    }

    /**
     * Check if the fighter is a character of the team (i.e. a player, and not an invocation)
     */
    public boolean isCharacter(Fighter fighter) {
        return fighter.team() == team && !fighter.invoked() && fighter instanceof PlayerFighter;
    }

    /**
     * Check if the fighter is a member of the team, invocations included
     */
    public boolean isAlly(Fighter fighter) {
        return fighter.team() == team;
    }

    /**
     * Check if the fighter is an enemy of the team, without invocations
     */
    public boolean isEnemy(Fighter fighter) {
        return fighter.team() != team && !fighter.invoked();
    }

    /**
     * Get the fighter which controls the given fighter : the invoker of an invocation, or the fighter itself
     */
    public Fighter owner(Fighter fighter) {
        Fighter owner = fighter;
        Fighter invoker = owner.invoker();

        while (invoker != null) {
            owner = invoker;
            invoker = owner.invoker();
        }

        return owner;
    }

    /**
     * Check if the level gap between the two lowest level characters is higher than 10 (i.e. the team has a "mule")
     */
    public boolean hasMule() {
        final List<Integer> levels = characters().stream().map(Fighter::level).sorted().collect(Collectors.toList());

        return levels.size() >= 2 && levels.get(1) - levels.get(0) > 10;
    }

    private static void addMainFighters(List<Fighter> list, Collection<Fighter> fighters) {
        for (Fighter fighter : fighters) {
            if (!fighter.invoked()) {
                list.add(fighter);
            }
        }
    }
}
