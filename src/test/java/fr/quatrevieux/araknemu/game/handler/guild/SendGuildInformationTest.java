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
import fr.quatrevieux.araknemu.network.game.in.guild.GuildInformationRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildBoosts;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildGeneralInformation;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildMembers;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectors;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectorsNotAvailable;
import fr.quatrevieux.araknemu.network.game.out.guild.NoGuildHouses;
import fr.quatrevieux.araknemu.network.game.out.guild.NoGuildMountParks;
import org.junit.jupiter.api.Test;

import java.util.Collections;

class SendGuildInformationTest extends GuildHandlerTestCase {
    @Test
    void withoutGuild() throws Exception {
        handlePacket(new GuildInformationRequest(GuildInformationRequest.Type.GENERAL));

        requestStack.assertEmpty();
    }

    @Test
    void informations() throws Exception {
        GameGuild guild = createGuild();

        handlePacket(new GuildInformationRequest(GuildInformationRequest.Type.GENERAL));
        requestStack.assertLast(new GuildGeneralInformation(guild));

        handlePacket(new GuildInformationRequest(GuildInformationRequest.Type.MEMBERS));
        requestStack.assertLast(new GuildMembers(guild.members()));

        handlePacket(new GuildInformationRequest(GuildInformationRequest.Type.BOOSTS));
        requestStack.assertLast(new GuildBoosts(guild, 0));

        handlePacket(new GuildInformationRequest(GuildInformationRequest.Type.TAX_COLLECTORS));
        requestStack.assertLast(new GuildTaxCollectorsNotAvailable());

        setConfigValue("guild.validMembers", "1");
        handlePacket(new GuildInformationRequest(GuildInformationRequest.Type.TAX_COLLECTORS));
        requestStack.assertLast(new GuildTaxCollectors(Collections.emptyList()));

        handlePacket(new GuildInformationRequest(GuildInformationRequest.Type.MOUNT_PARKS));
        requestStack.assertLast(new NoGuildMountParks());

        handlePacket(new GuildInformationRequest(GuildInformationRequest.Type.HOUSES));
        requestStack.assertLast(new NoGuildHouses());

        requestStack.clear();
        handlePacket(new GuildInformationRequest(GuildInformationRequest.Type.LEAVE_TAX_COLLECTORS));
        requestStack.assertEmpty();
    }
}
