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

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.player.experience.event.PlayerLevelUp;
import fr.quatrevieux.araknemu.network.game.out.game.ReplaceSprite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RefreshSpriteOnAuraChangedTest extends GameBaseCase {
    private RefreshSpriteOnAuraChanged listener;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        listener = new RefreshSpriteOnAuraChanged(player.player());
        requestStack.clear();
    }

    @Test
    void sameAuraShouldNotRefresh() {
        listener.on(new PlayerLevelUp(99));

        requestStack.assertEmpty();
    }

    @Test
    void newAuraShouldReplaceSprite() {
        player.player().properties().experience().add(95886000L - player.player().properties().experience().current());
        requestStack.clear();

        listener.on(new PlayerLevelUp(100));
        requestStack.assertLast(new ReplaceSprite(player.sprite()));

        requestStack.clear();
        listener.on(new PlayerLevelUp(101));
        requestStack.assertEmpty();
    }

    @Test
    void notExploringShouldDoNothing() throws Exception {
        session.setExploration(null);

        listener.on(new PlayerLevelUp(200));

        requestStack.assertEmpty();
    }
}
