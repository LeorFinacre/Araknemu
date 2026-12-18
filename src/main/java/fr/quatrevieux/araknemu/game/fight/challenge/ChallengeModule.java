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

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.event.FightStarted;
import fr.quatrevieux.araknemu.game.fight.fighter.ActiveFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.event.ElementDamageApplied;
import fr.quatrevieux.araknemu.game.fight.fighter.event.FighterDie;
import fr.quatrevieux.araknemu.game.fight.fighter.event.FighterLifeChanged;
import fr.quatrevieux.araknemu.game.fight.module.FightModule;
import fr.quatrevieux.araknemu.game.fight.turn.action.Action;
import fr.quatrevieux.araknemu.game.fight.turn.action.cast.Cast;
import fr.quatrevieux.araknemu.game.fight.turn.action.closeCombat.CloseCombat;
import fr.quatrevieux.araknemu.game.fight.turn.action.event.FightActionStarted;
import fr.quatrevieux.araknemu.game.fight.turn.action.event.FightActionTerminated;
import fr.quatrevieux.araknemu.game.fight.turn.event.MovementPointsUsed;
import fr.quatrevieux.araknemu.game.fight.turn.event.TurnStarted;
import fr.quatrevieux.araknemu.game.fight.turn.event.TurnTerminated;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Draw the challenges on PvM fights, and notify their rules of the fight events
 * The challenges are displayed when the first turn starts, so after the fight start packets
 */
public final class ChallengeModule implements FightModule {
    private final Fight fight;
    private final ChallengeService service;

    private @Nullable FightChallenges challenges;
    private boolean displayed = false;

    /**
     * The performer of the current successful action (spell or weapon)
     * Used to know if a damage is directly caused by an action
     */
    private @Nullable ActiveFighter performer;

    public ChallengeModule(Fight fight, ChallengeService service) {
        this.fight = fight;
        this.service = service;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<FightStarted>() {
                @Override
                public void on(FightStarted event) {
                    start();
                }

                @Override
                public Class<FightStarted> event() {
                    return FightStarted.class;
                }
            },
            new Listener<TurnStarted>() {
                @Override
                public void on(TurnStarted event) {
                    display();
                    forEachRunning(challenge -> challenge.rule().onTurnStarted(challenge, event.turn()));
                }

                @Override
                public Class<TurnStarted> event() {
                    return TurnStarted.class;
                }
            },
            new Listener<TurnTerminated>() {
                @Override
                public void on(TurnTerminated event) {
                    if (!event.aborted()) {
                        forEachRunning(challenge -> challenge.rule().onTurnTerminated(challenge, event.turn()));
                    }
                }

                @Override
                public Class<TurnTerminated> event() {
                    return TurnTerminated.class;
                }
            },
            new Listener<MovementPointsUsed>() {
                @Override
                public void on(MovementPointsUsed event) {
                    forEachRunning(challenge -> challenge.rule().onMovementPointsUsed(challenge, event.fighter(), event.quantity()));
                }

                @Override
                public Class<MovementPointsUsed> event() {
                    return MovementPointsUsed.class;
                }
            },
            new Listener<FightActionStarted>() {
                @Override
                public void on(FightActionStarted event) {
                    if (event.result().success()) {
                        performer = event.action().performer();
                    }

                    onAction(event.action());
                }

                @Override
                public Class<FightActionStarted> event() {
                    return FightActionStarted.class;
                }
            },
            new Listener<FightActionTerminated>() {
                @Override
                public void on(FightActionTerminated event) {
                    performer = null;
                }

                @Override
                public Class<FightActionTerminated> event() {
                    return FightActionTerminated.class;
                }
            },
            new Listener<ElementDamageApplied>() {
                @Override
                public void on(ElementDamageApplied event) {
                    final boolean direct = !event.trap() && event.caster() == performer;

                    forEachRunning(challenge -> challenge.rule().onElementDamage(challenge, event.target(), event.caster(), event.element(), direct));
                }

                @Override
                public Class<ElementDamageApplied> event() {
                    return ElementDamageApplied.class;
                }
            },
            new Listener<FighterLifeChanged>() {
                @Override
                public void on(FighterLifeChanged event) {
                    forEachRunning(challenge -> challenge.rule().onLifeChanged(challenge, event.fighter(), event.caster(), event.value()));
                }

                @Override
                public Class<FighterLifeChanged> event() {
                    return FighterLifeChanged.class;
                }
            },
            new Listener<FighterDie>() {
                @Override
                public void on(FighterDie event) {
                    forEachRunning(challenge -> challenge.rule().onFighterDie(challenge, event.fighter(), event.caster()));
                }

                @Override
                public Class<FighterDie> event() {
                    return FighterDie.class;
                }
            },
        };
    }

    private void start() {
        final FightChallenges challenges = service.create(fight);

        if (challenges != null) {
            this.challenges = challenges;
            fight.attach(challenges);
        }
    }

    private void display() {
        final FightChallenges challenges = this.challenges;

        if (!displayed && challenges != null) {
            displayed = true;
            challenges.start();
        }
    }

    private void onAction(Action action) {
        if (action instanceof Cast) {
            final Cast cast = (Cast) action;

            forEachRunning(challenge -> challenge.rule().onAction(challenge, cast.performer(), cast.spell()));
        } else if (action instanceof CloseCombat) {
            final CloseCombat closeCombat = (CloseCombat) action;

            forEachRunning(challenge -> challenge.rule().onAction(challenge, closeCombat.performer(), null));
        }
    }

    private void forEachRunning(java.util.function.Consumer<FightChallenge> action) {
        final FightChallenges challenges = this.challenges;

        if (challenges != null) {
            challenges.forEachRunning(action);
        }
    }
}
