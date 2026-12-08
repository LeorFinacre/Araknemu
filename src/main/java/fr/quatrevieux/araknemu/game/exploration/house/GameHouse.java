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

package fr.quatrevieux.araknemu.game.exploration.house;

import java.util.LinkedHashSet;
import java.util.Set;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.House;
import org.checkerframework.checker.index.qual.NonNegative;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A house, with its current owner
 */
public final class GameHouse {
    private final House entity;
    private @Nullable HouseOwner owner;
    private String ownerPseudo;

    public GameHouse(House entity, @Nullable HouseOwner owner, String ownerPseudo) {
        this.entity = entity;
        this.owner = owner;
        this.ownerPseudo = ownerPseudo;
    }

    /**
     * The house id, as defined in the client lang file
     */
    public @NonNegative int id() {
        return entity.id();
    }

    /**
     * The doors of the house
     */
    public Position[] doors() {
        return entity.doors();
    }

    /**
     * The position where the player is teleported when entering the house
     */
    public Position entrance() {
        return entity.entrance();
    }

    /**
     * Check if the house has an owner
     */
    public boolean indoor(int mapId) {
        if (entity.entrance().map() == mapId) {
            return true;
        }

        for (int indoorMap : entity.indoorMaps()) {
            if (indoorMap == mapId) {
                return true;
            }
        }

        return false;
    }

    /**
     * Get all the maps inside the house (the entrance map is always included)
     */
    public Set<Integer> indoorMaps() {
        final Set<Integer> maps = new LinkedHashSet<>();

        maps.add(entity.entrance().map());

        for (int map : entity.indoorMaps()) {
            maps.add(map);
        }

        return maps;
    }

    public boolean owned() {
        return owner != null;
    }

    /**
     * Check if the house is owned by the given account
     *
     * @param accountId The account id
     */
    public boolean ownedBy(int accountId) {
        return owner != null && owner.accountId() == accountId;
    }

    /**
     * The owner of the house, or null if the house has no owner
     */
    public @Nullable HouseOwner owner() {
        return owner;
    }

    /**
     * The pseudo of the owner account
     * An empty string is returned if the house has no owner
     */
    public String ownerPseudo() {
        return ownerPseudo;
    }

    /**
     * Check if the house can be bought
     * A house without owner is always for sale, at its base price
     */
    public boolean forSale() {
        return price() > 0;
    }

    /**
     * The current price of the house
     * Returns 0 if the house is owned and not for sale
     */
    public @NonNegative long price() {
        return owner != null ? owner.salePrice() : entity.price();
    }

    /**
     * Check if the house is locked by a code
     */
    public boolean locked() {
        return owner != null && !owner.lockCode().isEmpty();
    }

    /**
     * Check if the given code unlock the house
     *
     * @param code The code entered by the player
     */
    /**
     * Get the id of the guild which shares the house
     *
     * @return The guild id, or 0 if the house is not shared
     */
    public int guildId() {
        return owner != null ? owner.guildId() : 0;
    }

    /**
     * Get the rights given to the guild which shares the house
     *
     * @see GuildHouseRight
     */
    public int guildRights() {
        final HouseOwner owner = this.owner;

        return owner != null && owner.guildId() > 0 ? owner.guildRights() : 0;
    }

    /**
     * Check if the house is shared with the guild of the given member
     *
     * @param member The guild member. Can be null if the player has no guild.
     */
    public boolean sharedWith(@Nullable GameGuildMember member) {
        return member != null && guildId() > 0 && member.guild().id() == guildId();
    }

    /**
     * Check if the given right is given to the guild which shares the house
     *
     * @param right The right to check. One of the {@link GuildHouseRight} constant.
     */
    public boolean hasGuildRight(int right) {
        return (guildRights() & right) == right;
    }

    /**
     * Check if the player can access without code to the house or its chests
     * The owner always can, and the guild members can if the right is given
     *
     * @param accountId The account of the player
     * @param member The guild member of the player
     * @param allowRight The right allowing the guild members
     */
    public boolean freeAccess(int accountId, @Nullable GameGuildMember member, int allowRight) {
        return ownedBy(accountId) || sharedWith(member) && hasGuildRight(allowRight);
    }

    /**
     * Check if the access to the house or its chests is forbidden to the player
     * Only players which are not the owner, nor a member of the guild, can be forbidden
     *
     * @param accountId The account of the player
     * @param member The guild member of the player
     * @param forbidRight The right forbidding the other players
     */
    public boolean forbidden(int accountId, @Nullable GameGuildMember member, int forbidRight) {
        return !ownedBy(accountId) && !sharedWith(member) && hasGuildRight(forbidRight);
    }

    public boolean checkCode(String code) {
        return owner != null && owner.lockCode().equals(code);
    }

    /**
     * Change the owner of the house
     *
     * @param owner The new owner, or null to remove the owner
     * @param ownerPseudo The pseudo of the owner account
     */
    void setOwner(@Nullable HouseOwner owner, String ownerPseudo) {
        this.owner = owner;
        this.ownerPseudo = ownerPseudo;
    }
}
