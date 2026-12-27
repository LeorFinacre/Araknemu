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

package fr.quatrevieux.araknemu.game.conquest;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.conquest.event.TerritoryAlignmentChanged;
import fr.quatrevieux.araknemu.game.monster.environment.MonsterEnvironmentService;

/**
 * Replace the guards of the enemy alignment when a territory changes of owner (prism placed or removed, village captured)
 * The guards always defend the owner of their territory
 *
 * @see MonsterEnvironmentService#replaceEnemyGuards(java.util.Collection)
 */
public final class ReplaceTerritoryGuards implements EventsSubscriber {
    private final MonsterEnvironmentService service;

    public ReplaceTerritoryGuards(MonsterEnvironmentService service) {
        this.service = service;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<TerritoryAlignmentChanged>() {
                @Override
                public void on(TerritoryAlignmentChanged event) {
                    service.replaceEnemyGuards(event.subAreas());
                }

                @Override
                public Class<TerritoryAlignmentChanged> event() {
                    return TerritoryAlignmentChanged.class;
                }
            },
        };
    }
}
