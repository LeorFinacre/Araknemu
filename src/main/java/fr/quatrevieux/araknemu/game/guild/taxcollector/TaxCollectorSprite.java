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

package fr.quatrevieux.araknemu.game.guild.taxcollector;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;

/**
 * Sprite of a tax collector on exploration map
 */
public final class TaxCollectorSprite implements Sprite {
    /**
     * The tax collector gfx id
     */
    public static final int GFX_ID = 6000;

    private final GameTaxCollector taxCollector;

    public TaxCollectorSprite(GameTaxCollector taxCollector) {
        this.taxCollector = taxCollector;
    }

    @Override
    public int id() {
        return taxCollector.id();
    }

    @Override
    public int cell() {
        return taxCollector.position().cell();
    }

    @Override
    public int gfxId() {
        return GFX_ID;
    }

    @Override
    public Direction orientation() {
        return taxCollector.orientation();
    }

    @Override
    public Type type() {
        return Type.COLLECTOR;
    }

    /**
     * The name is composed of the first and last name ids, separated by a comma
     */
    @Override
    public String name() {
        return taxCollector.firstName() + "," + taxCollector.lastName();
    }

    /**
     * Format: cell;direction;bonus;id;firstName,lastName;type;gfxID^scale;guildLevel;guildName;guildEmblem
     */
    @Override
    public String toString() {
        final GameGuild guild = taxCollector.guild();
        final GuildEmblem emblem = guild.emblem();

        return
            cell() + ";" +
            orientation().ordinal() + ";" +
            "0;" + // Bonus
            id() + ";" +
            name() + ";" +
            type().id() + ";" +
            gfxId() + "^100;" +
            guild.level() + ";" +
            guild.name() + ";" +
            Integer.toString(emblem.backgroundId(), 36) + "," +
            Integer.toString(emblem.backgroundColor(), 36) + "," +
            Integer.toString(emblem.symbolId(), 36) + "," +
            Integer.toString(emblem.symbolColor(), 36)
        ;
    }
}
