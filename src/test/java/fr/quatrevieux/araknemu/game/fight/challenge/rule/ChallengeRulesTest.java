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
import fr.quatrevieux.araknemu.game.fight.castable.effect.Element;
import fr.quatrevieux.araknemu.game.fight.castable.spell.LaunchedSpells;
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
import fr.quatrevieux.araknemu.game.spell.SpellConstraints;
import fr.quatrevieux.araknemu.game.spell.effect.SpellEffect;
import fr.quatrevieux.araknemu.network.game.out.fight.CellShown;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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
        assertNull(rules.create(13));
        assertNull(rules.create(50));
        assertTrue(rules.incompatible(9, 11));
        assertTrue(rules.incompatible(9, 9));
        assertFalse(rules.incompatible(9, 17));

        for (int id : new int[] {7, 12, 14, 15, 19, 20, 34, 35, 47}) {
            assertNotNull(rules.create(id), "Challenge " + id);
        }

        assertTrue(rules.incompatible(7, 12), "Only one spell to cast when available");
        assertTrue(rules.incompatible(14, 6), "Casino Royal and Versatile");
        assertTrue(rules.incompatible(14, 9), "Casino Royal and Barbare");
        assertTrue(rules.incompatible(47, 33), "Contamination and Survivant");
        assertTrue(rules.incompatible(47, 49), "Contamination and Protégez vos mules");
        assertTrue(rules.incompatible(34, 35));
        assertFalse(rules.incompatible(7, 47));
    }

    @Test
    void castWhenAvailableEligibility() {
        Spell known = fighter.spells().iterator().next();

        assertTrue(new CastWhenAvailable(known.id(), 1).eligible(challenges));
        assertTrue(new CastWhenAvailable(known.id(), known.level()).eligible(challenges));
        assertFalse(new CastWhenAvailable(known.id(), known.level() + 1).eligible(challenges));
        assertFalse(new CastWhenAvailable(999999, 1).eligible(challenges));
    }

    @Test
    void castWhenAvailable() {
        Spell known = fighter.spells().iterator().next();
        FightTurn turn = Mockito.mock(FightTurn.class);
        Mockito.when(turn.fighter()).thenReturn((PlayableFighter) fighter);

        // Not cast while available
        FightChallenge notCast = challenge(new CastWhenAvailable(known.id(), 1));
        notCast.rule().onTurnStarted(notCast, turn);
        notCast.rule().onTurnTerminated(notCast, turn);
        assertFalse(notCast.running());

        // Cast during the turn
        FightChallenge cast = challenge(new CastWhenAvailable(known.id(), 1));
        cast.rule().onTurnStarted(cast, turn);
        cast.rule().onAction(cast, fighter, known);
        cast.rule().onTurnTerminated(cast, turn);
        assertTrue(cast.running());

        // The next turn, the spell is available again
        cast.rule().onTurnStarted(cast, turn);
        cast.rule().onTurnTerminated(cast, turn);
        assertFalse(cast.running());

        // Spell not known by the fighter
        FightChallenge unknown = challenge(new CastWhenAvailable(999999, 1));
        unknown.rule().onTurnStarted(unknown, turn);
        unknown.rule().onTurnTerminated(unknown, turn);
        assertTrue(unknown.running());

        // Turn of a monster
        FightTurn monsterTurn = Mockito.mock(FightTurn.class);
        Mockito.when(monsterTurn.fighter()).thenReturn((PlayableFighter) monsters.get(0));
        FightChallenge monster = challenge(new CastWhenAvailable(known.id(), 1));
        monster.rule().onTurnStarted(monster, monsterTurn);
        monster.rule().onTurnTerminated(monster, monsterTurn);
        assertTrue(monster.running());
    }

    @Test
    void castWhenAvailableOnCooldown() {
        Spell known = fighter.spells().iterator().next();
        FightTurn turn = Mockito.mock(FightTurn.class);
        Mockito.when(turn.fighter()).thenReturn((PlayableFighter) fighter);

        SpellConstraints constraints = Mockito.mock(SpellConstraints.class);
        Mockito.when(constraints.launchDelay()).thenReturn(2);
        Spell castSpell = Mockito.mock(Spell.class);
        Mockito.when(castSpell.id()).thenReturn(known.id());
        Mockito.when(castSpell.constraints()).thenReturn(constraints);

        LaunchedSpells history = new LaunchedSpells();
        history.push(castSpell, fighter.cell());
        fighter.attach(history);

        FightChallenge challenge = challenge(new CastWhenAvailable(known.id(), 1));
        challenge.rule().onTurnStarted(challenge, turn);
        challenge.rule().onTurnTerminated(challenge, turn);
        assertTrue(challenge.running(), "The spell is not available");
    }

    @Test
    void indirectKills() {
        Fighter monster = monsters.get(0);
        FightChallenge challenge = challenge(new IndirectKills());

        challenge.rule().onElementDamage(challenge, monster, fighter, Element.FIRE, true);
        assertTrue(challenge.running(), "Not killed");

        monster.life().kill(fighter);

        challenge.rule().onElementDamage(challenge, monster, fighter, Element.FIRE, false);
        assertTrue(challenge.running(), "Killed by a trap or a glyph");

        challenge.rule().onElementDamage(challenge, fighter, monster, Element.FIRE, true);
        assertTrue(challenge.running(), "Damage of a monster");

        challenge.rule().onElementDamage(challenge, monster, fighter, Element.FIRE, true);
        assertFalse(challenge.running());
    }

    @Test
    void sameElement() {
        FightChallenge challenge = challenge(new SameElement());

        challenge.rule().onElementDamage(challenge, monsters.get(0), fighter, Element.FIRE, true);
        challenge.rule().onElementDamage(challenge, monsters.get(1), fighter, Element.FIRE, false);
        challenge.rule().onElementDamage(challenge, fighter, monsters.get(0), Element.WATER, true);
        challenge.rule().onElementDamage(challenge, fighter, fighter, Element.WATER, true);
        assertTrue(challenge.running());

        challenge.rule().onElementDamage(challenge, monsters.get(0), fighter, Element.WATER, true);
        assertFalse(challenge.running());
    }

    @Test
    void unpredictable() {
        FightChallenge challenge = challenge(new Unpredictable());
        assertNotNull(challenge.target());

        FightTurn turn = Mockito.mock(FightTurn.class);
        Mockito.when(turn.fighter()).thenReturn((PlayableFighter) fighter);
        requestStack.clear();

        challenge.rule().onTurnStarted(challenge, turn);
        Fighter target = challenge.target();
        Fighter other = monsters.get(0) == target ? monsters.get(1) : monsters.get(0);
        // The challenge is not sent again : the client would display it twice
        requestStack.assertNotContainsPrefix("Gd");
        requestStack.assertOne(new CellShown(target, target.cell().id()));

        // Turn of a monster : the target is kept
        FightTurn monsterTurn = Mockito.mock(FightTurn.class);
        Mockito.when(monsterTurn.fighter()).thenReturn((PlayableFighter) monsters.get(0));
        challenge.rule().onTurnStarted(challenge, monsterTurn);
        assertSame(target, challenge.target());

        challenge.rule().onLifeChanged(challenge, target, fighter, -10);
        challenge.rule().onLifeChanged(challenge, fighter, other, -10);
        assertTrue(challenge.running());

        challenge.rule().onLifeChanged(challenge, other, fighter, -10);
        assertFalse(challenge.running());
    }

    @Test
    void designatedKillOrder() {
        FightChallenge challenge = challenge(new DesignatedKillOrder());
        Fighter target = challenge.target();
        Fighter other = monsters.get(0) == target ? monsters.get(1) : monsters.get(0);

        target.life().kill(fighter);
        challenge.rule().onFighterDie(challenge, target, fighter);
        assertTrue(challenge.running());
        assertSame(other, challenge.target(), "The next target is designated");

        challenge.rule().onFighterDie(challenge, fighter, other);
        assertTrue(challenge.running(), "Death of an ally");

        FightChallenge failed = challenge(new DesignatedKillOrder());
        Fighter notTarget = failed.target() == monsters.get(0) ? monsters.get(1) : monsters.get(0);
        failed.rule().onFighterDie(failed, notTarget, fighter);
        assertFalse(failed.running());
    }

    @Test
    void contamination() {
        FightChallenge challenge = challenge(new Contamination());
        FightTurn turn = Mockito.mock(FightTurn.class);
        Mockito.when(turn.fighter()).thenReturn((PlayableFighter) fighter);

        challenge.rule().onTurnStarted(challenge, turn);
        challenge.rule().onLifeChanged(challenge, monsters.get(0), fighter, -10);
        challenge.rule().onLifeChanged(challenge, fighter, monsters.get(0), 10);
        assertTrue(challenge.running(), "Not contaminated");

        challenge.rule().onLifeChanged(challenge, fighter, monsters.get(0), -10);
        challenge.rule().onTurnStarted(challenge, turn);
        challenge.rule().onLifeChanged(challenge, fighter, monsters.get(0), -10); // Do not reset the counter
        challenge.rule().onTurnStarted(challenge, turn);
        assertTrue(challenge.running());

        challenge.rule().onTurnStarted(challenge, turn);
        assertFalse(challenge.running());
    }

    @Test
    void contaminationAllyKilled() {
        FightChallenge challenge = challenge(new Contamination());
        FightTurn turn = Mockito.mock(FightTurn.class);
        Mockito.when(turn.fighter()).thenReturn((PlayableFighter) fighter);

        challenge.rule().onLifeChanged(challenge, fighter, monsters.get(0), -10);
        challenge.rule().onFighterDie(challenge, fighter, monsters.get(0));

        for (int i = 0; i < 5; ++i) {
            challenge.rule().onTurnStarted(challenge, turn);
        }

        assertTrue(challenge.running());
    }

    @Test
    void killOrderEligibility() {
        boolean differentLevels = monsters.stream().mapToInt(Fighter::level).distinct().count() >= 2;

        assertEquals(differentLevels, new KillOrder(true).eligible(challenges));
        assertEquals(differentLevels, new KillOrder(false).eligible(challenges));
    }

    @Test
    void spellEffectsEligibility() {
        int knownEffect = fighter.spells().iterator().next().effects().get(0).effect();

        assertTrue(new ForbiddenEffects(knownEffect).eligible(challenges));
        assertFalse(new ForbiddenEffects(99999).eligible(challenges));

        boolean canHeal = false;

        for (Spell spell : fighter.spells()) {
            for (SpellEffect effect : spell.effects()) {
                canHeal = canHeal || effect.effect() == 81 || effect.effect() == 108 || effect.effect() == 143 || effect.effect() == 786;
            }
        }

        assertEquals(canHeal, new NoHeal(false).eligible(challenges));
        assertEquals(canHeal, new NoHeal(true).eligible(challenges));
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
