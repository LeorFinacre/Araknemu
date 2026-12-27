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

package fr.quatrevieux.araknemu.game.exploration.interaction.waypoint;

import fr.quatrevieux.araknemu.game.conquest.GamePrism;
import fr.quatrevieux.araknemu.game.conquest.PrismTravelService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.network.game.out.waypoint.PrismList;
import fr.quatrevieux.araknemu.network.game.out.waypoint.PrismListClosed;

/**
 * Dialog for travel between the prisms of the player alignment
 */
public final class PrismDialog implements Interaction {
    private final ExplorationPlayer player;
    private final GamePrism prism;
    private final PrismTravelService service;

    public PrismDialog(ExplorationPlayer player, GamePrism prism, PrismTravelService service) {
        this.player = player;
        this.prism = prism;
        this.service = service;
    }

    @Override
    public PrismDialog start() {
        player.send(new PrismList(prism.position().map(), service.destinations(player, prism)));

        return this;
    }

    @Override
    public void stop() {
        player.send(new PrismListClosed());
    }

    /**
     * Travel to the prism of the given map
     * The dialog is closed before the travel
     */
    public void travel(int mapId) {
        if (player.interactions().is(PrismDialog.class)) {
            player.interactions().remove();
        }

        stop();
        service.travel(player, prism, mapId);
    }
}
