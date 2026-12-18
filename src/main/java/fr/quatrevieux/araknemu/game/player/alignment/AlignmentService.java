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

package fr.quatrevieux.araknemu.game.player.alignment;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.listener.player.alignment.SendAlignmentUpdate;
import fr.quatrevieux.araknemu.game.listener.player.alignment.SendHonorChanged;
import fr.quatrevieux.araknemu.game.listener.player.alignment.SendSpecialization;
import fr.quatrevieux.araknemu.game.listener.player.alignment.SendSpecializationChange;
import fr.quatrevieux.araknemu.game.listener.player.alignment.SendSpecializationOnGameJoined;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;

/**
 * Handle the alignment of the players
 */
public final class AlignmentService implements EventsSubscriber {
    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    event.player().dispatcher().add(new SendAlignmentUpdate(event.player()));
                    event.player().dispatcher().add(new SendHonorChanged(event.player()));
                    event.player().dispatcher().add(new SendSpecialization(event.player()));
                    event.player().dispatcher().add(new SendSpecializationChange(event.player()));
                    event.player().dispatcher().add(new SendSpecializationOnGameJoined(event.player()));
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
        };
    }
}
