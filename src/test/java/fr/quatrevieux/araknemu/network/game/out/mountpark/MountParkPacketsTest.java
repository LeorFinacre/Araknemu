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

package fr.quatrevieux.araknemu.network.game.out.mountpark;

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.data.world.entity.environment.MountPark;
import fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MountParkPacketsTest {
    @Test
    void propertiesPublic() {
        assertEquals("Rp-1;0;500;10;;", new MountParkProperties(new GameMountPark(new MountPark(10540, 500, 10, 0), null, null)).toString());
    }

    @Test
    void propertiesWithoutOwner() {
        assertEquals("Rp0;5000;5;10;;", new MountParkProperties(new GameMountPark(new MountPark(10300, 5, 10, 5000), null, null)).toString());
    }

    @Test
    void propertiesWithOwner() {
        GameGuild guild = new GameGuild(
            new Guild(3, 1, "My Guild", new GuildEmblem(1, 20, 37, 1234), 10, 0, 0, 1000, 100, 100, 1, new HashMap<>()),
            Mockito.mock(GuildService.class)
        );

        assertEquals("Rp3;0;5;10;My Guild;1,k,11,ya", new MountParkProperties(new GameMountPark(new MountPark(10300, 5, 10, 5000), new MountParkOwner(10300, 1, 3, 5, 0), guild)).toString());
        assertEquals("Rp3;7000;5;10;My Guild;1,k,11,ya", new MountParkProperties(new GameMountPark(new MountPark(10300, 5, 10, 5000), new MountParkOwner(10300, 1, 3, 5, 7000), guild)).toString());
    }

    @Test
    void sale() {
        assertEquals("RD5000|5000", new OpenMountParkSale(5000, 5000).toString());
        assertEquals("RD0|5000", new OpenMountParkSale(0, 5000).toString());
        assertEquals("Rv", new MountParkSaleClosed().toString());
    }
}
