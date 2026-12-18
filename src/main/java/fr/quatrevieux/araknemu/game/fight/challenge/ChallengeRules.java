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
import fr.quatrevieux.araknemu.game.fight.challenge.rule.Blitzkrieg;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.CastWhenAvailable;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.Contamination;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.DesignatedKillOrder;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.Elitist;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.ExactMovementPoints;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.Focus;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.ForbiddenEffects;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.IndirectKills;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.KillOrder;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.KillTarget;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.KillerGender;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.LowestLevelKiller;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.NoAllyDeath;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.NoDamageTaken;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.NoHeal;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.SameAction;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.SameActionOnce;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.SameElement;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.SharedKills;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.SpellUsage;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.Statue;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.TurnEndAdjacency;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.TwoKillsPerTurn;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.Unpredictable;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.UseAllPoints;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Registry of the implemented challenge rules
 * A challenge without rule is never drawn
 */
public final class ChallengeRules {
    // Spells which must be cast when available
    private static final int ROULETTE = 101;
    private static final int CAWOTTE = 367;
    private static final int ARAKNE = 370;
    private static final int CHAFERFU = 373;

    /**
     * Challenges on the moves : only one of them can be drawn on a fight
     */
    private static final int[] MOVE_GROUP = {1, 2, 8, 36, 37, 39, 40};

    /**
     * Challenges on the kill order
     */
    private static final int[] TARGET_GROUP = {3, 4, 10, 25, 31, 32, 34, 35, 38, 42};

    /**
     * Challenges on the used actions
     */
    private static final int[] ACTION_GROUP = {5, 6, 9, 11, 19, 20, 24, 41};

    /**
     * Challenges on the killer
     */
    private static final int[] KILLER_GROUP = {28, 29, 30, 44, 45, 46, 48};

    /**
     * Challenges on the heal
     */
    private static final int[] HEAL_GROUP = {18, 43};

    // Only one "cast a spell when available" challenge, not with the challenges which forbid or limit the spells
    private static final int[] CAST_GROUP = {6, 7, 9, 12, 14, 15};

    // Contamination needs to kill an ally : incompatible with the challenges which forbid the death of an ally
    private static final int[] ALLY_DEATH_GROUP = {33, 47, 49};

    private static final int[][] GROUPS = {MOVE_GROUP, TARGET_GROUP, ACTION_GROUP, KILLER_GROUP, HEAL_GROUP, CAST_GROUP, ALLY_DEATH_GROUP};

    private final Map<Integer, Supplier<ChallengeRule>> rules = new HashMap<>();

    public ChallengeRules() {
        rules.put(1, ExactMovementPoints::new);
        rules.put(2, Statue::new);
        rules.put(3, () -> new KillTarget(true));
        rules.put(4, () -> new KillTarget(false));
        rules.put(5, () -> new SameActionOnce(false));
        rules.put(6, () -> new SameActionOnce(true));
        rules.put(7, () -> new CastWhenAvailable(CAWOTTE, 5));
        rules.put(8, () -> new UseAllPoints(true));
        rules.put(9, () -> new SpellUsage(false));
        rules.put(10, () -> new KillOrder(true));
        rules.put(11, () -> new SpellUsage(true));
        rules.put(12, () -> new CastWhenAvailable(CHAFERFU, 5));
        rules.put(14, () -> new CastWhenAvailable(ROULETTE, 1));
        rules.put(15, () -> new CastWhenAvailable(ARAKNE, 5));
        rules.put(17, NoDamageTaken::new);
        rules.put(18, () -> new NoHeal(false));
        rules.put(19, IndirectKills::new);
        rules.put(20, SameElement::new);
        rules.put(21, () -> new ForbiddenEffects(77, 127, 169));
        rules.put(22, () -> new ForbiddenEffects(84, 101, 168));
        rules.put(23, () -> new ForbiddenEffects(116, 320));
        rules.put(24, SameAction::new);
        rules.put(25, () -> new KillOrder(false));
        rules.put(28, () -> new KillerGender(Gender.FEMALE));
        rules.put(29, () -> new KillerGender(Gender.MALE));
        rules.put(30, () -> new LowestLevelKiller(false));
        rules.put(31, Focus::new);
        rules.put(32, Elitist::new);
        rules.put(33, () -> new NoAllyDeath(false));
        rules.put(34, Unpredictable::new);
        rules.put(35, DesignatedKillOrder::new);
        rules.put(36, () -> new TurnEndAdjacency(true, true));
        rules.put(37, () -> new TurnEndAdjacency(false, true));
        rules.put(38, Blitzkrieg::new);
        rules.put(39, () -> new TurnEndAdjacency(false, false));
        rules.put(40, () -> new TurnEndAdjacency(true, false));
        rules.put(41, () -> new UseAllPoints(false));
        rules.put(42, TwoKillsPerTurn::new);
        rules.put(43, () -> new NoHeal(true));
        rules.put(44, () -> new SharedKills(true, false));
        rules.put(45, () -> new SharedKills(false, true));
        rules.put(46, () -> new SharedKills(true, true));
        rules.put(47, Contamination::new);
        rules.put(48, () -> new LowestLevelKiller(true));
        rules.put(49, () -> new NoAllyDeath(true));
    }

    /**
     * Create a new rule instance for the given challenge
     *
     * @param challengeId The challenge id
     *
     * @return The rule, or null if the challenge is not implemented
     */
    public @Nullable ChallengeRule create(int challengeId) {
        final Supplier<ChallengeRule> factory = rules.get(challengeId);

        return factory != null ? factory.get() : null;
    }

    /**
     * Check if the two challenges cannot be drawn together
     */
    public boolean incompatible(int first, int second) {
        if (first == second) {
            return true;
        }

        for (int[] group : GROUPS) {
            if (contains(group, first) && contains(group, second)) {
                return true;
            }
        }

        return false;
    }

    private static boolean contains(int[] group, int id) {
        for (int value : group) {
            if (value == id) {
                return true;
            }
        }

        return false;
    }
}
