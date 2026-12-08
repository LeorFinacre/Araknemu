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

package fr.quatrevieux.araknemu.game.handler.guild;

import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildRight;
import fr.quatrevieux.araknemu.game.mountpark.ParkMountService;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttack;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorService;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.GuildInformationRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildBoosts;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildGeneralInformation;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMembers;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMountParks;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectors;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectorsNotAvailable;
import fr.quatrevieux.araknemu.network.game.out.guild.NoGuildHouses;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorAttackers;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorDefenders;

import fr.quatrevieux.araknemu.game.exploration.house.GuildHouseService;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildHouses;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Send information of a guild panel tab
 */
public final class SendGuildInformation extends AbstractPlayingPacketHandler<GuildInformationRequest> {
    private final TaxCollectorService taxCollectorService;
    private final MountParkService mountParkService;
    private final GuildHouseService houseService;
    private final ParkMountService parkMountService;

    public SendGuildInformation(TaxCollectorService taxCollectorService, MountParkService mountParkService, GuildHouseService houseService, ParkMountService parkMountService) {
        this.taxCollectorService = taxCollectorService;
        this.mountParkService = mountParkService;
        this.houseService = houseService;
        this.parkMountService = parkMountService;
    }

    @Override
    public void handle(GameSession session, GamePlayer player, GuildInformationRequest packet) {
        final GameGuildMember member = player.guildMember();

        if (member == null) {
            return;
        }

        final GameGuild guild = member.guild();

        switch (packet.type()) {
            case GENERAL:
                player.send(new GuildGeneralInformation(guild));
                break;

            case MEMBERS:
                player.send(new GuildMembers(guild.members()));
                break;

            case BOOSTS:
                player.send(new GuildBoosts(guild, taxCollectorService.count(guild)));
                break;

            case TAX_COLLECTORS:
                sendTaxCollectors(player, guild);
                break;

            case MOUNT_PARKS:
                sendMountParks(player, member);
                break;

            case HOUSES:
                sendHouses(player, guild);
                break;

            default:
                // Leave tax collectors panel: nothing to do
        }
    }

    /**
     * Send the guild parks with their mounts
     * A member with the right to manage the mounts of the other members sees all the mounts, other members see only their own mounts
     */
    private void sendMountParks(GamePlayer player, GameGuildMember member) {
        final GameGuild guild = member.guild();
        final boolean all = member.can(GuildRight.MANAGE_OTHER_MOUNT);

        player.send(new GuildMountParks(
            MountParkService.maxParks(guild),
            mountParkService.byGuild(guild),
            park -> parkMountService.summaries(park.mapId()).stream()
                .filter(mount -> all || mount.ownerId() == player.id())
                .collect(Collectors.toList())
        ));
    }

    private void sendHouses(GamePlayer player, GameGuild guild) {
        final List<GuildHouses.Entry> houses = houseService.guildHouses(guild);

        player.send(houses.isEmpty() ? new NoGuildHouses() : new GuildHouses(houses));
    }

    private void sendTaxCollectors(GamePlayer player, GameGuild guild) {
        if (!guild.valid()) {
            player.send(new GuildTaxCollectorsNotAvailable());
            return;
        }

        final Collection<GameTaxCollector> taxCollectors = taxCollectorService.byGuild(guild);

        player.send(new GuildTaxCollectors(taxCollectors));

        for (GameTaxCollector taxCollector : taxCollectors) {
            final TaxCollectorAttack attack = taxCollector.attack();

            if (attack == null) {
                continue;
            }

            player.send(TaxCollectorAttackers.add(taxCollector, attack.attackers()));

            if (!attack.defenders().isEmpty()) {
                player.send(TaxCollectorDefenders.add(taxCollector, attack.defenders()));
            }
        }
    }

    @Override
    public Class<GuildInformationRequest> packet() {
        return GuildInformationRequest.class;
    }
}
