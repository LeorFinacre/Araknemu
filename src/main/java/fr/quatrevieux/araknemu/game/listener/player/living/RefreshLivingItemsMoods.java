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

package fr.quatrevieux.araknemu.game.listener.player.living;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.item.living.LivingItemService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;

/**
 * Update the mood of the living items on join game : they may have become lean, or be no longer fat
 */
public final class RefreshLivingItemsMoods implements Listener<GameJoined> {
    private final GamePlayer player;
    private final LivingItemService service;

    public RefreshLivingItemsMoods(GamePlayer player, LivingItemService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    public void on(GameJoined event) {
        service.refreshMoods(player);
    }

    @Override
    public Class<GameJoined> event() {
        return GameJoined.class;
    }
}
