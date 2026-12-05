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

package fr.quatrevieux.araknemu.game.listener.player.exploration;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.sprite.PlayerSprite;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.experience.event.PlayerLevelUp;
import fr.quatrevieux.araknemu.network.game.out.game.ReplaceSprite;

/**
 * Refresh the sprite of the player when a level up gives him a new aura (level 100 and 200)
 * The sprite must be replaced, because the client does not add the aura on an existing sprite
 */
public final class RefreshSpriteOnAuraChanged implements Listener<PlayerLevelUp> {
    private final GamePlayer player;
    private int aura;

    public RefreshSpriteOnAuraChanged(GamePlayer player) {
        this.player = player;
        this.aura = PlayerSprite.aura(player.properties().experience().level());
    }

    @Override
    public void on(PlayerLevelUp event) {
        final int newAura = PlayerSprite.aura(event.level());

        if (newAura == aura) {
            return;
        }

        aura = newAura;

        if (!player.isExploring()) {
            return;
        }

        final ExplorationPlayer exploration = player.exploration();
        final ExplorationMap map = exploration.map();

        if (map != null) {
            map.send(new ReplaceSprite(exploration.sprite()));
        }
    }

    @Override
    public Class<PlayerLevelUp> event() {
        return PlayerLevelUp.class;
    }
}
