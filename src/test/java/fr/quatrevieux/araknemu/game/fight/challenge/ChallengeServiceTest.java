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
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.team.MonsterGroupTeam;
import fr.quatrevieux.araknemu.game.monster.environment.LivingMonsterGroupPosition;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
        dataSet.pushChallenge(new ChallengeTemplate(50, "Le cheat des devs", 1, 1, 0, 0));

        assertTrue(service.create(createPvmFight()).all().isEmpty());
    }

    @Test
    void createShouldIgnoreNotEligibleChallenges() throws Exception {
        // The player does not know the Cawotte spell
        dataSet.pushChallenge(new ChallengeTemplate(7, "Jardinier", 15, 15, 1, 0));

        assertTrue(service.create(createPvmFight()).all().isEmpty());
    }

    @Test
    void createShouldDrawTheConfiguredNumberOfChallenges() throws Exception {
        dataSet.pushChallenge(new ChallengeTemplate(9, "Barbare", 60, 60, 3, 0));
        dataSet.pushChallenge(new ChallengeTemplate(17, "Intouchable", 40, 40, 5, 0));

        ChallengeService service = new ChallengeService(container.get(ChallengeTemplateRepository.class), new ChallengeRules(), new Random(), 1, 2, Collections.emptySet());
        assertEquals(1, service.create(createPvmFight()).all().size());

        service = new ChallengeService(container.get(ChallengeTemplateRepository.class), new ChallengeRules(), new Random(), 0, 2, Collections.emptySet());
        assertTrue(service.create(createPvmFight()).all().isEmpty());
    }

    @Test
    void createAgainstBossShouldExcludeSomeChallenges() throws Exception {
        dataSet.pushChallenge(new ChallengeTemplate(9, "Barbare", 60, 60, 3, 0));
        dataSet.pushChallenge(new ChallengeTemplate(17, "Intouchable", 40, 40, 5, 0));
        dataSet.pushChallenge(new ChallengeTemplate(24, "Borné", 70, 70, 5, 0));
        dataSet.pushChallenge(new ChallengeTemplate(1, "Zombie", 40, 40, 2, 0));

        ChallengeService service = new ChallengeService(container.get(ChallengeTemplateRepository.class), new ChallengeRules(), new Random(), 2, 2, Collections.singleton(31));

        for (int i = 0; i < 5; ++i) {
            assertEquals(Set.of(1), ids(service.create(createPvmFight())));
        }

        // Not a boss of the fight
        service = new ChallengeService(container.get(ChallengeTemplateRepository.class), new ChallengeRules(), new Random(), 4, 4, Collections.singleton(999));
        assertEquals(3, service.create(createPvmFight()).all().size()); // Barbare and Borné are incompatible
    }

    @Test
    void dungeon() throws Exception {
        assertFalse(ChallengeService.dungeon(createPvmFight()));

        LivingMonsterGroupPosition handler = Mockito.mock(LivingMonsterGroupPosition.class);
        MonsterGroup group = Mockito.mock(MonsterGroup.class);
        MonsterGroupTeam team = Mockito.mock(MonsterGroupTeam.class);
        Fight fight = Mockito.mock(Fight.class);

        Mockito.when(team.group()).thenReturn(group);
        Mockito.when(group.handler()).thenReturn(handler);
        Mockito.when(fight.teams()).thenReturn(Collections.singletonList(team));

        Mockito.when(handler.dungeon()).thenReturn(true);
        assertTrue(ChallengeService.dungeon(fight));

        Mockito.when(handler.dungeon()).thenReturn(false);
        assertFalse(ChallengeService.dungeon(fight));

        Mockito.when(group.handler()).thenReturn(null);
        assertFalse(ChallengeService.dungeon(fight));
    }

    @Test
    void outnumbered() {
        assertTrue(ChallengeService.outnumbered(challenges(Arrays.asList(50), Arrays.asList(20, 30))));
        assertTrue(ChallengeService.outnumbered(challenges(Arrays.asList(50, 10), Arrays.asList(20, 20, 20))));
        assertFalse(ChallengeService.outnumbered(challenges(Arrays.asList(50), Arrays.asList(20, 20))), "Monsters too weak");
        assertFalse(ChallengeService.outnumbered(challenges(Arrays.asList(50, 50), Arrays.asList(100, 100))), "Not outnumbered");
    }

    private FightChallenges challenges(List<Integer> charactersLevels, List<Integer> enemiesLevels) {
        FightChallenges challenges = Mockito.mock(FightChallenges.class);
        List<Fighter> characters = fighters(charactersLevels);
        List<Fighter> enemies = fighters(enemiesLevels);

        Mockito.when(challenges.characters()).thenReturn(characters);
        Mockito.when(challenges.enemies()).thenReturn(enemies);

        return challenges;
    }

    private List<Fighter> fighters(List<Integer> levels) {
        return levels.stream().map(level -> {
            Fighter fighter = Mockito.mock(Fighter.class);
            Mockito.when(fighter.level()).thenReturn(level);

            return fighter;
        }).collect(Collectors.toList());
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
