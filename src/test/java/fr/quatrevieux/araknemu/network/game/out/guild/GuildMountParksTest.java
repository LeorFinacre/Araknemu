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

package fr.quatrevieux.araknemu.network.game.out.guild;

import fr.quatrevieux.araknemu.data.world.entity.environment.MountPark;
import fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark;
import fr.quatrevieux.araknemu.game.mountpark.ParkMountSummary;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GuildMountParksTest {
    @Test
    void empty() {
        assertEquals("gIF0", new GuildMountParks(0, Collections.emptyList()).toString());
        assertEquals("gIF2", new GuildMountParks(2, Collections.emptyList()).toString());
    }

    @Test
    void withParks() {
        assertEquals(
            "gIF20|10300;5;10;|4217;4;4;",
            new GuildMountParks(20, Arrays.asList(
                new GameMountPark(new MountPark(10300, 5, 10, 5000), null, null),
                new GameMountPark(new MountPark(4217, 4, 4, 980000), null, null)
            )).toString()
        );
    }

    @Test
    void withMounts() {
        assertEquals(
            "gIF20|10300;5;10;18,Bob,John,20,,Alan|4217;4;4;",
            new GuildMountParks(
                20,
                Arrays.asList(
                    new GameMountPark(new MountPark(10300, 5, 10, 5000), null, null),
                    new GameMountPark(new MountPark(4217, 4, 4, 980000), null, null)
                ),
                park -> park.mapId() == 10300
                    ? Arrays.asList(new ParkMountSummary(18, "Bob", 1, "John"), new ParkMountSummary(20, "", 2, "Alan"))
                    : Collections.emptyList()
            ).toString()
        );
    }
}
