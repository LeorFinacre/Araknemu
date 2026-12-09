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

import fr.arakne.utils.value.constant.Gender;
import fr.quatrevieux.araknemu.data.world.entity.fight.ChallengeTemplate;
import fr.quatrevieux.araknemu.data.world.repository.fight.ChallengeTemplateRepository;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.team.MonsterGroupTeam;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Draw the challenges of the PvM fights
 */
public final class ChallengeService implements PreloadableService {
    /**
     * Number of challenges drawn on a fight
     */
    public static final int CHALLENGES_PER_FIGHT = 2;

    private final ChallengeTemplateRepository repository;
    private final ChallengeRules rules;
    private final Random random;

    private @Nullable List<ChallengeTemplate> templates;

    public ChallengeService(ChallengeTemplateRepository repository, ChallengeRules rules, Random random) {
        this.repository = repository;
        this.rules = rules;
        this.random = random;
    }

    @Override
    public void preload(Logger logger) {
        logger.info("Loading fight challenges...");
        logger.info("{} fight challenges loaded", templates().size());
    }

    @Override
    public String name() {
        return "fight.challenge";
    }

    /**
     * Draw the challenges of the fight
     *
     * @param fight The fight
     *
     * @return The challenges, or null if the fight cannot have challenges (i.e. not a PvM fight)
     */
    public @Nullable FightChallenges create(Fight fight) {
        final FightTeam team = playersTeam(fight);

        if (team == null) {
            return null;
        }

        final FightChallenges challenges = new FightChallenges(fight, team);
        final List<ChallengeTemplate> candidates = new ArrayList<>(templates());
        final int enemies = challenges.enemies().size();

        Collections.shuffle(candidates, random);

        for (ChallengeTemplate template : candidates) {
            if (challenges.all().size() >= CHALLENGES_PER_FIGHT) {
                break;
            }

            if (!conditionsSatisfied(template, challenges) || conflicts(template, challenges)) {
                continue;
            }

            final ChallengeRule rule = rules.create(template.id());

            if (rule == null || !rule.eligible(challenges)) {
                continue;
            }

            final int bonus = template.bonusPerMonster() * enemies;

            challenges.add(new FightChallenge(
                challenges,
                template,
                rule,
                rule.target(challenges, random),
                template.experienceBonus() + bonus,
                template.dropBonus() + bonus
            ));
        }

        return challenges;
    }

    private List<ChallengeTemplate> templates() {
        List<ChallengeTemplate> templates = this.templates;

        if (templates == null) {
            this.templates = templates = new ArrayList<>(repository.all());
        }

        return templates;
    }

    private boolean conflicts(ChallengeTemplate template, FightChallenges challenges) {
        return challenges.all().stream().anyMatch(other -> rules.incompatible(other.id(), template.id()));
    }

    private static @Nullable FightTeam playersTeam(Fight fight) {
        final Collection<FightTeam> teams = fight.teams();

        if (teams.stream().noneMatch(team -> team instanceof MonsterGroupTeam)) {
            return null;
        }

        return teams.stream()
            .filter(team -> !(team instanceof MonsterGroupTeam))
            .filter(team -> team.fighters().stream().anyMatch(PlayerFighter.class::isInstance))
            .findFirst()
            .orElse(null)
        ;
    }

    private static boolean conditionsSatisfied(ChallengeTemplate template, FightChallenges challenges) {
        final int enemies = challenges.enemies().size();
        final List<Fighter> characters = challenges.characters();

        if (template.needs(ChallengeTemplate.SEVERAL_ENEMIES) && enemies < 2) {
            return false;
        }

        if (template.needs(ChallengeTemplate.SEVERAL_ALLIES) && characters.size() < 2) {
            return false;
        }

        if (template.needs(ChallengeTemplate.EVEN_ENEMIES) && enemies % 2 != 0) {
            return false;
        }

        if (template.needs(ChallengeTemplate.MORE_ENEMIES) && enemies < characters.size()) {
            return false;
        }

        return !template.needs(ChallengeTemplate.BOTH_GENDERS) || genders(characters).size() == 2;
    }

    private static List<Gender> genders(List<Fighter> characters) {
        return characters.stream()
            .map(fighter -> ((PlayerFighter) fighter).player().spriteInfo().gender())
            .distinct()
            .collect(Collectors.toList())
        ;
    }
}
