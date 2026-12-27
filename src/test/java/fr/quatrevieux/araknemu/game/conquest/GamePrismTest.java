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

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GamePrismTest extends GameBaseCase {
    private ExplorationMap map;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        container.get(fr.quatrevieux.araknemu.game.exploration.area.AreaService.class).preload(container.get(org.apache.logging.log4j.Logger.class));
        map = container.get(ExplorationMapService.class).load(10540);
    }

    private GamePrism prism(Alignment alignment) {
        return new GamePrism(new Prism(12, 1, alignment, 454, new Position(10540, 123), Instant.now()));
    }

    @Test
    void values() {
        GamePrism prism = prism(Alignment.BONTARIAN);

        assertEquals(Sprite.Type.PRISM.toSpriteId(12), prism.id());
        assertEquals(-1210, prism.id());
        assertEquals(Alignment.BONTARIAN, prism.alignment());
        assertEquals(new Position(10540, 123), prism.position());
        assertEquals(Direction.SOUTH_EAST, prism.orientation());
        assertEquals(12, prism.entity().id());
        assertNull(prism.map());
        assertThrows(IllegalStateException.class, prism::cell);
    }

    @Test
    void joinAndLeave() {
        GamePrism prism = prism(Alignment.BONTARIAN);

        prism.join(map);
        prism.join(map);

        assertSame(map, prism.map());
        assertEquals(map.get(123), prism.cell());
        assertTrue(map.has(prism.id()));
        assertSame(prism, map.creature(prism.id()));

        prism.leave();
        prism.leave();

        assertNull(prism.map());
        assertFalse(map.has(prism.id()));
    }

    @Test
    void sprite() {
        GamePrism prism = prism(Alignment.BONTARIAN);

        assertEquals(Sprite.Type.PRISM, prism.sprite().type());
        assertEquals(8101, prism.sprite().gfxId());
        assertEquals(123, prism.sprite().cell());
        assertEquals("1111", prism.sprite().name());
        assertEquals("123;1;0;-1210;1111;-10;8101^100;1;1;1", prism.sprite().toString());

        assertEquals("123;1;0;-1210;1112;-10;8100^100;1;1;2", prism(Alignment.BRAKMARIAN).sprite().toString());
        assertEquals("123;1;0;-1210;1097;-10;8102^100;1;1;0", prism(Alignment.NEUTRAL).sprite().toString());
    }

    @Test
    void gradeAndLevel() {
        int[] levels = {1, 1, 2, 2, 3, 3, 4, 4, 5, 5};

        for (int grade = 1; grade <= 10; ++grade) {
            GamePrism prism = new GamePrism(new Prism(12, 1, Alignment.BRAKMARIAN, 449, new Position(10340, 123), Instant.now(), grade));

            assertEquals(grade, prism.grade());
            assertEquals(levels[grade - 1], prism.level());
            assertTrue(prism.sprite().toString().endsWith("^100;" + levels[grade - 1] + ";" + grade + ";2"));
        }
    }

    @Test
    void apply() {
        GamePrism prism = prism(Alignment.BONTARIAN);

        assertSame(prism, prism.apply(new Operation<GamePrism>() {
            @Override
            public GamePrism onPrism(GamePrism prism) {
                return prism;
            }
        }));

        assertNull(prism.apply(new Operation<GamePrism>() {}));
    }
}
