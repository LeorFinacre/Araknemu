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
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.team.MonsterGroupTeam;
import fr.quatrevieux.araknemu.game.monster.environment.LivingMonsterGroupPosition;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Draw the challenges of the PvM fights
 */
public final class ChallengeService implements PreloadableService {
    /**
     * Default number of challenges drawn on a fight
     */
    public static final int CHALLENGES_PER_FIGHT = 2;

    /**
     * Bonus, in percent, of the challenges when the characters are outnumbered by a strong enough group
     */
    public static final int OUTNUMBERED_BONUS = 30;

    /**
     * Challenges which are not drawn against a boss or a dopeul : Barbare, Intouchable, Borné and Contamination
     */
    private static final int[] EXCLUDED_AGAINST_BOSSES = {9, 17, 24, 47};

    private final ChallengeTemplateRepository repository;
    private final ChallengeRules rules;
    private final Random random;
    private final @NonNegative int count;
    private final @NonNegative int dungeonCount;
    private final Set<Integer> bosses;

    private @Nullable List<ChallengeTemplate> templates;

    public ChallengeService(ChallengeTemplateRepository repository, ChallengeRules rules, Random random) {
        this(repository, rules, random, CHALLENGES_PER_FIGHT, CHALLENGES_PER_FIGHT, Collections.emptySet());
    }

    /**
     * @param count Number of challenges drawn on a fight
     * @param dungeonCount Number of challenges drawn on a fight against a dungeon group
     * @param bosses Monster ids of the bosses and dopeuls, against which some challenges are not drawn
     */
    public ChallengeService(ChallengeTemplateRepository repository, ChallengeRules rules, Random random, @NonNegative int count, @NonNegative int dungeonCount, Set<Integer> bosses) {
        this.repository = repository;
        this.rules = rules;
        this.random = random;
        this.count = count;
        this.dungeonCount = dungeonCount;
        this.bosses = bosses;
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
        final int max = dungeon(fight) ? dungeonCount : count;
        final boolean againstBoss = challenges.enemies().stream().anyMatch(this::isBoss);
        final int bonusRate = outnumbered(challenges) ? 100 + OUTNUMBERED_BONUS : 100;

        Collections.shuffle(candidates, random);

        for (ChallengeTemplate template : candidates) {
            if (challenges.all().size() >= max) {
                break;
            }

            if (!drawable(template, challenges, againstBoss)) {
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
                (template.experienceBonus() + bonus) * bonusRate / 100,
                (template.dropBonus() + bonus) * bonusRate / 100
            ));
        }

        return challenges;
    }

    /**
     * Check the conditions of the template, the conflicts with the already drawn challenges, and the bosses exclusions
     */
    private boolean drawable(ChallengeTemplate template, FightChallenges challenges, boolean againstBoss) {
        return conditionsSatisfied(template, challenges)
            && !conflicts(template, challenges)
            && !(againstBoss && contains(EXCLUDED_AGAINST_BOSSES, template.id()))
        ;
    }

    /**
     * Check if the fight is against a dungeon group
     */
    static boolean dungeon(Fight fight) {
        for (FightTeam team : fight.teams()) {
            if (team instanceof MonsterGroupTeam) {
                final LivingMonsterGroupPosition handler = ((MonsterGroupTeam) team).group().handler();

                if (handler != null && handler.dungeon()) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean isBoss(Fighter fighter) {
        return fighter instanceof MonsterFighter && bosses.contains(((MonsterFighter) fighter).monster().id());
    }

    /**
     * The characters are outnumbered by the monsters, and the sum of the monsters levels is at least the level of the highest character
     */
    static boolean outnumbered(FightChallenges challenges) {
        final List<Fighter> enemies = challenges.enemies();
        final List<Fighter> characters = challenges.characters();

        if (enemies.size() <= characters.size()) {
            return false;
        }

        final int enemiesLevel = enemies.stream().mapToInt(Fighter::level).sum();
        final int highestCharacter = characters.stream().mapToInt(Fighter::level).max().orElse(0);

        return enemiesLevel >= highestCharacter;
    }

    private static boolean contains(int[] values, int value) {
        for (int current : values) {
            if (current == value) {
                return true;
            }
        }

        return false;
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
