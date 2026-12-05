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

package fr.quatrevieux.araknemu.game.monster.environment;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.fight.event.FightCancelled;
import fr.quatrevieux.araknemu.game.fight.event.FightStopped;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.team.MonsterGroupTeam;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;

/**
 * Handle the end of a fight against a monster group
 *
 * - When the monsters win, the group is put back on the map with its bonus (stars),
 *   only if no other group has respawned in its place
 * - Otherwise (the group is defeated, not restored, or the fight is cancelled), the monsters are released,
 *   so its archmonsters become available again
 *
 * @see LivingMonsterGroupPosition#restore(MonsterGroup)
 * @see LivingMonsterGroupPosition#release(MonsterGroup)
 */
public final class MonsterGroupFightEnded implements EventsSubscriber {
    private final LivingMonsterGroupPosition position;
    private final MonsterGroup group;

    public MonsterGroupFightEnded(LivingMonsterGroupPosition position, MonsterGroup group) {
        this.position = position;
        this.group = group;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<FightStopped>() {
                @Override
                public void on(FightStopped event) {
                    for (FightTeam team : event.fight().teams()) {
                        if (team instanceof MonsterGroupTeam && team.alive() && position.restore(group)) {
                            return;
                        }
                    }

                    position.release(group);
                }

                @Override
                public Class<FightStopped> event() {
                    return FightStopped.class;
                }
            },
            new Listener<FightCancelled>() {
                @Override
                public void on(FightCancelled event) {
                    position.release(group);
                }

                @Override
                public Class<FightCancelled> event() {
                    return FightCancelled.class;
                }
            },
        };
    }
}
