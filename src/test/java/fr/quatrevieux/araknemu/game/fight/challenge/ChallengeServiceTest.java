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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChallengeServiceTest extends FightBaseCase {
    private ChallengeService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        service = new ChallengeService(container.get(ChallengeTemplateRepository.class), new ChallengeRules(), new Random());
    }

    @Test
    void name() {
        assertEquals("fight.challenge", service.name());
    }

    @Test
    void createNotPvm() throws Exception {
        assertNull(service.create(createFight()));
    }

    @Test
    void createWithoutTemplates() throws Exception {
        FightChallenges challenges = service.create(createPvmFight());

        assertTrue(challenges.all().isEmpty());
        assertSame(player.fighter().team(), challenges.team());
    }

    @Test
    void createShouldDrawTwoChallenges() throws Exception {
        dataSet.pushChallenge(new ChallengeTemplate(9, "Barbare", 60, 60, 3, 0));
        dataSet.pushChallenge(new ChallengeTemplate(17, "Intouchable", 40, 40, 5, 0));

        FightChallenges challenges = service.create(createPvmFight());

        assertEquals(2, challenges.all().size());
        assertEquals(Set.of(9, 17), ids(challenges));

        FightChallenge intouchable = challenges.all().stream().filter(c -> c.id() == 17).findFirst().get();

        assertEquals(50, intouchable.experienceBonus()); // 40 + 5 * 2 monsters
        assertEquals(50, intouchable.dropBonus());
        assertNull(intouchable.target());
        assertTrue(intouchable.running());
    }

    @Test
    void createShouldIgnoreIncompatibleChallenges() throws Exception {
        dataSet.pushChallenge(new ChallengeTemplate(9, "Barbare", 60, 60, 3, 0));
        dataSet.pushChallenge(new ChallengeTemplate(11, "Mystique", 60, 60, 5, 0));

        for (int i = 0; i < 10; ++i) {
            assertEquals(1, service.create(createPvmFight()).all().size());
        }
    }

    @Test
    void createShouldIgnoreNotImplementedChallenges() throws Exception {
        dataSet.pushChallenge(new ChallengeTemplate(7, "Jardinier", 15, 15, 1, 0));

        assertTrue(service.create(createPvmFight()).all().isEmpty());
    }

    @Test
    void createShouldCheckConditions() throws Exception {
        dataSet.pushChallenge(new ChallengeTemplate(33, "Survivant", 15, 15, 2, ChallengeTemplate.SEVERAL_ALLIES));
        dataSet.pushChallenge(new ChallengeTemplate(28, "Ni pioutes ni soumises", 35, 35, 2, ChallengeTemplate.BOTH_GENDERS));
        dataSet.pushChallenge(new ChallengeTemplate(48, "Les mules d'abord", 95, 95, 5, 0));
        dataSet.pushChallenge(new ChallengeTemplate(3, "Désigné volontaire", 20, 20, 4, ChallengeTemplate.SEVERAL_ENEMIES | ChallengeTemplate.EVEN_ENEMIES | ChallengeTemplate.MORE_ENEMIES));

        Fight fight = createPvmFight();
        FightChallenges challenges = service.create(fight);

        assertEquals(Set.of(3), ids(challenges));
        assertTrue(fight.team(1).fighters().contains(challenges.all().get(0).target()));
    }

    @Test
    void sharedKillsChallengesShouldNotBeDrawnForASinglePlayer() throws Exception {
        // Conditions of the 2026-12-14 data fix : several allies and at least as many enemies as allies
        dataSet.pushChallenge(new ChallengeTemplate(44, "Partage", 30, 30, 3, ChallengeTemplate.SEVERAL_ALLIES | ChallengeTemplate.MORE_ENEMIES));
        dataSet.pushChallenge(new ChallengeTemplate(46, "Chacun son monstre", 65, 65, 10, ChallengeTemplate.SEVERAL_ALLIES | ChallengeTemplate.MORE_ENEMIES));
        dataSet.pushChallenge(new ChallengeTemplate(17, "Intouchable", 40, 40, 5, 0));

        assertEquals(Set.of(17), ids(service.create(createPvmFight())));
    }

    @Test
    void preloadShouldLoadTemplates() throws Exception {
        dataSet.pushChallenge(new ChallengeTemplate(17, "Intouchable", 40, 40, 5, 0));

        service.preload(container.get(org.apache.logging.log4j.Logger.class));
        dataSet.pushChallenge(new ChallengeTemplate(9, "Barbare", 60, 60, 3, 0));

        assertEquals(Set.of(17), ids(service.create(createPvmFight())));
    }

    private Set<Integer> ids(FightChallenges challenges) {
        return challenges.all().stream().map(FightChallenge::id).collect(Collectors.toSet());
    }
}
