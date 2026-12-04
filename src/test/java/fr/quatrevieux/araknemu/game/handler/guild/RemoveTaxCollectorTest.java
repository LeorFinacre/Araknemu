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
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.RemoveTaxCollectorRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectorRemoved;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class RemoveTaxCollectorTest extends GuildHandlerTestCase {
    private TaxCollectorService taxCollectorService;
    private ExplorationMap map;
    private GameGuild guild;
    private GameTaxCollector taxCollector;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        setConfigValue("guild.validMembers", "1");
        taxCollectorService = container.get(TaxCollectorService.class);
        map = container.get(ExplorationMapService.class).load(10340);
        player.inventory().addKamas(5000);
        player.changeMap(map, 123);

        guild = createGuild();
        taxCollector = taxCollectorService.hire(player);
        requestStack.clear();
    }

    private GameSession sessionOf(GamePlayer player) throws Exception {
        Field field = GamePlayer.class.getDeclaredField("session");
        field.setAccessible(true);

        return (GameSession) field.get(player);
    }

    @Test
    void success() throws Exception {
        handlePacket(new RemoveTaxCollectorRequest(taxCollector.id()));

        assertNull(taxCollectorService.byMap(10340));
        assertFalse(map.has(taxCollector.id()));
        requestStack.assertOne(new GuildTaxCollectorRemoved(taxCollector));
        requestStack.assertOne(TaxCollectorMessage.removed(taxCollector, map.geolocation(), "Bob"));
    }

    @Test
    void notFound() throws Exception {
        handlePacket(new RemoveTaxCollectorRequest(-404));

        requestStack.assertEmpty();
        assertSame(taxCollector, taxCollectorService.byMap(10340));
    }

    @Test
    void notATaxCollector() throws Exception {
        handlePacket(new RemoveTaxCollectorRequest(player.id()));

        requestStack.assertEmpty();
        assertSame(taxCollector, taxCollectorService.byMap(10340));
    }

    @Test
    void otherGuild() throws Exception {
        ExplorationPlayer other = makeOtherExplorationPlayer();
        service.create(other.player(), "Other Guild", new GuildEmblem(5, 6, 7, 8));
        other.changeMap(map, 150);
        requestStack.clear();

        new RemoveTaxCollector(taxCollectorService).handle(sessionOf(other.player()), new RemoveTaxCollectorRequest(taxCollector.id()));

        assertSame(taxCollector, taxCollectorService.byMap(10340));
        requestStack.assertEmpty();
    }

    @Test
    void notEnoughRights() throws Exception {
        ExplorationPlayer other = makeOtherExplorationPlayer();
        guild.join(other.player());
        other.changeMap(map, 150);
        requestStack.clear();

        new RemoveTaxCollector(taxCollectorService).handle(sessionOf(other.player()), new RemoveTaxCollectorRequest(taxCollector.id()));

        assertSame(taxCollector, taxCollectorService.byMap(10340));
        requestStack.assertEmpty();
    }
}
