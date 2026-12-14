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
package fr.quatrevieux.araknemu.game.fight.challenge.rule;

import fr.arakne.utils.value.constant.Gender;
import fr.quatrevieux.araknemu.data.world.entity.fight.ChallengeTemplate;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.challenge.ChallengeRule;
import fr.quatrevieux.araknemu.game.fight.challenge.ChallengeRules;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenge;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenges;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.PlayableFighter;
import fr.quatrevieux.araknemu.game.fight.map.FightCell;
import fr.quatrevieux.araknemu.game.fight.turn.FightTurn;
import fr.quatrevieux.araknemu.game.spell.Spell;
import fr.quatrevieux.araknemu.game.spell.effect.SpellEffect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChallengeRulesTest extends FightBaseCase {
    private Fight fight;
    private FightChallenges challenges;
    private Fighter fighter;
    private List<Fighter> monsters;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        fight = createPvmFight();
        fighter = player.fighter();
        challenges = new FightChallenges(fight, fighter.team());
        monsters = new ArrayList<>(fight.team(1).fighters());
    }

    @Test
    void registry() {
        ChallengeRules rules = new ChallengeRules();

        assertNotNull(rules.create(1));
        assertNotNull(rules.create(49));
        assertNull(rules.create(7));
        assertNull(rules.create(50));
        assertTrue(rules.incompatible(9, 11));
        assertTrue(rules.incompatible(9, 9));
        assertFalse(rules.incompatible(9, 17));
    }

    @Test
    void spellUsage() {
        Spell spell = Mockito.mock(Spell.class);

        FightChallenge barbarian = challenge(new SpellUsage(false));
        barbarian.rule().onAction(barbarian, fighter, null);
        assertTrue(barbarian.running());
        barbarian.rule().onAction(barbarian, monsters.get(0), spell);
        assertTrue(barbarian.running());
        barbarian.rule().onAction(barbarian, fighter, spell);
        assertFalse(barbarian.running());

        FightChallenge mystic = challenge(new SpellUsage(true));
        mystic.rule().onAction(mystic, fighter, spell);
        assertTrue(mystic.running());
        mystic.rule().onAction(mystic, fighter, null);
        assertFalse(mystic.running());
    }

    @Test
    void sameActionOnce() {
        Spell spell = Mockito.mock(Spell.class);
        Mockito.when(spell.id()).thenReturn(3);

        FightChallenge challenge = challenge(new SameActionOnce(false));
        challenge.rule().onAction(challenge, fighter, spell);
        challenge.rule().onAction(challenge, fighter, null);
        assertTrue(challenge.running());
        challenge.rule().onAction(challenge, fighter, spell);
        assertFalse(challenge.running());
    }

    @Test
    void sameAction() {
        Spell spell = Mockito.mock(Spell.class);
        Mockito.when(spell.id()).thenReturn(3);

        FightChallenge challenge = challenge(new SameAction());
        challenge.rule().onAction(challenge, fighter, spell);
        challenge.rule().onAction(challenge, fighter, spell);
        assertTrue(challenge.running());
        challenge.rule().onAction(challenge, fighter, null);
        assertFalse(challenge.running());
    }

    @Test
    void forbiddenEffects() {
        SpellEffect effect = Mockito.mock(SpellEffect.class);
        Mockito.when(effect.effect()).thenReturn(127);
        Spell spell = Mockito.mock(Spell.class);
        Mockito.when(spell.effects()).thenReturn(Collections.singletonList(effect));

        FightChallenge allowed = challenge(new ForbiddenEffects(84, 101, 168));
        allowed.rule().onAction(allowed, fighter, spell);
        assertTrue(allowed.running());

        FightChallenge forbidden = challenge(new ForbiddenEffects(77, 127, 169));
        forbidden.rule().onAction(forbidden, monsters.get(0), spell);
        assertTrue(forbidden.running());
        forbidden.rule().onAction(forbidden, fighter, spell);
        assertFalse(forbidden.running());
    }

    @Test
    void noDamageTaken() {
        FightChallenge challenge = challenge(new NoDamageTaken());
        challenge.rule().onLifeChanged(challenge, monsters.get(0), fighter, -10);
        challenge.rule().onLifeChanged(challenge, fighter, fighter, 10);
        assertTrue(challenge.running());
        challenge.rule().onLifeChanged(challenge, fighter, monsters.get(0), -10);
        assertFalse(challenge.running());
    }

    @Test
    void noHeal() {
        FightChallenge challenge = challenge(new NoHeal(false));
        challenge.rule().onLifeChanged(challenge, monsters.get(0), monsters.get(1), 10);
        assertTrue(challenge.running());
        challenge.rule().onLifeChanged(challenge, fighter, fighter, 10);
        assertFalse(challenge.running());
    }

    @Test
    void killTargetFirst() {
        FightChallenge challenge = challenge(new KillTarget(true));
        Fighter target = challenge.target();
        Fighter other = monsters.get(0) == target ? monsters.get(1) : monsters.get(0);

        assertTrue(monsters.contains(target));

        other.life().kill(fighter);
        challenge.rule().onFighterDie(challenge, other, fighter);
        assertFalse(challenge.running());
        assertFalse(challenge.succeeded());

        challenge = challenge(new KillTarget(true));
        target = challenge.target();
        challenge.rule().onFighterDie(challenge, target, fighter);
        assertTrue(challenge.succeeded());
    }

    @Test
    void killTargetLast() {
        FightChallenge challenge = challenge(new KillTarget(false));
        Fighter target = challenge.target();

        target.life().kill(fighter);
        challenge.rule().onFighterDie(challenge, target, fighter);
        assertFalse(challenge.running());
    }

    @Test
    void elitist() {
        FightChallenge challenge = challenge(new Elitist());
        Fighter target = challenge.target();
        Fighter other = monsters.get(0) == target ? monsters.get(1) : monsters.get(0);

        challenge.rule().onLifeChanged(challenge, target, fighter, -10);
        assertTrue(challenge.running());
        challenge.rule().onLifeChanged(challenge, other, fighter, -10);
        assertFalse(challenge.running());
    }

    @Test
    void focus() {
        FightChallenge failed = challenge(new Focus());
        failed.rule().onLifeChanged(failed, monsters.get(0), fighter, -10);
        failed.rule().onLifeChanged(failed, monsters.get(1), fighter, -10);
        assertFalse(failed.running());

        FightChallenge challenge = challenge(new Focus());

        challenge.rule().onLifeChanged(challenge, monsters.get(0), fighter, -10);
        challenge.rule().onLifeChanged(challenge, monsters.get(0), fighter, -10);
        assertTrue(challenge.running());

        monsters.get(0).life().kill(fighter);
        challenge.rule().onFighterDie(challenge, monsters.get(0), fighter);
        challenge.rule().onLifeChanged(challenge, monsters.get(1), fighter, -10);
        assertTrue(challenge.running());
    }

    @Test
    void killOrder() {
        Fighter lowest = monsters.get(0).level() <= monsters.get(1).level() ? monsters.get(0) : monsters.get(1);
        Fighter highest = lowest == monsters.get(0) ? monsters.get(1) : monsters.get(0);

        FightChallenge cruel = challenge(new KillOrder(true));
        highest.life().kill(fighter);
        cruel.rule().onFighterDie(cruel, highest, fighter);

        FightChallenge ordered = challenge(new KillOrder(false));
        ordered.rule().onFighterDie(ordered, highest, fighter);

        assertTrue(ordered.running());
        assertTrue(lowest.level() == highest.level() ? cruel.running() : !cruel.running());
    }

    @Test
    void killerGender() {
        Gender gender = player.spriteInfo().gender();
        Gender opposite = gender == Gender.MALE ? Gender.FEMALE : Gender.MALE;

        FightChallenge allowed = challenge(new KillerGender(gender));
        allowed.rule().onFighterDie(allowed, monsters.get(0), fighter);
        assertTrue(allowed.running());

        FightChallenge forbidden = challenge(new KillerGender(opposite));
        forbidden.rule().onFighterDie(forbidden, monsters.get(0), fighter);
        assertFalse(forbidden.running());
    }

    @Test
    void lowestLevelKiller() {
        assertTrue(new LowestLevelKiller(false).eligible(challenges));
        assertFalse(new LowestLevelKiller(true).eligible(challenges));

        FightChallenge challenge = challenge(new LowestLevelKiller(false));
        challenge.rule().onFighterDie(challenge, monsters.get(0), fighter);
        assertTrue(challenge.running());
        challenge.rule().onFighterDie(challenge, monsters.get(1), monsters.get(0));
        assertFalse(challenge.running());
    }

    @Test
    void noAllyDeath() {
        assertFalse(new NoAllyDeath(true).eligible(challenges));

        FightChallenge challenge = challenge(new NoAllyDeath(false));
        challenge.rule().onFighterDie(challenge, monsters.get(0), fighter);
        assertTrue(challenge.running());
        challenge.rule().onFighterDie(challenge, fighter, monsters.get(0));
        assertFalse(challenge.running());
    }

    @Test
    void sharedKills() {
        FightChallenge challenge = challenge(new SharedKills(true, false));
        assertFalse(challenge.rule().succeeded(challenge));

        challenge.rule().onFighterDie(challenge, monsters.get(0), fighter);
        assertTrue(challenge.rule().succeeded(challenge));

        FightChallenge duel = challenge(new SharedKills(false, true));
        duel.rule().onLifeChanged(duel, monsters.get(0), fighter, -10);
        duel.rule().onLifeChanged(duel, monsters.get(0), fighter, -10);
        assertTrue(duel.running());
    }

    @Test
    void twoKillsPerTurn() {
        FightChallenge challenge = challenge(new TwoKillsPerTurn());
        assertTrue(challenge.rule().succeeded(challenge));

        challenge.rule().onFighterDie(challenge, monsters.get(0), fighter);
        assertFalse(challenge.rule().succeeded(challenge));

        challenge.rule().onFighterDie(challenge, monsters.get(1), fighter);
        assertTrue(challenge.rule().succeeded(challenge));
    }

    @Test
    void turnRules() throws Exception {
        fight.nextState();
        fight.turnList().start();
        FightTurn turn = fight.turnList().current().get();

        FightChallenge zombie = challenge(new ExactMovementPoints());
        zombie.rule().onTurnTerminated(zombie, turn);
        assertFalse(zombie.running());

        FightChallenge moving = challenge(new ExactMovementPoints());
        moving.rule().onTurnStarted(moving, turn);
        moving.rule().onMovementPointsUsed(moving, fighter, 1);
        assertTrue(moving.running());
        moving.rule().onMovementPointsUsed(moving, monsters.get(0), 3);
        assertTrue(moving.running());
        moving.rule().onTurnStarted(moving, turn);
        moving.rule().onMovementPointsUsed(moving, fighter, 1);
        moving.rule().onMovementPointsUsed(moving, fighter, 1);
        assertFalse(moving.running());

        FightChallenge nomad = challenge(new UseAllPoints(true));
        nomad.rule().onTurnTerminated(nomad, turn);
        assertFalse(nomad.running());

        FightChallenge statue = challenge(new Statue());
        statue.rule().onTurnStarted(statue, turn);
        statue.rule().onTurnTerminated(statue, turn);
        assertTrue(statue.running());

        FightChallenge blitzkrieg = challenge(new Blitzkrieg());
        blitzkrieg.rule().onLifeChanged(blitzkrieg, fighter, monsters.get(0), -10);
        blitzkrieg.rule().onTurnStarted(blitzkrieg, turn);
        assertTrue(blitzkrieg.running());
    }

    @Test
    void turnEndAdjacency() {
        FightTurn turn = Mockito.mock(FightTurn.class);
        Mockito.when(turn.fighter()).thenReturn((PlayableFighter) fighter);

        assertTrue(monsters.stream().noneMatch(monster -> fighter.cell().coordinate().distance(monster.cell()) == 1));

        // Hardi : not adjacent to a living enemy
        FightChallenge bold = challenge(new TurnEndAdjacency(true, true));
        bold.rule().onTurnTerminated(bold, turn);
        assertFalse(bold.running());

        // Pusillanime : not adjacent to an enemy
        FightChallenge coward = challenge(new TurnEndAdjacency(true, false));
        coward.rule().onTurnTerminated(coward, turn);
        assertTrue(coward.running());

        // Collant and Anachorète : no ally to be adjacent to
        FightChallenge sticky = challenge(new TurnEndAdjacency(false, true));
        sticky.rule().onTurnTerminated(sticky, turn);
        assertTrue(sticky.running(), "Cannot be adjacent to an ally without ally");

        FightChallenge anchorite = challenge(new TurnEndAdjacency(false, false));
        anchorite.rule().onTurnTerminated(anchorite, turn);
        assertTrue(anchorite.running());

        // Turn of a monster : ignored
        FightTurn monsterTurn = Mockito.mock(FightTurn.class);
        Mockito.when(monsterTurn.fighter()).thenReturn((PlayableFighter) monsters.get(0));
        FightChallenge ignored = challenge(new TurnEndAdjacency(true, true));
        ignored.rule().onTurnTerminated(ignored, monsterTurn);
        assertTrue(ignored.running());
    }

    @Test
    void turnEndAdjacencyNextToEnemy() {
        FightTurn turn = Mockito.mock(FightTurn.class);
        Mockito.when(turn.fighter()).thenReturn((PlayableFighter) fighter);

        Fighter monster = monsters.get(0);
        FightCell adjacent = null;

        for (int cellId = 0; cellId < fight.map().size(); ++cellId) {
            FightCell cell = fight.map().get(cellId);

            if (cell.walkable() && cell.fighter() == null && cell.coordinate().distance(monster.cell()) == 1) {
                adjacent = cell;
                break;
            }
        }

        fighter.move(adjacent);

        FightChallenge bold = challenge(new TurnEndAdjacency(true, true));
        bold.rule().onTurnTerminated(bold, turn);
        assertTrue(bold.running());

        FightChallenge coward = challenge(new TurnEndAdjacency(true, false));
        coward.rule().onTurnTerminated(coward, turn);
        assertFalse(coward.running());
    }

    @Test
    void turnEndAdjacencyAllEnemiesDead() {
        FightTurn turn = Mockito.mock(FightTurn.class);
        Mockito.when(turn.fighter()).thenReturn((PlayableFighter) fighter);

        // The last enemy is killed during the last turn of the fight
        monsters.forEach(monster -> monster.life().kill(fighter));

        FightChallenge bold = challenge(new TurnEndAdjacency(true, true));
        bold.rule().onTurnTerminated(bold, turn);
        assertTrue(bold.running());
    }

    private FightChallenge challenge(ChallengeRule rule) {
        return new FightChallenge(
            challenges,
            new ChallengeTemplate(1, "test", 10, 10, 0, 0),
            rule,
            rule.target(challenges, new Random()),
            10,
            10
        );
    }
}
