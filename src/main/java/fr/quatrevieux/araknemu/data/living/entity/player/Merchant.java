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

package fr.quatrevieux.araknemu.data.living.entity.player;

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.value.Colors;
import fr.quatrevieux.araknemu.data.value.Position;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Player in merchant mode : the character stays on the map while the player is disconnected
 *
 * The sprite properties are saved when the merchant mode starts,
 * and the kamas earned by the sales are kept here until the next login of the player
 */
public final class Merchant {
    private final int playerId;
    private final int serverId;
    private final Position position;
    private final Direction orientation;
    private final String name;
    private final int gfxId;
    private final String size;
    private final Colors colors;
    private final String accessories;
    private final String guildName;
    private final String guildEmblem;
    private @NonNegative long earnedKamas;

    public Merchant(int playerId, int serverId, Position position, Direction orientation, String name, int gfxId, String size, Colors colors, String accessories, String guildName, String guildEmblem, @NonNegative long earnedKamas) {
        this.playerId = playerId;
        this.serverId = serverId;
        this.position = position;
        this.orientation = orientation;
        this.name = name;
        this.gfxId = gfxId;
        this.size = size;
        this.colors = colors;
        this.accessories = accessories;
        this.guildName = guildName;
        this.guildEmblem = guildEmblem;
        this.earnedKamas = earnedKamas;
    }

    /**
     * Create a merchant instance used as primary key
     */
    public Merchant(int playerId) {
        this(playerId, 0, new Position(0, 0), Direction.EAST, "", 0, "100x100", new Colors(-1, -1, -1), "", "", "", 0);
    }

    public int playerId() {
        return playerId;
    }

    public int serverId() {
        return serverId;
    }

    public Position position() {
        return position;
    }

    public Direction orientation() {
        return orientation;
    }

    public String name() {
        return name;
    }

    public int gfxId() {
        return gfxId;
    }

    /**
     * The sprite size, formatted as "[x]x[y]" in percent
     */
    public String size() {
        return size;
    }

    public Colors colors() {
        return colors;
    }

    /**
     * The accessories, formatted for the sprite packet
     */
    public String accessories() {
        return accessories;
    }

    /**
     * The guild name, or an empty string if the player has no guild
     */
    public String guildName() {
        return guildName;
    }

    /**
     * The guild emblem, formatted for the sprite packet, or an empty string if the player has no guild
     */
    public String guildEmblem() {
        return guildEmblem;
    }

    /**
     * The kamas earned by the sales since the start of the merchant mode
     */
    public @NonNegative long earnedKamas() {
        return earnedKamas;
    }

    public void setEarnedKamas(@NonNegative long earnedKamas) {
        this.earnedKamas = earnedKamas;
    }
}
