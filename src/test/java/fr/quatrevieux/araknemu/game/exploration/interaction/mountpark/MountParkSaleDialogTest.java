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

package fr.quatrevieux.araknemu.game.exploration.interaction.mountpark;

import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.living.entity.account.BankItem;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.PropertyError;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MountParkSaleDialogTest extends GameBaseCase {
    private MountParkService service;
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
            .use(Guild.class)
            .use(GuildMember.class)
            .use(Account.class)
            .use(AccountBank.class)
            .use(BankItem.class)
        ;

        player = explorationPlayer();

        GuildService guildService = container.get(GuildService.class);
        guildService.init(container.get(Logger.class));
        guild = guildService.create(player.player(), "My Guild", new GuildEmblem(1, 20, 37, 1234));
        guild.addExperience(100_000_000_000L);

        service = container.get(MountParkService.class);
    }

    private MountParkSaleDialog start() {
        service.init(container.get(Logger.class));

        MountParkSaleDialog dialog = new MountParkSaleDialog(player, service.get(10300), service);
        player.interactions().start(dialog);
        requestStack.clear();

        return dialog;
    }

    @Test
    void startForSale() {
        service.init(container.get(Logger.class));
        requestStack.clear();

        MountParkSaleDialog dialog = new MountParkSaleDialog(player, service.get(10300), service);
        player.interactions().start(dialog);

        requestStack.assertLast("RD5000|5000");
        assertSame(service.get(10300), dialog.park());
    }

    @Test
    void startNotForSale() {
        dataSet.push(new MountParkOwner(10300, configuration.id(), guild.id(), 1, 0));
        service.init(container.get(Logger.class));
        requestStack.clear();

        player.interactions().start(new MountParkSaleDialog(player, service.get(10300), service));

        requestStack.assertLast("RD0|5000");
    }

    @Test
    void stop() {
        MountParkSaleDialog dialog = start();

        dialog.stop();

        requestStack.assertLast("Rv");
    }

    @Test
    void buySuccess() {
        MountParkSaleDialog dialog = start();

        dialog.buy(5000);

        assertTrue(service.get(10300).ownedBy(guild.id()));
        assertFalse(player.interactions().interacting());
        assertTrue(requestStack.channel.getMessages().stream().anyMatch(packet -> packet.toString().equals("Rv")));
    }

    @Test
    void buyError() {
        MountParkSaleDialog dialog = start();

        dialog.buy(4000);

        assertNull(service.get(10300).owner());
        assertFalse(player.interactions().interacting());
        requestStack.assertAll("Rv", PropertyError.mountParkNotForSale());
    }

    @Test
    void sellSuccess() {
        dataSet.push(new MountParkOwner(10300, configuration.id(), guild.id(), 1, 0));
        MountParkSaleDialog dialog = start();

        dialog.sell(9000);

        assertEquals(9000, service.get(10300).price());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void sellError() {
        MountParkSaleDialog dialog = start();

        dialog.sell(9000);

        assertNull(service.get(10300).owner());
        requestStack.assertAll("Rv", PropertyError.cantSellNotOwnedMountPark());
    }

    @Test
    void purchaseError() {
        assertSame(PropertyError.cantBuyPublicMountPark(), MountParkSaleDialog.purchaseError(MountParkService.PurchaseResult.PUBLIC));
        assertSame(Error.notInGuild(), MountParkSaleDialog.purchaseError(MountParkService.PurchaseResult.NO_GUILD));
        assertSame(PropertyError.onlyGuildLeaderCanBuyMountPark(), MountParkSaleDialog.purchaseError(MountParkService.PurchaseResult.NOT_LEADER));
        assertSame(PropertyError.mountParkNotForSale(), MountParkSaleDialog.purchaseError(MountParkService.PurchaseResult.NOT_FOR_SALE));
        assertSame(PropertyError.cantBuyMoreMountParks(), MountParkSaleDialog.purchaseError(MountParkService.PurchaseResult.LIMIT_REACHED));
        assertSame(PropertyError.cantBuyMoreMountParks(), MountParkSaleDialog.purchaseError(MountParkService.PurchaseResult.GUILD_TOO_YOUNG));
        assertSame(Error.notEnoughKamas(), MountParkSaleDialog.purchaseError(MountParkService.PurchaseResult.NOT_ENOUGH_KAMAS));
        assertNull(MountParkSaleDialog.purchaseError(MountParkService.PurchaseResult.SUCCESS));
    }

    @Test
    void saleError() {
        assertSame(PropertyError.cantSellPublicMountPark(), MountParkSaleDialog.saleError(MountParkService.SaleResult.PUBLIC));
        assertSame(PropertyError.cantSellNotOwnedMountPark(), MountParkSaleDialog.saleError(MountParkService.SaleResult.NOT_OWNER));
        assertNull(MountParkSaleDialog.saleError(MountParkService.SaleResult.SUCCESS));
    }
}
