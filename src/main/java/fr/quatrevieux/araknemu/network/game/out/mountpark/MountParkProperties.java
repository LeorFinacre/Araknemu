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

import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark;
import fr.quatrevieux.araknemu.game.guild.GameGuild;

/**
 * Send the properties of the mount park of the current map
 *
 * The owner field is -1 for a public park, 0 for a park without owner, or the guild id
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Mount.as
 */
public final class MountParkProperties {
    private final GameMountPark park;

    public MountParkProperties(GameMountPark park) {
        this.park = park;
    }

    @Override
    public String toString() {
        final GameGuild guild = park.guild();
        final int owner;

        if (park.isPublic()) {
            owner = -1;
        } else if (guild == null) {
            owner = 0;
        } else {
            owner = guild.id();
        }

        final StringBuilder packet = new StringBuilder("Rp")
            .append(owner).append(';')
            .append(park.price()).append(';')
            .append(park.mountCapacity()).append(';')
            .append(park.itemCapacity()).append(';')
        ;

        if (guild != null) {
            final GuildEmblem emblem = guild.emblem();

            packet
                .append(guild.name()).append(';')
                .append(Integer.toString(emblem.backgroundId(), 36)).append(',')
                .append(Integer.toString(emblem.backgroundColor(), 36)).append(',')
                .append(Integer.toString(emblem.symbolId(), 36)).append(',')
                .append(Integer.toString(emblem.symbolColor(), 36))
            ;
        } else {
            packet.append(';');
        }

        return packet.toString();
    }
}
