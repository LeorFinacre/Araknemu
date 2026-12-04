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

import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorService;
import fr.quatrevieux.araknemu.network.game.in.guild.HireTaxCollectorRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildBoosts;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectors;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorMessage;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorRestingMessage;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class HireTaxCollectorTest extends GuildHandlerTestCase {
    private TaxCollectorService taxCollectorService;
    private ExplorationMapService mapService;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        setConfigValue("guild.validMembers", "1");
        taxCollectorService = container.get(TaxCollectorService.class);
        mapService = container.get(ExplorationMapService.class);
        player.inventory().addKamas(5000);
    }

    @Test
    void success() throws Exception {
        GameGuild guild = createGuild();
        player.changeMap(mapService.load(10340), 123);
        requestStack.clear();

        handlePacket(new HireTaxCollectorRequest());

        GameTaxCollector taxCollector = taxCollectorService.byMap(10340);

        assertEquals(guild, taxCollector.guild());
        requestStack.assertOne(new GuildTaxCollectors(taxCollector));
        requestStack.assertOne(TaxCollectorMessage.hired(taxCollector, mapService.load(10340).geolocation(), "Bob"));
        requestStack.assertLast(new GuildBoosts(guild, 1));
    }

    @Test
    void shouldNotifyOtherMembers() throws Exception {
        GameGuild guild = createGuild();
        ExplorationPlayer other = makeOtherExplorationPlayer();
        guild.join(other.player());
        player.changeMap(mapService.load(10340), 123);
        stackOf(other.player()).clear();

        handlePacket(new HireTaxCollectorRequest());

        GameTaxCollector taxCollector = taxCollectorService.byMap(10340);

        stackOf(other.player()).assertOne(new GuildTaxCollectors(taxCollector));
        stackOf(other.player()).assertOne(TaxCollectorMessage.hired(taxCollector, mapService.load(10340).geolocation(), "Bob"));
    }

    @Test
    void notEnoughKamas() throws Exception {
        createGuild();
        player.changeMap(mapService.load(10340), 123);
        player.inventory().removeKamas(player.inventory().kamas());
        requestStack.clear();

        handlePacket(new HireTaxCollectorRequest());

        requestStack.assertLast(Error.cantHireTaxCollectorNotEnoughKamas());
        assertNull(taxCollectorService.byMap(10340));
    }

    @Test
    void mapWithoutFightPlaces() throws Exception {
        createGuild();

        handlePacket(new HireTaxCollectorRequest());

        requestStack.assertLast(Error.cantPlaceTaxCollectorOnMap());
        assertNull(taxCollectorService.byMap(10300));
    }

    @Test
    void alreadyOnMap() throws Exception {
        createGuild();
        ExplorationPlayer other = makeOtherExplorationPlayer();
        service.create(other.player(), "Other Guild", new GuildEmblem(5, 6, 7, 8));
        other.changeMap(mapService.load(10340), 150);
        other.inventory().addKamas(5000);
        taxCollectorService.hire(other);

        player.changeMap(mapService.load(10340), 123);
        requestStack.clear();

        handlePacket(new HireTaxCollectorRequest());

        requestStack.assertLast(Error.taxCollectorAlreadyOnMap());
    }

    @Test
    void resting() throws Exception {
        GameGuild guild = createGuild();
        player.changeMap(mapService.load(10340), 123);
        taxCollectorService.remove(guild.member(player.id()), taxCollectorService.hire(player));
        requestStack.clear();

        handlePacket(new HireTaxCollectorRequest());

        requestStack.assertAll(
            TaxCollectorRestingMessage.cannotHireNow(),
            TaxCollectorRestingMessage.remainingTime(10)
        );
        assertNull(taxCollectorService.byMap(10340));
    }

    @Test
    void invalidGuildShouldBeIgnored() throws Exception {
        createGuild();
        setConfigValue("guild.validMembers", "10");
        player.changeMap(mapService.load(10340), 123);
        requestStack.clear();

        handlePacket(new HireTaxCollectorRequest());

        requestStack.assertEmpty();
        assertNull(taxCollectorService.byMap(10340));
    }

    @Test
    void withoutGuild() throws Exception {
        player.changeMap(mapService.load(10340), 123);
        requestStack.clear();

        handlePacket(new HireTaxCollectorRequest());

        requestStack.assertEmpty();
    }
}
