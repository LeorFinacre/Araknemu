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

import fr.quatrevieux.araknemu.data.world.entity.fight.ChallengeTemplate;
import fr.quatrevieux.araknemu.data.world.repository.fight.ChallengeTemplateRepository;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.castable.effect.Element;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.event.ElementDamageApplied;
import fr.quatrevieux.araknemu.game.fight.turn.action.Action;
import fr.quatrevieux.araknemu.game.fight.turn.action.ActionResult;
import fr.quatrevieux.araknemu.game.fight.turn.action.event.FightActionStarted;
import fr.quatrevieux.araknemu.game.fight.turn.action.event.FightActionTerminated;
import fr.quatrevieux.araknemu.network.game.out.fight.challenge.FightChallengeResult;
import fr.quatrevieux.araknemu.network.game.out.info.ChallengeFailedBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChallengeModuleTest extends FightBaseCase {
    private ChallengeService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        service = new ChallengeService(container.get(ChallengeTemplateRepository.class), new ChallengeRules(), new Random());
        dataSet.pushChallenge(new ChallengeTemplate(9, "Barbare", 60, 60, 3, 0));
        dataSet.pushChallenge(new ChallengeTemplate(17, "Intouchable", 40, 40, 5, 0));
    }

    @Test
    void notPvmFight() throws Exception {
        Fight fight = createFight();
        fight.register(new ChallengeModule(fight, service));
        fight.nextState();

        assertNull(fight.attachment(FightChallenges.class));
    }

    @Test
    void challengesDisplayedOnFirstTurn() throws Exception {
        Fight fight = startPvmFight();
        FightChallenges challenges = fight.attachment(FightChallenges.class);

        assertEquals(2, challenges.all().size());
        requestStack.assertOne("Gd9;0;;66;0;66;0");
        requestStack.assertOne("Gd17;0;;50;0;50;0");
    }

    @Test
    void failOnDamage() throws Exception {
        Fight fight = startPvmFight();
        Fighter monster = fight.team(1).fighters().stream().findFirst().get();
        requestStack.clear();

        player.fighter().life().damage(monster, 5);

        FightChallenge intouchable = challenge(fight, 17);

        assertFalse(intouchable.running());
        assertFalse(intouchable.succeeded());
        requestStack.assertOne(new FightChallengeResult(17, false));
        requestStack.assertOne(new ChallengeFailedBy(player.name()));

        // Not notified anymore
        requestStack.clear();
        player.fighter().life().damage(monster, 5);
        requestStack.assertNotContainsPrefix("Gd");
        requestStack.assertNotContainsPrefix("Im0188");
    }

    @Test
    void elementDamageShouldBeDirectOnlyDuringAnActionOfTheCaster() throws Exception {
        Fight fight = startPvmFight();
        FightChallenges challenges = fight.attachment(FightChallenges.class);
        Fighter monster = fight.team(1).fighters().stream().findFirst().get();
        List<Boolean> calls = new ArrayList<>();

        challenges.add(new FightChallenge(challenges, new ChallengeTemplate(1, "test", 10, 10, 0, 0), new ChallengeRule() {
            @Override
            public void onElementDamage(FightChallenge challenge, Fighter target, Fighter caster, Element element, boolean direct) {
                calls.add(direct);
            }
        }, null, 10, 10));

        // Out of an action (ex: glyph)
        fight.dispatch(new ElementDamageApplied(monster, player.fighter(), Element.FIRE, -10, false));

        Action action = Mockito.mock(Action.class);
        Mockito.when(action.performer()).thenReturn(player.fighter());
        ActionResult result = Mockito.mock(ActionResult.class);
        Mockito.when(result.success()).thenReturn(true);

        fight.dispatch(new FightActionStarted(action, result));
        fight.dispatch(new ElementDamageApplied(monster, player.fighter(), Element.FIRE, -10, false)); // Direct
        fight.dispatch(new ElementDamageApplied(monster, player.fighter(), Element.FIRE, -10, true)); // Trap
        fight.dispatch(new ElementDamageApplied(player.fighter(), monster, Element.FIRE, -10, false)); // Other caster
        fight.dispatch(new FightActionTerminated(action));
        fight.dispatch(new ElementDamageApplied(monster, player.fighter(), Element.FIRE, -10, false));

        assertEquals(Arrays.asList(false, true, false, false, false), calls);
    }

    @Test
    void finishWon() throws Exception {
        Fight fight = startPvmFight();
        FightChallenges challenges = fight.attachment(FightChallenges.class);
        List<Fighter> monsters = new ArrayList<>(fight.team(1).fighters());
        requestStack.clear();

        EndFightResults results = new EndFightResults(fight, Collections.singletonList(player.fighter()), monsters);

        assertEquals(2.16, ChallengeBonus.experienceRate(results), 0.001);
        assertEquals(2.16, ChallengeBonus.dropRate(results), 0.001);
        assertTrue(challenge(fight, 9).succeeded());
        assertTrue(challenge(fight, 17).succeeded());
        requestStack.assertOne(new FightChallengeResult(9, true));
        requestStack.assertOne(new FightChallengeResult(17, true));

        // Already finished
        requestStack.clear();
        challenges.finish(results);
        requestStack.assertEmpty();
    }

    @Test
    void finishLost() throws Exception {
        Fight fight = startPvmFight();
        List<Fighter> monsters = new ArrayList<>(fight.team(1).fighters());

        EndFightResults results = new EndFightResults(fight, monsters, Collections.singletonList(player.fighter()));

        assertEquals(1.0, ChallengeBonus.experienceRate(results));
        assertEquals(1.0, ChallengeBonus.dropRate(results));
        assertFalse(challenge(fight, 9).succeeded());
        assertFalse(challenge(fight, 17).succeeded());
        requestStack.assertOne(new FightChallengeResult(9, false));
    }

    @Test
    void bonusWithoutChallenges() throws Exception {
        Fight fight = createFight();
        EndFightResults results = new EndFightResults(fight, Collections.singletonList(player.fighter()), Collections.emptyList());

        assertEquals(1.0, ChallengeBonus.experienceRate(results));
        assertEquals(1.0, ChallengeBonus.dropRate(results));
    }

    private Fight startPvmFight() throws Exception {
        Fight fight = createPvmFight();
        fight.register(new ChallengeModule(fight, service));
        fight.nextState();
        requestStack.clear();
        fight.turnList().start();

        return fight;
    }

    private FightChallenge challenge(Fight fight, int id) {
        return fight.attachment(FightChallenges.class).all().stream().filter(c -> c.id() == id).findFirst().get();
    }
}
