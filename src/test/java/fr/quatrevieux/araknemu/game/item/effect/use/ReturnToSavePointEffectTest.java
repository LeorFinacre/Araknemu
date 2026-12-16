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

package fr.quatrevieux.araknemu.game.item.effect.use;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.item.effect.UseEffect;
import fr.quatrevieux.araknemu.network.game.out.game.MapData;
import fr.quatrevieux.araknemu.network.game.out.game.action.GameActionResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReturnToSavePointEffectTest extends GameBaseCase {
    private ReturnToSavePointEffect handler;
    private ExplorationPlayer player;
    private UseEffect effect;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        handler = new ReturnToSavePointEffect(() -> container.get(ExplorationMapService.class));
        player = explorationPlayer();
        effect = new UseEffect(handler, Effect.RETURN_TO_SAVE_POINT, new int[] {0, 0, 1});

        requestStack.clear();
    }

    @Test
    void check() {
        player.player().setSavedPosition(new Position(10340, 128));
        assertTrue(handler.check(effect, player));
        assertTrue(handler.checkTarget(effect, player, null, null));
    }

    @Test
    void checkMapNotFound() {
        player.player().setSavedPosition(new Position(404, 128));
        assertFalse(handler.check(effect, player));
        assertFalse(handler.checkTarget(effect, player, null, null));
    }

    @Test
    void apply() {
        player.player().setSavedPosition(new Position(10340, 128));

        handler.apply(effect, player);

        assertEquals(10340, player.map().id());
        assertEquals(128, player.cell().id());

        requestStack.assertAll(
            new MapData(player.map()),
            new GameActionResponse("", ActionType.CHANGE_MAP, player.id(), "")
        );
    }

    @Test
    void applyOnNonWalkableCellShouldUseNearestWalkableCell() {
        player.player().setSavedPosition(new Position(10340, 0));

        handler.apply(effect, player);

        assertEquals(10340, player.map().id());
        assertTrue(player.cell().walkable());
    }

    @Test
    void applyToTargetTeleportsTheCaster() {
        player.player().setSavedPosition(new Position(10340, 128));

        handler.applyToTarget(effect, player, null, null);

        assertEquals(10340, player.map().id());
        assertEquals(128, player.cell().id());
    }
}
