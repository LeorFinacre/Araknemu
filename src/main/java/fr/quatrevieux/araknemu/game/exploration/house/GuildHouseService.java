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

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.event.GuildDeleted;
import fr.quatrevieux.araknemu.game.listener.player.house.UnshareHousesOnGuildLeft;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.house.HouseGuildInfos;

import java.time.Duration;
import java.time.Instant;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObjectService;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildHouses;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Handle the houses shared with a guild
 *
 * Rules:
 * - a guild can share a house from its level 10, and one more for each 10 levels
 * - the guild must be valid (enough members) and old enough (see guild.house.minAge)
 * - the owner gives rights to the guild (see {@link GuildHouseRight})
 * - the houses are not shared anymore when the guild is deleted, or when the owner leaves the guild
 */
public final class GuildHouseService implements EventsSubscriber {
    /**
     * Item template of the guild hearth potion : teleport the player to a house shared with its guild
     */
    public static final int GUILD_HEARTH_POTION = 8883;

    /**
     * Number of guild levels required to share one house
     * A guild can share a house from its level 10, and one more for each 10 levels
     */
    public static final int GUILD_LEVELS_PER_HOUSE = 10;

    private final HouseService houseService;
    private final ExplorationMapService mapService;
    private final InteractiveObjectService interactiveObjectService;
    private final GameConfiguration configuration;

