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

package fr.quatrevieux.araknemu.network.game.out.guild;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaxCollectorPacketsTest extends GameBaseCase {
    private GameGuild guild;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
        ;

        player = gamePlayer();
        guild = container.get(GuildService.class).create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));
    }

    private GameTaxCollector taxCollector(int id, int mapId, int hirerId) {
        return new GameTaxCollector(
            new TaxCollector(id, 1, guild.id(), new Position(mapId, 123), Direction.SOUTH_WEST, 12, 45, hirerId, Instant.ofEpochMilli(1764843330000L)),
            guild
        );
    }

    @Test
    void guildTaxCollectors() {
        assertEquals("gITMnull", new GuildTaxCollectors(Collections.emptyList()).toString());
        assertEquals("gITM", new GuildTaxCollectorsNotAvailable().toString());
        assertEquals(
            "gITM+1e;12,45,Bob,1764843330000,,-1,-1;7z8;0;0;45000;7",
            new GuildTaxCollectors(taxCollector(50, 10340, player.id())).toString()
        );
        assertEquals(
            "gITM+1e;12,45,Bob,1764843330000,,-1,-1;7z8;0;0;45000;7|2;12,45,,1764843330000,,-1,-1;7zo;0;0;45000;7",
            new GuildTaxCollectors(Arrays.asList(taxCollector(50, 10340, player.id()), taxCollector(2, 10356, 404))).toString()
        );
    }

    @Test
    void guildTaxCollectorRemoved() {
        assertEquals("gITM-1e", new GuildTaxCollectorRemoved(taxCollector(50, 10340, player.id())).toString());
    }

    @Test
    void taxCollectorMessage() {
        assertEquals("gTS12,45|10340|-4|3|Bob", TaxCollectorMessage.hired(taxCollector(50, 10340, player.id()), new Geolocation(-4, 3), "Bob").toString());
        assertEquals("gTR12,45|10340|-4|3|Robert", TaxCollectorMessage.removed(taxCollector(50, 10340, player.id()), new Geolocation(-4, 3), "Robert").toString());
        assertEquals("gTG12,45|10340|-4|3|Bob|1500", TaxCollectorMessage.harvested(taxCollector(50, 10340, player.id()), new Geolocation(-4, 3), "Bob", 1500, Collections.emptyMap()).toString());

        Map<Integer, Integer> items = new LinkedHashMap<>();
        items.put(284, 3);
        items.put(2411, 1);
        assertEquals("gTG12,45|10340|-4|3|Bob|1500;284,3;2411,1", TaxCollectorMessage.harvested(taxCollector(50, 10340, player.id()), new Geolocation(-4, 3), "Bob", 1500, items).toString());
    }

    @Test
    void restingMessages() {
        assertEquals("csImpossible de poser le percepteur maintenant, il doit se reposer.", TaxCollectorRestingMessage.cannotHireNow().toString());
        assertEquals("csVous ne pouvez pas poser de percepteur ici avant 25 minutes.", TaxCollectorRestingMessage.remainingTime(25).toString());
    }
}
