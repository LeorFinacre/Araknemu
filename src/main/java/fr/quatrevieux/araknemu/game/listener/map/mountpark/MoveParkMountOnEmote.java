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

package fr.quatrevieux.araknemu.game.listener.map.mountpark;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.exploration.event.EmoteChanged;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.mountpark.ParkMount;
import fr.quatrevieux.araknemu.game.mountpark.ParkMountService;

/**
 * Some emotes attract or push all the mounts stored into the park
 *
 * The emotes "bye", "applause" and "kiss" attract the mount, "mad", "weapon" and "fart" push it.
 * The move distance depends on the emote.
 */
public final class MoveParkMountOnEmote implements Listener<EmoteChanged> {
    private final ParkMountService service;
    private final RandomUtil random = new RandomUtil();

    public MoveParkMountOnEmote(ParkMountService service) {
        this.service = service;
    }

    @Override
    public void on(EmoteChanged event) {
        if (!event.active()) {
            return;
        }

        final ExplorationMap map = event.player().map();
        final int emote = event.emote().id();

        if (map == null || distance(emote) == 0) {
            return;
        }

        final boolean attract = attract(emote);

        for (ParkMount mount : service.byMap(map.id())) {
            if (mount.cell().id() != event.player().cell().id()) {
                service.move(mount, mount.cell().coordinate().directionTo(event.player().cell()), distance(emote), attract);
            }
        }
    }

    @Override
    public Class<EmoteChanged> event() {
        return EmoteChanged.class;
    }

    private int distance(int emote) {
        switch (emote) {
            case 2: // Bye
            case 4: // Mad
                return 1;

            case 3: // Applause
            case 8: // Fart
                return random.rand(2, 3);

            case 6: // Weapon
                return 4;

            case 10: // Kiss
                return random.rand(3, 4);

            default:
                return 0;
        }
    }

    private static boolean attract(int emote) {
        return emote == 2 || emote == 3 || emote == 10;
    }
}
