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

package fr.quatrevieux.araknemu.game.exploration.mountpark;

import fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner;
import fr.quatrevieux.araknemu.data.world.entity.environment.MountPark;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A mount park, with its current owner guild
 */
public final class GameMountPark {
    private final MountPark entity;
    private @Nullable MountParkOwner owner;
    private @Nullable GameGuild guild;

    public GameMountPark(MountPark entity, @Nullable MountParkOwner owner, @Nullable GameGuild guild) {
        this.entity = entity;
        this.owner = owner;
        this.guild = guild;
    }

    /**
     * The map of the park
     */
    public @NonNegative int mapId() {
        return entity.mapId();
    }

    /**
     * The cell where the mounts appear when they are put into the park
     */
    public @NonNegative int mountCell() {
        return entity.mountCell();
    }

    /**
     * The cells inside the park
     */
    public int[] cells() {
        return entity.cells();
    }

    /**
     * The maximum number of mounts in the park
     */
    public @NonNegative int mountCapacity() {
        return entity.mountCapacity();
    }

    /**
     * The maximum number of breeding items in the park
     */
    public @NonNegative int itemCapacity() {
        return entity.itemCapacity();
    }

    /**
     * Check if the park is public : it cannot be bought nor sold
     */
    public boolean isPublic() {
        return entity.isPublic();
    }

    /**
     * Check if the park is owned by the given guild
     *
     * @param guildId The guild id
     */
    public boolean ownedBy(int guildId) {
        return owner != null && owner.guildId() == guildId;
    }

    /**
     * The owner of the park, or null if the park has no owner
     */
    public @Nullable MountParkOwner owner() {
        return owner;
    }

    /**
     * The guild which owns the park, or null if the park has no owner
     */
    public @Nullable GameGuild guild() {
        return guild;
    }

    /**
     * The current price of the park
     * Returns 0 if the park is public, or owned and not for sale
     */
    public @NonNegative long price() {
        if (entity.isPublic()) {
            return 0;
        }

        return owner != null ? owner.salePrice() : entity.price();
    }

    /**
     * The base price of the park
     */
    public @NonNegative long basePrice() {
        return entity.price();
    }

    /**
     * Check if the park can be bought
     */
    public boolean forSale() {
        return price() > 0;
    }

    /**
     * Change the owner of the park
     *
     * @param owner The new owner, or null to remove the owner
     * @param guild The owner guild
     */
    void setOwner(@Nullable MountParkOwner owner, @Nullable GameGuild guild) {
        this.owner = owner;
        this.guild = guild;
    }
}
