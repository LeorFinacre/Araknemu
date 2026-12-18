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

import fr.quatrevieux.araknemu.game.fight.castable.effect.Element;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.turn.FightTurn;
import fr.quatrevieux.araknemu.game.spell.Spell;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Random;

/**
 * Rule of a fight challenge
 *
 * A rule instance is created for each fight, so it can keep its own state.
 * Methods are called only while the challenge is running : once the challenge fails or succeed, it is no more notified.
 */
public interface ChallengeRule {
    /**
     * Check if the challenge can be drawn for the fight
     * The template conditions are already checked
     *
     * @param challenges The challenges of the fight
     */
    public default boolean eligible(FightChallenges challenges) {
        return true;
    }

    /**
     * Designate the target of the challenge
     *
     * @param challenges The challenges of the fight
     * @param random Random generator
     *
     * @return The target, or null if the challenge has no target
     */
    public default @Nullable Fighter target(FightChallenges challenges, Random random) {
        return null;
    }

    /**
     * A turn starts
     */
    public default void onTurnStarted(FightChallenge challenge, FightTurn turn) {}

    /**
     * A turn ends
     */
    public default void onTurnTerminated(FightChallenge challenge, FightTurn turn) {}

    /**
     * A fighter has used movement points (i.e. after a move)
     *
     * @param challenge The challenge
     * @param fighter The fighter which has moved
     * @param quantity The number of used movement points
     */
    public default void onMovementPointsUsed(FightChallenge challenge, Fighter fighter, int quantity) {}

    /**
     * A fighter performs an action
     *
     * @param challenge The challenge
     * @param performer The fighter which performs the action
     * @param spell The cast spell, or null for a close combat attack
     */
    public default void onAction(FightChallenge challenge, Fighter performer, @Nullable Spell spell) {}

    /**
     * The life of a fighter has changed
     *
     * @param challenge The challenge
     * @param fighter The fighter which has lost or won life points
     * @param caster The fighter which has caused the change
     * @param value The life change : negative for damage, positive for heal
     */
    public default void onLifeChanged(FightChallenge challenge, Fighter fighter, Fighter caster, int value) {}

    /**
     * Damage of an element has been applied by a spell or a weapon (including traps and glyphs)
     * This method is called after the damage is applied, so the target may be dead
     *
     * @param challenge The challenge
     * @param target The fighter which has received the damage
     * @param caster The fighter which has caused the damage
     * @param element The element of the damage
     * @param direct true if the damage is directly caused by an action (spell or weapon) of the caster, false for traps and glyphs
     */
    public default void onElementDamage(FightChallenge challenge, Fighter target, Fighter caster, Element element, boolean direct) {}

    /**
     * A fighter is dead
     *
     * @param challenge The challenge
     * @param fighter The dead fighter
     * @param killer The fighter which has killed
     */
    public default void onFighterDie(FightChallenge challenge, Fighter fighter, Fighter killer) {}

    /**
     * Check the challenge at the end of a won fight
     *
     * @return true if the challenge succeed
     */
    public default boolean succeeded(FightChallenge challenge) {
        return true;
    }
}
