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

package fr.quatrevieux.araknemu.game.exploration.house;

import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.living.entity.account.BankItem;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.repository.account.HouseOwnerRepository;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.guild.event.GuildDeleted;
import fr.quatrevieux.araknemu.game.guild.event.GuildLeft;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.listener.player.house.UnshareHousesOnGuildLeft;
import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildHouses;
import fr.quatrevieux.araknemu.network.game.out.house.HouseGuildInfos;
import fr.quatrevieux.araknemu.network.game.out.house.HouseProperties;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuildHouseTest extends GameBaseCase {
    private HouseService service;
    private GuildHouseService guildHouses;
    private ExplorationPlayer player;
    private GameHouse house;
    private GameGuild guild;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushHouses()
            .use(HouseOwner.class)
            .use(Account.class)
            .use(AccountBank.class)
            .use(BankItem.class)
            .use(Guild.class)
            .use(GuildMember.class)
        ;

        setConfigValue("guild.house.minAge", "0");
        setConfigValue("guild.validMembers", "1");

        player = explorationPlayer();
        dataSet.push(new HouseOwner(67, configuration.id(), player.account().id(), 0, ""));

        container.get(GuildService.class).init(container.get(Logger.class));
        service = container.get(HouseService.class);
        service.init(container.get(Logger.class));
        guildHouses = container.get(GuildHouseService.class);
        house = service.get(67);
        requestStack.clear();
    }

    @Override
    @AfterEach
    public void tearDown() throws fr.quatrevieux.araknemu.core.dbal.repository.RepositoryException {
        removeConfigValue("game", "guild.house.minAge");
        removeConfigValue("game", "guild.validMembers");
        removeConfigValue("game", "economy.house.maxPerAccount");
        super.tearDown();
    }

    private void createGuild(long experience) {
        guild = container.get(GuildService.class).create(player.player(), "My Guild", new GuildEmblem(1, 20, 37, 1234));
        guild.addExperience(experience);
        requestStack.clear();
    }

    private void share(int rights) {
        createGuild(100_000_000_000L);
        assertTrue(guildHouses.share(house, player.player()));
        assertTrue(guildHouses.changeGuildRights(house, player.player(), rights));
        requestStack.clear();
    }

    @Test
    void shareWithoutGuild() {
        assertFalse(guildHouses.share(house, player.player()));
        requestStack.assertLast("Im1135;");
        assertEquals(0, house.guildId());
    }

    @Test
    void shareGuildLevelTooLow() {
        createGuild(0);

        assertFalse(guildHouses.share(house, player.player()));
        requestStack.assertAll("Im1151;", "hG67");
        assertEquals(0, house.guildId());
    }

    @Test
    void shareGuildTooYoung() {
        createGuild(100_000_000_000L);
        setConfigValue("guild.house.minAge", "P60D");

        assertFalse(guildHouses.oldEnough(guild));
        assertFalse(guildHouses.share(house, player.player()));
        requestStack.assertAll("Im1151;", "hG67");
    }

    @Test
    void shareGuildNotValid() {
        createGuild(100_000_000_000L);
        setConfigValue("guild.validMembers", "10");

        assertFalse(guildHouses.share(house, player.player()));
        requestStack.assertAll("Im1151;", "hG67");
    }

    @Test
    void shareNotOwner() {
        createGuild(100_000_000_000L);

        assertFalse(guildHouses.share(service.get(66), player.player()));
        requestStack.assertEmpty();
    }

    @Test
    void shareSuccess() {
        createGuild(100_000_000_000L);

        assertTrue(guildHouses.share(house, player.player()));
        requestStack.assertLast(new HouseGuildInfos(house, guild));
        requestStack.assertLast("hG67;My Guild;1,k,11,ya;0");

        assertEquals(guild.id(), house.guildId());
        assertTrue(house.sharedWith(player.player().guildMember()));
        assertEquals(guild.id(), container.get(HouseOwnerRepository.class).get(new HouseOwner(67, configuration.id(), 0, 0, "")).guildId());
        assertSame(guild, service.guild(house));
        assertEquals(1, service.byGuild(guild.id()).size());
    }

    @Test
    void changeGuildRights() {
        share(GuildHouseRight.ALL);

        assertTrue(guildHouses.changeGuildRights(house, player.player(), 1023));
        assertEquals(511, house.guildRights());
        assertEquals(511, container.get(HouseOwnerRepository.class).get(new HouseOwner(67, configuration.id(), 0, 0, "")).guildRights());
        requestStack.assertLast("hG67;My Guild;1,k,11,ya;511");

        assertTrue(house.hasGuildRight(GuildHouseRight.TELEPORT));
    }

    @Test
    void changeGuildRightsNotShared() {
        assertFalse(guildHouses.changeGuildRights(house, player.player(), 8));
        assertEquals(0, house.guildRights());
    }

    @Test
    void unshare() {
        share(GuildHouseRight.ALL);

        assertTrue(guildHouses.unshare(house, player.player()));
        requestStack.assertLast("hG67");
        assertEquals(0, house.guildId());
        assertEquals(0, house.guildRights());
        assertNull(service.guild(house));
    }

    @Test
    void guildHouses() {
        share(GuildHouseRight.TELEPORT);

        assertEquals(1, guildHouses.guildHouses(guild).size());
        assertEquals("gIH+67;bob;0,0;0;128", new GuildHouses(guildHouses.guildHouses(guild)).toString().replaceAll(";-?\\d+,-?\\d+;", ";0,0;"));
        assertEquals("gIH+67;bob;3,-5;104,105;128", new GuildHouses(java.util.Collections.singletonList(new GuildHouses.Entry(house, new fr.quatrevieux.araknemu.data.value.Geolocation(3, -5), java.util.Arrays.asList(104, 105)))).toString());
    }

    @Test
    void displayedGuild() {
        share(GuildHouseRight.DOORSIGN_GUILD);

        assertSame(guild, service.displayedGuild(house, player.player()));
        assertNull(service.displayedGuild(house, null));
        assertEquals("hP67|bob;0;My Guild;1,k,11,ya", new HouseProperties(house, guild).toString());

        assertTrue(guildHouses.changeGuildRights(house, player.player(), GuildHouseRight.DOORSIGN_OTHERS));
        assertNull(service.displayedGuild(house, player.player()));
        assertSame(guild, service.displayedGuild(house, null));
    }

    @Test
    void packetsSendGuildInformationToTheOwnerInsideItsHouse() {
        assertEquals(0, service.packets(house.entrance().map(), player.player()).size());

        createGuild(100_000_000_000L);

        assertEquals(1, service.packets(house.entrance().map(), player.player()).size());
        assertTrue(service.packets(house.entrance().map(), player.player()).iterator().next().toString().startsWith("gIG1|"));
        assertEquals(0, service.packets(house.entrance().map(), null).size());
        assertEquals(0, service.packets(service.get(66).entrance().map(), player.player()).size());
    }

    @Test
    void access() {
        share(GuildHouseRight.ALLOW_DOOR_GUILD | GuildHouseRight.FORBID_DOOR_OTHERS);

        assertTrue(house.freeAccess(404, player.player().guildMember(), GuildHouseRight.ALLOW_DOOR_GUILD));
        assertFalse(house.freeAccess(404, null, GuildHouseRight.ALLOW_DOOR_GUILD));
        assertTrue(house.freeAccess(player.account().id(), null, GuildHouseRight.ALLOW_CHESTS_GUILD));
        assertFalse(house.freeAccess(404, player.player().guildMember(), GuildHouseRight.ALLOW_CHESTS_GUILD));

        assertTrue(house.forbidden(404, null, GuildHouseRight.FORBID_DOOR_OTHERS));
        assertFalse(house.forbidden(404, player.player().guildMember(), GuildHouseRight.FORBID_DOOR_OTHERS));
        assertFalse(house.forbidden(player.account().id(), null, GuildHouseRight.FORBID_DOOR_OTHERS));
        assertFalse(house.forbidden(404, null, GuildHouseRight.FORBID_CHESTS_OTHERS));
    }

    @Test
    void teleportToGuildHouse() throws Exception {
        assertFalse(guildHouses.teleportToGuildHouse(player, 67));
        requestStack.assertLast("Im1135;");

        share(0);
        assertFalse(guildHouses.teleportToGuildHouse(player, 67));
        requestStack.assertLast("Im1136;");

        assertTrue(guildHouses.changeGuildRights(house, player.player(), GuildHouseRight.TELEPORT));
        assertFalse(guildHouses.teleportToGuildHouse(player, 67));
        requestStack.assertLast("Im1137;");

        dataSet.pushItemTemplate(new ItemTemplate(GuildHouseService.GUILD_HEARTH_POTION, 12, "Potion de Foyer de Guilde", 5, new ArrayList<>(), 1, "", 0, "", 100));
        player.inventory().add(container.get(ItemService.class).create(GuildHouseService.GUILD_HEARTH_POTION), 2, -1);

        assertTrue(guildHouses.teleportToGuildHouse(player, 67));
        assertEquals(house.entrance().map(), player.position().map());
        assertEquals(1, player.inventory().stream().filter(entry -> entry.templateId() == GuildHouseService.GUILD_HEARTH_POTION).findFirst().get().quantity());

        assertFalse(guildHouses.teleportToGuildHouse(player, 404));

        // Already inside the house
        assertFalse(guildHouses.teleportToGuildHouse(player, 67));
        assertEquals(1, player.inventory().stream().filter(entry -> entry.templateId() == GuildHouseService.GUILD_HEARTH_POTION).findFirst().get().quantity());
    }

    @Test
    void guildRestPlace() {
        assertFalse(service.guildRestPlace(player.player(), house.entrance().map()));

        share(GuildHouseRight.RESPAWN);
        assertTrue(service.guildRestPlace(player.player(), house.entrance().map()));
        assertFalse(service.guildRestPlace(player.player(), 404));

        assertTrue(guildHouses.changeGuildRights(house, player.player(), 0));
        assertFalse(service.guildRestPlace(player.player(), house.entrance().map()));
    }

    @Test
    void unshareOnGuildDeleted() {
        share(GuildHouseRight.ALL);

        container.get(Dispatcher.class).dispatch(new GuildDeleted(guild));
        assertEquals(0, house.guildId());
    }

    @Test
    void unshareOnGuildLeft() {
        share(GuildHouseRight.ALL);

        new UnshareHousesOnGuildLeft(player.player(), guildHouses).on(new GuildLeft(guild, player.player().guildMember(), player.player().name()));
        assertEquals(0, house.guildId());
    }

    @Test
    void maxHousesPerAccount() throws Exception {
        player.inventory().addKamas(10_000_000);

        assertEquals(1, service.maxHousesPerAccount());
        assertEquals(HouseService.PurchaseResult.HOUSE_LIMIT_REACHED, service.buy(service.get(66), player.player(), service.get(66).price()));

        setConfigValue("economy.house.maxPerAccount", "2");
        assertEquals(2, service.maxHousesPerAccount());
        assertEquals(HouseService.PurchaseResult.SUCCESS, service.buy(service.get(66), player.player(), service.get(66).price()));
        assertEquals(2, service.allByAccount(player.account().id()).size());
    }
}
