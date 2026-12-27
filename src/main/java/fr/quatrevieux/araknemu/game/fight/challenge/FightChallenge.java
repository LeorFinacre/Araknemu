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
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.network.game.out.fight.CellShown;
import fr.quatrevieux.araknemu.network.game.out.fight.challenge.FightChallengeResult;
import fr.quatrevieux.araknemu.network.game.out.info.ChallengeFailedBy;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A challenge drawn for a fight
 */
public final class FightChallenge {
    private final FightChallenges challenges;
    private final ChallengeTemplate template;
    private final ChallengeRule rule;
    private @Nullable Fighter target;
    private final @NonNegative int experienceBonus;
    private final @NonNegative int dropBonus;

    private State state = State.RUNNING;

    public FightChallenge(FightChallenges challenges, ChallengeTemplate template, ChallengeRule rule, @Nullable Fighter target, @NonNegative int experienceBonus, @NonNegative int dropBonus) {
        this.challenges = challenges;
        this.template = template;
        this.rule = rule;
        this.target = target;
        this.experienceBonus = experienceBonus;
        this.dropBonus = dropBonus;
    }

    public @NonNegative int id() {
        return template.id();
    }

    public ChallengeTemplate template() {
        return template;
    }

    public ChallengeRule rule() {
        return rule;
    }

    /**
     * All the challenges of the fight
     */
    public FightChallenges challenges() {
        return challenges;
    }

    /**
     * The designated target, if the challenge has one
     */
    public @Nullable Fighter target() {
        return target;
    }

    /**
     * Designate a new target (ex: on each turn for the challenge "Imprévisible")
     * The cell of the new target is shown to the team
     *
     * The challenge information packet is not sent again : the client adds a new challenge on each packet,
     * so the challenge would be displayed twice
     *
     * @param target The new target, or null if there is no more target
     */
    public void designate(@Nullable Fighter target) {
        this.target = target;

        if (target != null) {
            challenges.team().send(new CellShown(target, target.cell().id()));
        }
    }

    /**
     * The experience bonus, in percent, given if the challenge succeed
     */
    public @NonNegative int experienceBonus() {
        return experienceBonus;
    }

    /**
     * The drop bonus, in percent, given if the challenge succeed
     */
    public @NonNegative int dropBonus() {
        return dropBonus;
    }

    /**
     * Check if the challenge is still running
     */
    public boolean running() {
        return state == State.RUNNING;
    }

    /**
     * Check if the challenge has succeed
     */
    public boolean succeeded() {
        return state == State.SUCCEEDED;
    }

    /**
     * Mark the challenge as succeed, and inform the team
     * Do nothing if the challenge is not running
     */
    public void succeed() {
        if (state != State.RUNNING) {
            return;
        }

        state = State.SUCCEEDED;
        challenges.team().send(new FightChallengeResult(id(), true));
    }

    /**
     * Mark the challenge as failed, and inform the team
     * Do nothing if the challenge is not running
     *
     * @param responsible The fighter which has failed the challenge, if any
     */
    public void fail(@Nullable Fighter responsible) {
        if (state != State.RUNNING) {
            return;
        }

        state = State.FAILED;
        challenges.team().send(new FightChallengeResult(id(), false));

        final Fighter owner = responsible != null ? challenges.owner(responsible) : null;

        if (owner instanceof PlayerFighter) {
            challenges.team().send(new ChallengeFailedBy(((PlayerFighter) owner).player().name()));
        }
    }

    private enum State {
        RUNNING,
        SUCCEEDED,
        FAILED,
    }
}