    public GuildHouseService(HouseService houseService, ExplorationMapService mapService, InteractiveObjectService interactiveObjectService, GameConfiguration configuration) {
        this.houseService = houseService;
        this.mapService = mapService;
        this.interactiveObjectService = interactiveObjectService;
        this.configuration = configuration;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    event.player().dispatcher().add(new UnshareHousesOnGuildLeft(event.player(), GuildHouseService.this));
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
            new Listener<GuildDeleted>() {
                @Override
                public void on(GuildDeleted event) {
                    GuildHouseService.this.unshareAll(event.guild().id(), 0);
                }

                @Override
                public Class<GuildDeleted> event() {
                    return GuildDeleted.class;
                }
            },
        };
    }

    /**
     * Get the houses shared with the guild, with the position of their door on the world map
     */
    public List<GuildHouses.Entry> guildHouses(GameGuild guild) {
        final List<GuildHouses.Entry> list = new ArrayList<>();

        for (GameHouse house : houseService.byGuild(guild.id())) {
            list.add(new GuildHouses.Entry(house, location(house), skills(house)));
        }

        return list;
    }

    /**
     * Get the skills of the interactive objects inside the house (e.g. workshops)
     */
    public Set<Integer> skills(GameHouse house) {
        final Set<Integer> skills = new TreeSet<>();

        for (int mapId : house.indoorMaps()) {
            if (mapId < 0) {
                continue;
            }

            try {
                for (InteractiveObject object : interactiveObjectService.all(mapService.load(mapId))) {
                    Arrays.stream(object.template().skills()).forEach(skills::add);
                }
            } catch (EntityNotFoundException e) {
                // Ignore missing map
            }
        }

        return skills;
    }

    /**
     * Get the position of the house door on the world map
     */
    private Geolocation location(GameHouse house) {
        final Position[] doors = house.doors();

        try {
            return doors.length > 0 ? mapService.load(doors[0].map()).geolocation() : new Geolocation(0, 0);
        } catch (EntityNotFoundException e) {
            return new Geolocation(0, 0);
        }
    }

    /**
     * Maximum number of houses which can be shared with the guild
     */
    public static int maxGuildHouses(GameGuild guild) {
        return guild.level() / GUILD_LEVELS_PER_HOUSE;
    }

    /**
     * Check if the guild is old enough to share a house
     * The minimal age is configured by guild.house.minAge, and 0 disables the check
     */
    public boolean oldEnough(GameGuild guild) {
        final Duration minAge = configuration.guild().houseMinAge();

        return minAge.isZero() || !guild.creationDate().plus(minAge).isAfter(Instant.now());
    }

    /**
     * Send the sharing state of the house to its owner
     */
    public void sendGuildInfos(GameHouse house, GamePlayer player) {
        player.send(new HouseGuildInfos(house, houseService.guild(house)));
    }

    /**
     * Share the house with the guild of its owner
     * The guild must be valid, old enough, and must not already share its maximum number of houses
     *
     * @param house The house
     * @param player The owner
     *
     * @return true if the house is shared
     */
    public synchronized boolean share(GameHouse house, GamePlayer player) {
        final HouseOwner owner = house.owner();

        if (owner == null || owner.accountId() != player.account().id()) {
            return false;
        }

        final GameGuildMember member = player.guildMember();

        if (member == null) {
            player.send(new fr.quatrevieux.araknemu.network.game.out.info.Error(135));
            return false;
        }

        final GameGuild guild = member.guild();

        if (owner.guildId() != guild.id() && !canShare(guild)) {
            player.send(new fr.quatrevieux.araknemu.network.game.out.info.Error(151));
            sendGuildInfos(house, player);
            return false;
        }

        if (owner.guildId() != guild.id()) {
            updateGuild(house, owner, guild.id(), 0);
        }

        sendGuildInfos(house, player);

        return true;
    }

    /**
     * Stop sharing the house with the guild
     *
     * @return true on success, or false if the player is not the owner
     */
    public synchronized boolean unshare(GameHouse house, GamePlayer player) {
        final HouseOwner owner = house.owner();

        if (owner == null || owner.accountId() != player.account().id()) {
            return false;
        }

        updateGuild(house, owner, 0, 0);
        sendGuildInfos(house, player);

        return true;
    }

    /**
     * Change the rights of the guild which shares the house
     *
     * @return true on success, or false if the player is not the owner, or if the house is not shared
     */
    public synchronized boolean changeGuildRights(GameHouse house, GamePlayer player, int rights) {
        final HouseOwner owner = house.owner();

        if (owner == null || owner.accountId() != player.account().id() || owner.guildId() <= 0) {
            return false;
        }

        updateGuild(house, owner, owner.guildId(), rights & GuildHouseRight.ALL);
        sendGuildInfos(house, player);

        return true;
    }

    /**
     * Stop sharing the houses with the guild
     *
     * @param guildId The guild
     * @param accountId Only the houses of this account are unshared. Use 0 for all the houses.
     */
    public synchronized void unshareAll(int guildId, int accountId) {
        for (GameHouse house : houseService.byGuild(guildId)) {
            final HouseOwner owner = house.owner();

            if (owner != null && (accountId == 0 || owner.accountId() == accountId)) {
                updateGuild(house, owner, 0, 0);
            }
        }
    }

    /**
     * Teleport the player in a house shared with its guild, using a guild hearth potion
     * The house must give the teleport right to the guild
     *
     * @return true if the player is teleported
     */
    public boolean teleportToGuildHouse(ExplorationPlayer player, int houseId) {
        final GameHouse house = houseService.get(houseId);

        if (house == null || !house.sharedWith(player.player().guildMember())) {
            player.send(new fr.quatrevieux.araknemu.network.game.out.info.Error(135));
            return false;
        }

        // Already inside the house : the potion is not consumed
        if (house.indoor(player.position().map())) {
            return false;
        }

        if (!house.hasGuildRight(GuildHouseRight.TELEPORT)) {
            player.send(new fr.quatrevieux.araknemu.network.game.out.info.Error(136));
            return false;
        }

        final InventoryEntry potion = player.inventory().stream()
            .filter(entry -> entry.templateId() == GUILD_HEARTH_POTION)
            .findFirst()
            .orElse(null)
        ;

        if (potion == null) {
            player.send(new fr.quatrevieux.araknemu.network.game.out.info.Error(137));
            return false;
        }

        if (!houseService.enter(player, house)) {
            return false;
        }

        potion.remove(1);

        return true;
    }

    private boolean canShare(GameGuild guild) {
        return guild.valid() && houseService.byGuild(guild.id()).size() < maxGuildHouses(guild) && oldEnough(guild);
    }

    private void updateGuild(GameHouse house, HouseOwner owner, int guildId, int rights) {
        owner.setGuild(guildId, rights);
        houseService.saveOwner(house, owner);
    }
}
