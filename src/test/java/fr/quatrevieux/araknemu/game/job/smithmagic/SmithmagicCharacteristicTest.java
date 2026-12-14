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

package fr.quatrevieux.araknemu.game.job.smithmagic;

import fr.quatrevieux.araknemu.data.constant.Effect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SmithmagicCharacteristicTest {
    @Test
    void byEffect() {
        assertEquals(SmithmagicCharacteristic.STRENGTH, SmithmagicCharacteristic.byEffect(Effect.ADD_STRENGTH));
        assertEquals(SmithmagicCharacteristic.STRENGTH, SmithmagicCharacteristic.byEffect(Effect.SUB_STRENGTH));
        assertEquals(SmithmagicCharacteristic.PODS, SmithmagicCharacteristic.byEffect(Effect.ADD_PODS));
        assertEquals(SmithmagicCharacteristic.SUMMONS, SmithmagicCharacteristic.byEffect(Effect.ADD_SUMMONS));
        assertNull(SmithmagicCharacteristic.byEffect(Effect.INFLICT_DAMAGE_NEUTRAL));
        assertNull(SmithmagicCharacteristic.byEffect(Effect.SMITHMAGIC_WELL));
    }

    @Test
    void sign() {
        assertEquals(1, SmithmagicCharacteristic.WISDOM.sign(Effect.ADD_WISDOM));
        assertEquals(-1, SmithmagicCharacteristic.WISDOM.sign(Effect.SUB_WISDOM));
    }

    @Test
    void getters() {
        assertEquals(Effect.ADD_VITALITY, SmithmagicCharacteristic.VITALITY.positive());
        assertEquals(Effect.SUB_VITALITY, SmithmagicCharacteristic.VITALITY.negative());
        assertEquals(0.25, SmithmagicCharacteristic.VITALITY.weight());
        assertNull(SmithmagicCharacteristic.SUMMONS.negative());
        assertEquals(100, SmithmagicCharacteristic.ACTION_POINTS.weight());
    }
}
