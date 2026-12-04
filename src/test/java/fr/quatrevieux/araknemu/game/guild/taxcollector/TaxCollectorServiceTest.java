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

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollectorItem;
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorRepository;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildBoost;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.GuildRight;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.guild.event.GuildDeleted;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaxCollectorServiceTest extends GameBaseCase {
    private TaxCollectorService service;
    private GuildService guildService;
    private ExplorationMapService mapService;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushExperience();
        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
            .use(TaxCollector.class)
            .use(TaxCollectorItem.class)
        ;

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        guildService = container.get(GuildService.class);
        guildService.init(container.get(Logger.class));
        mapService = container.get(ExplorationMapService.class);
        service = container.get(TaxCollectorService.class);
        service.init(container.get(Logger.class));

        setConfigValue("guild.validMembers", "1");

        player = explorationPlayer();
        player.changeMap(mapService.load(10340), 123);
        player.inventory().addKamas(5000);
    }

    private static void assertGuildError(GuildException.Reason reason, Runnable action) {
        assertEquals(reason, assertThrows(GuildException.class, action::run).reason());
    }

    private GameGuild createGuild() {
        return guildService.create(player.player(), "My Guild", new GuildEmblem(1, 2, 3, 4));
    }

    @Test
    void hire() {
        GameGuild guild = createGuild();
        long kamas = player.inventory().kamas();

        GameTaxCollector taxCollector = service.hire(player);

        assertSame(guild, taxCollector.guild());
        assertEquals(new Position(10340, 123), taxCollector.position());
        assertEquals(Direction.SOUTH_WEST, taxCollector.orientation());
        assertEquals(player.id(), taxCollector.hirerId());
        assertTrue(taxCollector.firstName() >= 1 && taxCollector.firstName() <= TaxCollectorService.FIRST_NAMES_COUNT);
        assertTrue(taxCollector.lastName() >= 1 && taxCollector.lastName() <= TaxCollectorService.LAST_NAMES_COUNT);
        assertTrue(Instant.now().getEpochSecond() - taxCollector.hireDate().getEpochSecond() < 5);

        assertEquals(kamas - 1010, player.inventory().kamas());
        assertSame(player.map(), taxCollector.map());
        assertSame(taxCollector, player.map().creature(taxCollector.id()));

        assertSame(taxCollector, service.get(taxCollector.taxCollectorId()));
        assertSame(taxCollector, service.byMap(10340));
        assertEquals(Collections.singletonList(taxCollector), service.byGuild(guild));
        assertEquals(1, service.count(guild));
        assertTrue(container.get(TaxCollectorRepository.class).has(new TaxCollector(taxCollector.taxCollectorId())));
    }

    @Test
    void hireWithoutGuild() {
        assertGuildError(GuildException.Reason.NOT_A_MEMBER, () -> service.hire(player));
    }

    @Test
    void hireNotEnoughRights() throws Exception {
        GameGuild guild = createGuild();
        ExplorationPlayer other = makeOtherExplorationPlayer();
        guild.join(other.player());
        other.changeMap(mapService.load(10340), 150);
        other.inventory().addKamas(5000);

        assertGuildError(GuildException.Reason.NOT_ENOUGH_RIGHTS, () -> service.hire(other));

        guild.changeMember(guild.member(player.id()), guild.member(other.id()), 3, 0, GuildRight.HIRE_TAX_COLLECTOR.value());
        assertEquals(10340, service.hire(other).position().map());
    }

    @Test
    void hireInvalidGuild() {
        createGuild();
        setConfigValue("guild.validMembers", "10");

        assertGuildError(GuildException.Reason.NOT_ENOUGH_MEMBERS, () -> service.hire(player));
    }

    @Test
    void hireLimitReached() throws Exception {
        GameGuild guild = createGuild();
        service.hire(player);
        player.changeMap(mapService.load(10342), 200);

        assertGuildError(GuildException.Reason.TAX_COLLECTOR_LIMIT_REACHED, () -> service.hire(player));

        guild.addExperience(guildService.experienceForLevel(3));
        guild.boost(guild.member(player.id()), GuildBoost.TAX_COLLECTORS);

        assertEquals(10342, service.hire(player).position().map());
        assertEquals(2, service.count(guild));
    }

    @Test
    void hireAlreadyOnMap() throws Exception {
        createGuild();
        service.hire(player);

        ExplorationPlayer other = makeOtherExplorationPlayer();
        guildService.create(other.player(), "Other Guild", new GuildEmblem(5, 6, 7, 8));
        other.changeMap(mapService.load(10340), 150);
        other.inventory().addKamas(5000);

        assertGuildError(GuildException.Reason.TAX_COLLECTOR_ALREADY_ON_MAP, () -> service.hire(other));
    }

    @Test
    void hireOnMapWithoutFightPlaces() throws Exception {
        createGuild();
        player.changeMap(mapService.load(10540), 200);

        assertGuildError(GuildException.Reason.TAX_COLLECTOR_NOT_ALLOWED_ON_MAP, () -> service.hire(player));
    }

    @Test
    void hireNotEnoughKamas() {
        createGuild();
        player.inventory().removeKamas(player.inventory().kamas() - 1000);

        assertGuildError(GuildException.Reason.NOT_ENOUGH_KAMAS, () -> service.hire(player));
        assertEquals(1000, player.inventory().kamas());
        assertNull(service.byMap(10340));
    }

    @Test
    void remove() {
        GameGuild guild = createGuild();
        GameTaxCollector taxCollector = service.hire(player);
        ExplorationMap map = player.map();

        service.remove(guild.member(player.id()), taxCollector);

        assertNull(service.get(taxCollector.taxCollectorId()));
        assertNull(service.byMap(10340));
        assertEquals(0, service.count(guild));
        assertFalse(map.has(taxCollector.id()));
        assertNull(taxCollector.map());
        assertFalse(container.get(TaxCollectorRepository.class).has(new TaxCollector(taxCollector.taxCollectorId())));
    }

    @Test
    void removeFromOtherGuild() throws Exception {
        createGuild();
        GameTaxCollector taxCollector = service.hire(player);

        ExplorationPlayer other = makeOtherExplorationPlayer();
        GameGuild otherGuild = guildService.create(other.player(), "Other Guild", new GuildEmblem(5, 6, 7, 8));

        assertGuildError(GuildException.Reason.NOT_A_MEMBER, () -> service.remove(otherGuild.member(other.id()), taxCollector));
        assertSame(taxCollector, service.byMap(10340));
    }

    @Test
    void removeNotEnoughRights() throws Exception {
        GameGuild guild = createGuild();
        GameTaxCollector taxCollector = service.hire(player);
        GameGuildMember member = guild.join(makeOtherPlayer());

        assertGuildError(GuildException.Reason.NOT_ENOUGH_RIGHTS, () -> service.remove(member, taxCollector));
        assertSame(taxCollector, service.byMap(10340));
    }

    @Test
    void guildDeletedShouldRemoveTaxCollectors() {
        GameGuild guild = createGuild();
        GameTaxCollector taxCollector = service.hire(player);
        ExplorationMap map = player.map();

        guild.leave(guild.member(player.id()));

        assertNull(service.byMap(10340));
        assertFalse(map.has(taxCollector.id()));
        assertFalse(container.get(TaxCollectorRepository.class).has(new TaxCollector(taxCollector.taxCollectorId())));
    }

    @Test
    void init() {
        int serverId = container.get(GameConfiguration.class).id();
        GameGuild guild = createGuild();
        TaxCollector entity = dataSet.push(new TaxCollector(-1, serverId, guild.id(), new Position(10342, 200), Direction.EAST, 3, 4, player.id(), Instant.parse("2026-12-04T10:15:30Z")));
        TaxCollector orphan = dataSet.push(new TaxCollector(-1, serverId, 404, new Position(10340, 200), Direction.EAST, 3, 4, player.id(), Instant.parse("2026-12-04T10:15:30Z")));
        TaxCollector otherServer = dataSet.push(new TaxCollector(-1, serverId + 1, guild.id(), new Position(10300, 200), Direction.EAST, 3, 4, player.id(), Instant.parse("2026-12-04T10:15:30Z")));

        service.init(container.get(Logger.class));

        GameTaxCollector taxCollector = service.get(entity.id());

        assertSame(guild, taxCollector.guild());
        assertSame(taxCollector, service.byMap(10342));
        assertSame(mapService.load(10342), taxCollector.map());
        assertSame(taxCollector, mapService.load(10342).creature(taxCollector.id()));

        assertNull(service.get(orphan.id()));
        assertFalse(container.get(TaxCollectorRepository.class).has(orphan));
        assertNull(service.get(otherServer.id()));
    }

    @Test
    void mapLoadedShouldAddTaxCollector() {
        createGuild();
        GameTaxCollector taxCollector = service.hire(player);
        ExplorationMap map = player.map();

        taxCollector.leave();
        assertFalse(map.has(taxCollector.id()));

        container.get(ListenerAggregate.class).dispatch(new MapLoaded(map));

        assertSame(taxCollector, map.creature(taxCollector.id()));
    }

    @Test
    void guildDeletedEvent() {
        GameGuild guild = createGuild();
        GameTaxCollector taxCollector = service.hire(player);

        container.get(ListenerAggregate.class).dispatch(new GuildDeleted(guild));

        assertNull(service.get(taxCollector.taxCollectorId()));
    }

    @Test
    void hireAfterRemoveShouldWaitRestDelay() {
        GameGuild guild = createGuild();
        service.remove(guild.member(player.id()), service.hire(player));

        TaxCollectorRestingException e = assertThrows(TaxCollectorRestingException.class, () -> service.hire(player));

        assertTrue(e.remaining().compareTo(Duration.ofMinutes(9)) > 0);
        assertTrue(e.remaining().compareTo(Duration.ofMinutes(10)) <= 0);
        assertEquals(10, e.remainingMinutes());
        assertNull(service.byMap(10340));
    }

    @Test
    void restDelayShouldApplyOnTheWholeSubArea() throws Exception {
        GameGuild guild = createGuild();
        service.remove(guild.member(player.id()), service.hire(player));

        player.changeMap(mapService.load(10342), 123);

        assertThrows(TaxCollectorRestingException.class, () -> service.hire(player));
        assertTrue(service.remainingRestTime(guild, mapService.load(10342)).compareTo(Duration.ZERO) > 0);
        assertEquals(Duration.ZERO, service.remainingRestTime(guild, mapService.load(10300)));
    }

    @Test
    void restDelayShouldNotApplyOnOtherGuilds() throws Exception {
        GameGuild guild = createGuild();
        service.remove(guild.member(player.id()), service.hire(player));

        ExplorationPlayer other = makeOtherExplorationPlayer();
        GameGuild otherGuild = guildService.create(other.player(), "Other Guild", new GuildEmblem(5, 6, 7, 8));
        other.changeMap(mapService.load(10340), 150);
        other.inventory().addKamas(5000);

        assertEquals(Duration.ZERO, service.remainingRestTime(otherGuild, mapService.load(10340)));
        assertSame(otherGuild, service.hire(other).guild());
    }

    @Test
    void alreadyOnMapShouldBeCheckedBeforeRestDelay() throws Exception {
        GameGuild guild = createGuild();
        service.remove(guild.member(player.id()), service.hire(player));

        ExplorationPlayer other = makeOtherExplorationPlayer();
        guildService.create(other.player(), "Other Guild", new GuildEmblem(5, 6, 7, 8));
        other.changeMap(mapService.load(10340), 150);
        other.inventory().addKamas(5000);
        service.hire(other);

        assertGuildError(GuildException.Reason.TAX_COLLECTOR_ALREADY_ON_MAP, () -> service.hire(player));
    }

    @Test
    void restDelayDisabled() {
        setConfigValue("guild.taxCollector.restDelay", "0");

        GameGuild guild = createGuild();
        service.remove(guild.member(player.id()), service.hire(player));

        assertEquals(Duration.ZERO, service.remainingRestTime(guild, player.map()));
        assertSame(guild, service.hire(player).guild());
    }

    @Test
    void restDelayShouldNotBeStartedWhenGuildIsDeleted() {
        GameGuild guild = createGuild();
        service.hire(player);

        guild.leave(guild.member(player.id()));

        assertEquals(Duration.ZERO, service.remainingRestTime(guild, player.map()));
    }

    @Test
    void collect() throws Exception {
        dataSet.pushItemTemplates();
        createGuild();
        GameTaxCollector taxCollector = service.hire(player);
        ItemService itemService = container.get(ItemService.class);

        Map<Item, Integer> items = new HashMap<>();
        items.put(itemService.create(284), 3);
        items.put(itemService.create(40, true), 1);

        service.collect(taxCollector, 150, 20, items);

        assertEquals(150, taxCollector.experience());
        assertEquals(20, taxCollector.kamas());
        assertEquals(2, taxCollector.items().size());
        assertEquals(3 + 20, taxCollector.weight());

        // Stack with existing items
        service.collect(taxCollector, 50, 5, Collections.singletonMap(itemService.create(284), 2));

        assertEquals(200, taxCollector.experience());
        assertEquals(25, taxCollector.kamas());
        assertEquals(2, taxCollector.items().size());
        assertEquals(5, taxCollector.entry(itemService.create(284)).quantity());

        TaxCollector saved = container.get(TaxCollectorRepository.class).get(new TaxCollector(taxCollector.taxCollectorId()));
        assertEquals(200, saved.experience());
        assertEquals(25, saved.kamas());
        assertEquals(2, container.get(TaxCollectorItemRepository.class).byTaxCollector(saved).size());
        assertEquals(5, container.get(TaxCollectorItemRepository.class).byTaxCollector(saved).stream().filter(item -> item.itemTemplateId() == 284).findFirst().get().quantity());
    }

    @Test
    void collectOnRemovedTaxCollectorShouldBeIgnored() {
        GameGuild guild = createGuild();
        GameTaxCollector taxCollector = service.hire(player);
        service.remove(guild.member(player.id()), taxCollector);

        service.collect(taxCollector, 150, 20, Collections.emptyMap());

        assertEquals(0, taxCollector.experience());
    }

    @Test
    void removeShouldDeleteItems() throws Exception {
        dataSet.pushItemTemplates();
        GameGuild guild = createGuild();
        GameTaxCollector taxCollector = service.hire(player);
        service.collect(taxCollector, 0, 0, Collections.singletonMap(container.get(ItemService.class).create(284), 2));

        service.remove(guild.member(player.id()), taxCollector);

        assertTrue(container.get(TaxCollectorItemRepository.class).byTaxCollector(new TaxCollector(taxCollector.taxCollectorId())).isEmpty());
    }

    @Test
    void initShouldLoadItems() throws Exception {
        dataSet.pushItemTemplates();
        int serverId = container.get(GameConfiguration.class).id();
        GameGuild guild = createGuild();
        TaxCollector entity = dataSet.push(new TaxCollector(-1, serverId, guild.id(), new Position(10342, 200), Direction.EAST, 3, 4, player.id(), Instant.now(), 1200, 30));
        dataSet.push(new TaxCollectorItem(entity.id(), 2, 284, Collections.emptyList(), 7));

        service.init(container.get(Logger.class));

        GameTaxCollector taxCollector = service.get(entity.id());

        assertEquals(1200, taxCollector.experience());
        assertEquals(30, taxCollector.kamas());
        assertEquals(1, taxCollector.items().size());
        assertEquals(284, taxCollector.items().get(0).item().template().id());
        assertEquals(7, taxCollector.items().get(0).quantity());
        assertEquals(2, taxCollector.items().get(0).id());
        assertEquals(Collections.singletonList(taxCollector), new ArrayList<>(service.all()));
    }

    @Test
    void finishHarvest() {
        GameGuild guild = createGuild();
        GameTaxCollector taxCollector = service.hire(player);
        service.collect(taxCollector, 300, 0, Collections.emptyMap());
        long guildXp = guild.experience();

        service.startHarvest(guild.member(player.id()), taxCollector);

        assertTrue(taxCollector.harvested());
        assertGuildError(GuildException.Reason.TAX_COLLECTOR_BUSY, () -> service.startHarvest(guild.member(player.id()), taxCollector));

        assertEquals(300, service.finishHarvest(taxCollector));
        assertEquals(guildXp + 300, guild.experience());
        assertNull(service.get(taxCollector.taxCollectorId()));
        assertThrows(TaxCollectorRestingException.class, () -> service.hire(player));

        assertEquals(-1, service.finishHarvest(taxCollector));
        assertEquals(guildXp + 300, guild.experience());
    }

    @Test
    void hireCost() {
        GameGuild guild = createGuild();
        assertEquals(1010, TaxCollectorService.hireCost(guild));

        guild.addExperience(15000);
        assertEquals(1040, TaxCollectorService.hireCost(guild));
    }

    @Test
    void startAndStopAttack() {
        createGuild();
        GameTaxCollector taxCollector = service.hire(player);
        TaxCollectorAttack attack = new TaxCollectorAttack(taxCollector, Instant.now(), Duration.ofSeconds(45), 7);

        service.startAttack(taxCollector, attack);

        assertSame(attack, taxCollector.attack());
        assertNull(taxCollector.map());
        assertFalse(player.map().creatures().contains(taxCollector));
        assertGuildError(GuildException.Reason.TAX_COLLECTOR_BUSY, () -> service.startAttack(taxCollector, attack));

        service.stopAttack(taxCollector);

        assertNull(taxCollector.attack());
        assertSame(player.map(), taxCollector.map());
        assertTrue(player.map().creatures().contains(taxCollector));
    }

    @Test
    void startAttackOnHarvestedTaxCollector() {
        GameGuild guild = createGuild();
        GameTaxCollector taxCollector = service.hire(player);

        service.startHarvest(guild.member(player.id()), taxCollector);

        assertGuildError(GuildException.Reason.TAX_COLLECTOR_BUSY, () -> service.startAttack(taxCollector, new TaxCollectorAttack(taxCollector, Instant.now(), Duration.ofSeconds(45), 7)));
        assertNull(taxCollector.attack());
    }

    @Test
    void defeat() throws Exception {
        dataSet.pushItemTemplates();
        GameGuild guild = createGuild();
        GameTaxCollector taxCollector = service.hire(player);
        Item item = container.get(ItemService.class).create(284);

        service.collect(taxCollector, 150, 200, Collections.singletonMap(item, 5));
        service.startAttack(taxCollector, new TaxCollectorAttack(taxCollector, Instant.now(), Duration.ofSeconds(45), 7));

        TaxCollectorLoot loot = service.defeat(taxCollector);

        assertEquals(150, loot.experience());
        assertEquals(200, loot.kamas());
        assertEquals(5, loot.items().get(taxCollector.items().get(0).item()));
        assertNull(service.get(taxCollector.taxCollectorId()));
        assertNull(service.byMap(10340));
        assertFalse(container.get(TaxCollectorRepository.class).has(new TaxCollector(taxCollector.taxCollectorId())));
        assertTrue(container.get(TaxCollectorItemRepository.class).byTaxCollector(new TaxCollector(taxCollector.taxCollectorId())).isEmpty());
        assertTrue(service.remainingRestTime(guild, player.map()).toMillis() > 0);

        TaxCollectorLoot empty = service.defeat(taxCollector);
        assertEquals(0, empty.kamas());
        assertTrue(empty.items().isEmpty());
    }

    @Test
    void stopAttackOnRemovedTaxCollector() {
        createGuild();
        GameTaxCollector taxCollector = service.hire(player);

        service.startAttack(taxCollector, new TaxCollectorAttack(taxCollector, Instant.now(), Duration.ofSeconds(45), 7));
        service.defeat(taxCollector);
        service.stopAttack(taxCollector);

        assertNull(taxCollector.attack());
        assertNull(taxCollector.map());
    }
}
