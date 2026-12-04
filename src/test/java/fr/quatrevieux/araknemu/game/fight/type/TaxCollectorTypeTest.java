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

package fr.quatrevieux.araknemu.game.fight.type;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.taxcollector.TaxCollectorRewardsGenerator;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaxCollectorTypeTest extends GameBaseCase {
    @Test
    void values() {
        TaxCollectorType type = container.get(TaxCollectorType.class);

        assertEquals(5, type.id());
        assertFalse(type.canCancel());
        assertTrue(type.hasPlacementTimeLimit());
        assertEquals(Duration.ofSeconds(57), type.placementDuration());
        assertEquals(container.get(GameConfiguration.class).fight().turnDuration(), type.turnDuration());
        assertInstanceOf(TaxCollectorRewardsGenerator.class, type.rewards());
    }

    @Test
    void placementDurationFromConfig() {
        setConfigValue("guild.taxCollector.attackPreparation", "1m");
        setConfigValue("guild.taxCollector.defendersPlacement", "5s");

        assertEquals(Duration.ofSeconds(67), container.get(TaxCollectorType.class).placementDuration());
    }
}
