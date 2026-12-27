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

package fr.quatrevieux.araknemu.game.exploration.mountpark;

import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.living.entity.account.BankItem;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountBankRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.MountParkOwnerRepository;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.data.world.entity.environment.MountPark;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.guild.event.GuildDeleted;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MountParkServiceTest extends GameBaseCase {
    private MountParkService service;
    private GuildService guildService;
    private ExplorationPlayer player;
    private GameGuild guild;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();
        setConfigValue("guild.mountPark.minAge", "0");

        dataSet
            .pushMountParks()
            .use(MountParkOwner.class)
            .use(Account.class)
            .use(Guild.class)
            .use(GuildMember.class)
            .use(AccountBank.class)
            .use(BankItem.class)
        ;

        player = explorationPlayer();

        guildService = container.get(GuildService.class);
        guildService.init(container.get(Logger.class));
        guild = guildService.create(player.player(), "My Guild", new GuildEmblem(1, 20, 37, 1234));
        guild.addExperience(100_000_000_000L);

        service = container.get(MountParkService.class);
        requestStack.clear();
    }

    @Test
    void parkCells() {
        service.init(container.get(Logger.class));

        assertEquals(new HashSet<>(Arrays.asList(250, 251)), service.parkCells(10300));
        assertTrue(service.parkCells(10540).isEmpty());
        assertTrue(service.parkCells(404).isEmpty());
    }

    @Test
    void name() {
        assertEquals("mount_park", service.name());
    }

    @Test
    void init() {
        service.init(container.get(Logger.class));

        GameMountPark park = service.get(10300);

        assertEquals(10300, park.mapId());
        assertNull(park.owner());
        assertNull(park.guild());
        assertEquals(5000, park.price());
        assertTrue(service.get(10540).isPublic());
        assertNull(service.get(404));
    }

    @Test
    void initWithOwners() {
        dataSet.push(new MountParkOwner(10300, configuration.id(), guild.id(), 1, 7000));
        dataSet.push(new MountParkOwner(10540, configuration.id(), 404, 1, 0));

        service.init(container.get(Logger.class));

        assertSame(guild, service.get(10300).guild());
        assertTrue(service.get(10300).ownedBy(guild.id()));
        assertEquals(7000, service.get(10300).price());

        // Unknown guild : the owner is removed
        assertNull(service.get(10540).owner());
        assertFalse(container.get(MountParkOwnerRepository.class).has(new MountParkOwner(10540, configuration.id(), 0, 0, 0)));
    }

    @Test
    void countAndMaxParks() {
        dataSet.push(new MountParkOwner(10300, configuration.id(), guild.id(), 1, 0));
        service.init(container.get(Logger.class));

        assertEquals(1, service.countByGuild(guild));
        assertEquals(20, MountParkService.maxParks(guild));
    }

    @Test
    void byGuild() throws Exception {
        dataSet.push(new MountParkOwner(10300, configuration.id(), guild.id(), 1, 0));
        service.init(container.get(Logger.class));

        assertEquals(1, service.byGuild(guild).size());
        assertSame(service.get(10300), service.byGuild(guild).iterator().next());

        GamePlayer other = makeSimpleGamePlayer(10);
        GameGuild otherGuild = guildService.create(other, "Other Guild", new GuildEmblem(1, 2, 3, 4));

        assertTrue(service.byGuild(otherGuild).isEmpty());
    }

    @Test
    void teleportToGuildPark() throws Exception {
        dataSet.pushItemTemplate(new ItemTemplate(MountParkService.GUILD_PARK_POTION, 12, "Potion d'enclos de Guilde", 1, new ArrayList<>(), 2, "", 0, "", 100));
        service.init(container.get(Logger.class));

        // Not owned by the guild
        assertFalse(service.teleportToGuildPark(player, 10300));
        assertFalse(service.teleportToGuildPark(player, 404));
        requestStack.assertLast("Im1100;");

        dataSet.push(new MountParkOwner(10340, configuration.id(), guild.id(), 1, 0));
        dataSet.pushMountPark(new MountPark(10340, 5, 10, 5000, 250, new int[] {250, 251}));
        service.init(container.get(Logger.class));

        assertFalse(service.teleportToGuildPark(player, 10340));
        requestStack.assertLast("Im1159;");

        InventoryEntry potion = player.inventory().add(container.get(ItemService.class).create(MountParkService.GUILD_PARK_POTION), 2);

        assertTrue(service.teleportToGuildPark(player, 10340));
        assertEquals(10340, player.position().map());
        assertEquals(250, player.position().cell());
        assertEquals(1, potion.quantity());

        // Already on the map
        assertFalse(service.teleportToGuildPark(player, 10340));
        assertEquals(1, potion.quantity());
    }

    @Test
    void teleportToGuildParkWithoutGuild() throws Exception {
        service.init(container.get(Logger.class));

        assertFalse(service.teleportToGuildPark(new ExplorationPlayer(makeOtherPlayer()), 10300));
    }

    @Test
    void checkPurchase() throws Exception {
        service.init(container.get(Logger.class));

        assertEquals(MountParkService.PurchaseResult.SUCCESS, service.checkPurchase(service.get(10300), player.player()));
        assertEquals(MountParkService.PurchaseResult.PUBLIC, service.checkPurchase(service.get(10540), player.player()));
        assertEquals(MountParkService.PurchaseResult.NO_GUILD, service.checkPurchase(service.get(10300), makeOtherPlayer()));

        GamePlayer member = makeSimpleGamePlayer(10);
        guild.join(member);

        assertEquals(MountParkService.PurchaseResult.NOT_LEADER, service.checkPurchase(service.get(10300), member));
    }

    @Test
    void checkPurchaseLimitReached() throws Exception {
        GamePlayer other = makeSimpleGamePlayer(10);
        guildService.create(other, "Other Guild", new GuildEmblem(1, 2, 3, 4));
        service.init(container.get(Logger.class));

        assertEquals(MountParkService.PurchaseResult.LIMIT_REACHED, service.checkPurchase(service.get(10300), other));
    }

    @Test
    void checkPurchaseGuildTooYoung() {
        service.init(container.get(Logger.class));
        setConfigValue("guild.mountPark.minAge", "P60D");

        assertEquals(MountParkService.PurchaseResult.GUILD_TOO_YOUNG, service.checkPurchase(service.get(10300), player.player()));
        assertEquals(MountParkService.PurchaseResult.GUILD_TOO_YOUNG, service.buy(service.get(10300), player.player(), 5000));
        assertEquals(15225, player.player().inventory().kamas());
        assertNull(service.get(10300).owner());
    }

    @Test
    void oldEnough() {
        GameGuild young = new GameGuild(new Guild(5, 1, "Young", new GuildEmblem(1, 2, 3, 4), 10, 0, 0, 1000, 100, 100, 1, new HashMap<>(), Instant.now().minus(Duration.ofDays(59))), guildService);
        GameGuild old = new GameGuild(new Guild(6, 1, "Old", new GuildEmblem(1, 2, 3, 4), 10, 0, 0, 1000, 100, 100, 1, new HashMap<>(), Instant.now().minus(Duration.ofDays(61))), guildService);

        assertTrue(service.oldEnough(young));
        assertTrue(service.oldEnough(old));

        setConfigValue("guild.mountPark.minAge", "P60D");
        assertFalse(service.oldEnough(young));
        assertTrue(service.oldEnough(old));
        assertFalse(service.oldEnough(guild));

        removeConfigValue("game", "guild.mountPark.minAge");
        assertFalse(service.oldEnough(young));
        assertTrue(service.oldEnough(old));
    }

    @Test
    void checkPurchaseAlreadyOwned() {
        dataSet.push(new MountParkOwner(10300, configuration.id(), guild.id(), 1, 7000));
        service.init(container.get(Logger.class));

        assertEquals(MountParkService.PurchaseResult.NOT_FOR_SALE, service.checkPurchase(service.get(10300), player.player()));
    }

    @Test
    void buy() {
        service.init(container.get(Logger.class));
        GameMountPark park = service.get(10300);

        assertEquals(MountParkService.PurchaseResult.SUCCESS, service.buy(park, player.player(), 5000));

        assertEquals(10225, player.inventory().kamas());
        assertTrue(park.ownedBy(guild.id()));
        assertSame(guild, park.guild());
        assertFalse(park.forSale());

        MountParkOwner saved = container.get(MountParkOwnerRepository.class).get(new MountParkOwner(10300, configuration.id(), 0, 0, 0));
        assertEquals(guild.id(), saved.guildId());
        assertEquals(1, saved.accountId());
        assertEquals(0, saved.salePrice());

        requestStack.assertLast("Rp" + guild.id() + ";0;5;10;My Guild;1,k,11,ya");
    }

    @Test
    void buyFromOtherGuildShouldCreditTheSellerBank() throws Exception {
        GamePlayer other = makeSimpleGamePlayer(10);
        GameGuild otherGuild = guildService.create(other, "Other Guild", new GuildEmblem(1, 2, 3, 4));
        dataSet.push(new Account(-1, "toto", "", "bob"));
        Account seller = dataSet.push(new Account(-1, "seller", "", "Seller"));

        dataSet.push(new MountParkOwner(10300, configuration.id(), otherGuild.id(), seller.id(), 7000));
        service.init(container.get(Logger.class));

        assertEquals(MountParkService.PurchaseResult.SUCCESS, service.buy(service.get(10300), player.player(), 7000));

        assertEquals(8225, player.inventory().kamas());
        assertTrue(service.get(10300).ownedBy(guild.id()));
        assertEquals(7000, container.get(AccountBankRepository.class).get(new AccountBank(seller.id(), configuration.id(), 0)).kamas());
    }

    @Test
    void buyErrors() {
        service.init(container.get(Logger.class));

        assertEquals(MountParkService.PurchaseResult.PUBLIC, service.buy(service.get(10540), player.player(), 0));
        assertEquals(MountParkService.PurchaseResult.NOT_FOR_SALE, service.buy(service.get(10300), player.player(), 4000));

        player.inventory().removeKamas(15000);

        assertEquals(MountParkService.PurchaseResult.NOT_ENOUGH_KAMAS, service.buy(service.get(10300), player.player(), 5000));
        assertNull(service.get(10300).owner());
        assertEquals(225, player.inventory().kamas());
    }

    @Test
    void sell() {
        dataSet.push(new MountParkOwner(10300, configuration.id(), guild.id(), 42, 0));
        service.init(container.get(Logger.class));
        GameMountPark park = service.get(10300);

        assertEquals(MountParkService.SaleResult.SUCCESS, service.checkSale(park, player.player()));
        assertEquals(MountParkService.SaleResult.SUCCESS, service.sell(park, player.player(), 9000));

        assertEquals(9000, park.price());

        MountParkOwner saved = container.get(MountParkOwnerRepository.class).get(new MountParkOwner(10300, configuration.id(), 0, 0, 0));
        assertEquals(9000, saved.salePrice());
        assertEquals(1, saved.accountId());

        requestStack.assertLast("Rp" + guild.id() + ";9000;5;10;My Guild;1,k,11,ya");
    }

    @Test
    void sellErrors() throws Exception {
        service.init(container.get(Logger.class));

        assertEquals(MountParkService.SaleResult.PUBLIC, service.sell(service.get(10540), player.player(), 9000));
        assertEquals(MountParkService.SaleResult.NOT_OWNER, service.sell(service.get(10300), player.player(), 9000));
        assertEquals(MountParkService.SaleResult.NOT_OWNER, service.checkSale(service.get(10300), makeOtherPlayer()));
        assertNull(service.get(10300).owner());
    }

    @Test
    void sellNotLeader() throws Exception {
        dataSet.push(new MountParkOwner(10300, configuration.id(), guild.id(), 1, 0));
        service.init(container.get(Logger.class));

        GamePlayer member = makeSimpleGamePlayer(10);
        guild.join(member);

        assertEquals(MountParkService.SaleResult.NOT_OWNER, service.sell(service.get(10300), member, 9000));
        assertEquals(0, service.get(10300).price());
    }

    @Test
    void packet() {
        service.init(container.get(Logger.class));

        assertEquals("Rp0;5000;5;10;;", service.packet(10300).toString());
        assertEquals("Rp-1;0;500;10;;", service.packet(10540).toString());
        assertNull(service.packet(404));
    }

    @Test
    void guildDeletedShouldRemoveOwner() {
        dataSet.push(new MountParkOwner(10300, configuration.id(), guild.id(), 1, 0));
        service.init(container.get(Logger.class));

        container.get(ListenerAggregate.class).dispatch(new GuildDeleted(guild));

        assertNull(service.get(10300).owner());
        assertNull(service.get(10300).guild());
        assertFalse(container.get(MountParkOwnerRepository.class).has(new MountParkOwner(10300, configuration.id(), 0, 0, 0)));
        requestStack.assertLast("Rp0;5000;5;10;;");
    }
}
