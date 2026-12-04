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

import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorService;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.GuildInformationRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildBoosts;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildGeneralInformation;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMembers;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectors;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectorsNotAvailable;
import fr.quatrevieux.araknemu.network.game.out.guild.NoGuildHouses;
import fr.quatrevieux.araknemu.network.game.out.guild.NoGuildMountParks;

/**
 * Send information of a guild panel tab
 * Tax collectors, mount parks and houses are not yet implemented, so empty lists are sent
 */
public final class SendGuildInformation extends AbstractPlayingPacketHandler<GuildInformationRequest> {
    private final TaxCollectorService taxCollectorService;

    public SendGuildInformation(TaxCollectorService taxCollectorService) {
        this.taxCollectorService = taxCollectorService;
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
                player.send(guild.valid() ? new GuildTaxCollectors(taxCollectorService.byGuild(guild)) : new GuildTaxCollectorsNotAvailable());
                break;

            case MOUNT_PARKS:
                player.send(new NoGuildMountParks());
                break;

            case HOUSES:
                player.send(new NoGuildHouses());
                break;

            default:
                // Leave tax collectors panel: nothing to do
        }
    }

    @Override
    public Class<GuildInformationRequest> packet() {
        return GuildInformationRequest.class;
    }
}
