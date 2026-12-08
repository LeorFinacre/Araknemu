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

package fr.quatrevieux.araknemu.game.guild.taxcollector;

import fr.quatrevieux.araknemu.game.job.craft.CraftPublicModeService;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollectorItem;
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorRepository;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeFactory;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.handler.exchange.AskExchange;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import fr.quatrevieux.araknemu.network.game.in.exchange.ExchangeRequest;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.StorageList;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.storage.StorageKamas;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.storage.StorageMovementError;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.storage.StorageObject;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectorRemoved;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorMessage;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaxCollectorExchangePartyTest extends GameBaseCase {
    private TaxCollectorService service;
    private ItemService itemService;
    private ExplorationPlayer player;
    private ExplorationMap map;
    private GameGuild guild;
    private GameTaxCollector taxCollector;
    private Item salt;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushExperience().pushItemTemplates();
        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
            .use(TaxCollector.class)
            .use(TaxCollectorItem.class)
        ;

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        container.get(GuildService.class).init(container.get(Logger.class));
        service = container.get(TaxCollectorService.class);
        service.init(container.get(Logger.class));
        itemService = container.get(ItemService.class);

        setConfigValue("guild.validMembers", "1");

        player = explorationPlayer();
        map = container.get(ExplorationMapService.class).load(10340);
        player.changeMap(map, 123);
        player.inventory().addKamas(5000);

        guild = container.get(GuildService.class).create(player.player(), "My Guild", new GuildEmblem(1, 2, 3, 4));
        taxCollector = service.hire(player);

        salt = itemService.create(284);
        Map<Item, Integer> items = new HashMap<>();
        items.put(salt, 5);
        service.collect(taxCollector, 500, 100, items);

        requestStack.clear();
    }

    private TaxCollectorExchangeParty start() {
        TaxCollectorExchangeParty party = new TaxCollectorExchangeParty(player, taxCollector, service);
        player.interactions().start(party.dialog());

        return party;
    }

    @Test
    void startWithFactory() {
        player.interactions().start(container.get(ExchangeFactory.class).create(ExchangeType.COLLECTOR, player, taxCollector));

        requestStack.assertAll(
            new ExchangeCreated(ExchangeType.COLLECTOR, taxCollector),
            new StorageList(taxCollector.items(), 100)
        );

        assertTrue(player.interactions().busy());
        assertTrue(taxCollector.harvested());
    }

    @Test
    void askExchangeHandler() throws Exception {
        new AskExchange(container.get(ExchangeFactory.class), container.get(PlayerStoreService.class), container.get(CraftPublicModeService.class), container.get(fr.quatrevieux.araknemu.game.mount.MountService.class)).handle(session, new ExchangeRequest(ExchangeType.COLLECTOR, taxCollector.id(), null));

        requestStack.assertOne(new ExchangeCreated(ExchangeType.COLLECTOR, taxCollector));
        assertTrue(taxCollector.harvested());
    }

    @Test
    void factoryErrors() throws Exception {
        TaxCollectorExchangeFactory factory = new TaxCollectorExchangeFactory(service);

        assertThrows(IllegalArgumentException.class, () -> factory.create(ExchangeType.BANK, player, taxCollector));

        ExplorationPlayer other = makeOtherExplorationPlayer();
        assertEquals(GuildException.Reason.NOT_A_MEMBER, assertThrows(GuildException.class, () -> factory.create(ExchangeType.COLLECTOR, other, taxCollector)).reason());

        guild.join(other.player());
        assertEquals(GuildException.Reason.NOT_ENOUGH_RIGHTS, assertThrows(GuildException.class, () -> factory.create(ExchangeType.COLLECTOR, other, taxCollector)).reason());

        start();
        assertEquals(GuildException.Reason.TAX_COLLECTOR_BUSY, assertThrows(GuildException.class, () -> factory.create(ExchangeType.COLLECTOR, player, taxCollector)).reason());
    }

    @Test
    void takeItem() {
        TaxCollectorExchangeParty party = start();
        TaxCollectorEntry entry = taxCollector.items().get(0);
        requestStack.clear();

        party.item(entry.id(), -2);

        assertEquals(3, entry.quantity());
        assertEquals(2, player.inventory().stream().filter(e -> e.item().equals(salt)).findFirst().get().quantity());
        requestStack.assertLast(new StorageObject(entry));
        assertEquals(3, container.get(TaxCollectorItemRepository.class).get(entry.entity()).quantity());

        party.item(entry.id(), -10);

        assertEquals(0, entry.quantity());
        assertTrue(taxCollector.items().isEmpty());
        assertEquals(5, player.inventory().stream().filter(e -> e.item().equals(salt)).findFirst().get().quantity());
        requestStack.assertLast("EsKO-" + entry.id());
        assertFalse(container.get(TaxCollectorItemRepository.class).has(entry.entity()));
    }

    @Test
    void itemErrors() {
        TaxCollectorExchangeParty party = start();
        TaxCollectorEntry entry = taxCollector.items().get(0);

        party.item(entry.id(), 1);
        requestStack.assertLast(new StorageMovementError());

        party.item(404, -1);
        requestStack.assertLast(new StorageMovementError());

        assertEquals(5, entry.quantity());
    }

    @Test
    void takeKamas() {
        TaxCollectorExchangeParty party = start();
        long kamas = player.inventory().kamas();

        party.kamas(-30);

        assertEquals(70, taxCollector.kamas());
        assertEquals(kamas + 30, player.inventory().kamas());
        requestStack.assertLast(new StorageKamas(70));
        assertEquals(70, container.get(TaxCollectorRepository.class).get(new TaxCollector(taxCollector.taxCollectorId())).kamas());

        party.kamas(-1000);

        assertEquals(0, taxCollector.kamas());
        assertEquals(kamas + 100, player.inventory().kamas());

        party.kamas(10);
        requestStack.assertLast(new StorageMovementError());
    }

    @Test
    void leaveShouldHarvest() {
        TaxCollectorExchangeParty party = start();
        long guildXp = guild.experience();

        party.item(taxCollector.items().get(0).id(), -3);
        requestStack.clear();

        party.leave();

        assertFalse(player.interactions().busy());
        assertEquals(guildXp + 500, guild.experience());
        assertNull(service.get(taxCollector.taxCollectorId()));
        assertFalse(map.has(taxCollector.id()));
        assertFalse(container.get(TaxCollectorRepository.class).has(new TaxCollector(taxCollector.taxCollectorId())));
        assertTrue(container.get(TaxCollectorItemRepository.class).byTaxCollector(new TaxCollector(taxCollector.taxCollectorId())).isEmpty());
        assertTrue(service.remainingRestTime(guild, map).compareTo(Duration.ZERO) > 0);

        requestStack.assertAll(
            ExchangeLeaved.accepted(),
            "GM|-" + taxCollector.id(), // The tax collector leaves the map
            new GuildTaxCollectorRemoved(taxCollector),
            TaxCollectorMessage.harvested(taxCollector, map.geolocation(), "Bob", 500, Collections.singletonMap(284, 3))
        );

    }

    @Test
    void collectDuringHarvestShouldBeIgnored() {
        start();

        service.collect(taxCollector, 100, 100, Collections.emptyMap());

        assertEquals(500, taxCollector.experience());
        assertEquals(100, taxCollector.kamas());
    }

    @Test
    void values() {
        TaxCollectorExchangeParty party = new TaxCollectorExchangeParty(player, taxCollector, service);

        assertEquals(ExchangeType.COLLECTOR, party.type());
        assertSame(player, party.actor());
        assertSame(taxCollector, party.target());
        assertThrows(UnsupportedOperationException.class, party::toggleAccept);
    }
}
