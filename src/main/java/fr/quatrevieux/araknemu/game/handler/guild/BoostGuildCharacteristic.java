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
import fr.quatrevieux.araknemu.game.guild.GuildBoost;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorService;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.BoostGuildCharacteristicRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildBoosts;

/**
 * Boost a tax collector characteristic of the guild
 * The boosts information is always sent back to refresh the client
 */
public final class BoostGuildCharacteristic extends AbstractPlayingPacketHandler<BoostGuildCharacteristicRequest> {
    private final TaxCollectorService taxCollectorService;

    public BoostGuildCharacteristic(TaxCollectorService taxCollectorService) {
        this.taxCollectorService = taxCollectorService;
    }

    @Override
    public void handle(GameSession session, GamePlayer player, BoostGuildCharacteristicRequest packet) {
        final GameGuildMember member = player.guildMember();

        if (member == null) {
            return;
        }

        final GameGuild guild = member.guild();

        try {
            final GuildBoost boost = GuildBoost.byCode(packet.characteristic());

            if (boost != null) {
                guild.boost(member, boost);
            }
        } catch (GuildException e) {
            // Boost not allowed: ignore the request
        }

        player.send(new GuildBoosts(guild, taxCollectorService.count(guild)));
    }

    @Override
    public Class<BoostGuildCharacteristicRequest> packet() {
        return BoostGuildCharacteristicRequest.class;
    }
}
