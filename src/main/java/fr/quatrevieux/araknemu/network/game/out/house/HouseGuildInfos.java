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

package fr.quatrevieux.araknemu.network.game.out.house;

import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Sharing state of the house with the guild
 *
 * Format :
 * - hG[house id] : the house is not shared
 * - hG[house id];[guild name];[guild emblem];[rights] : the house is shared
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Houses.as#L195
 */
public final class HouseGuildInfos {
    private final GameHouse house;
    private final @Nullable GameGuild guild;

    /**
     * @param house The house
     * @param guild The guild which shares the house, or null if the house is not shared
     */
    public HouseGuildInfos(GameHouse house, @Nullable GameGuild guild) {
        this.house = house;
        this.guild = guild;
    }

    @Override
    public String toString() {
        if (guild == null) {
            return "hG" + house.id();
        }

        return "hG" + house.id() + ";" + guild.name() + ";" + emblem(guild) + ";" + house.guildRights();
    }

    /**
     * Format the guild emblem for the client
     */
    static String emblem(GameGuild guild) {
        final GuildEmblem emblem = guild.emblem();

        return Integer.toString(emblem.backgroundId(), 36) + "," +
            Integer.toString(emblem.backgroundColor(), 36) + "," +
            Integer.toString(emblem.symbolId(), 36) + "," +
            Integer.toString(emblem.symbolColor(), 36)
        ;
    }
}
