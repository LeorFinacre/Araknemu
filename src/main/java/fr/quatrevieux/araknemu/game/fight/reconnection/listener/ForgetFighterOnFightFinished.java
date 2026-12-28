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

package fr.quatrevieux.araknemu.game.fight.reconnection.listener;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.fight.event.FightFinished;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.reconnection.FightReconnectionService;

/**
 * The disconnected player can no longer come back into the fight : forget its fighter
 * Must be registered after the saving of the player, to ensure that a reconnecting player loads up to date data
 */
public final class ForgetFighterOnFightFinished implements Listener<FightFinished> {
    private final PlayerFighter fighter;
    private final FightReconnectionService service;

    public ForgetFighterOnFightFinished(PlayerFighter fighter, FightReconnectionService service) {
        this.fighter = fighter;
        this.service = service;
    }

    @Override
    public void on(FightFinished event) {
        service.forget(fighter);
    }

    @Override
    public Class<FightFinished> event() {
        return FightFinished.class;
    }
}
