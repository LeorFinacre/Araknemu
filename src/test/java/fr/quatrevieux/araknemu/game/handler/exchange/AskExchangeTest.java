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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.handler.exchange;

import fr.quatrevieux.araknemu.game.job.craft.CraftPublicModeService;
import fr.quatrevieux.araknemu.core.network.exception.CloseImmediately;
import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.marketplace.MarketplaceSellDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.marketplace.MarketplaceBuyDialog;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeFactory;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.npc.StoreDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.player.InitiatorExchangeRequestDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.player.TargetExchangeRequestDialog;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;
import fr.quatrevieux.araknemu.game.exploration.npc.NpcService;
import fr.quatrevieux.araknemu.network.game.in.exchange.ExchangeRequest;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeRequested;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AskExchangeTest extends GameBaseCase {
    private ExplorationPlayer player;
    private ExplorationPlayer other;

    private AskExchange handler;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        other = makeOtherExplorationPlayer();

        other.changeMap(player.map(), 123);

        handler = new AskExchange(container.get(ExchangeFactory.class), container.get(PlayerStoreService.class), container.get(CraftPublicModeService.class), container.get(fr.quatrevieux.araknemu.game.mount.MountService.class));
    }

    @Test
    void success() throws Exception {
        handler.handle(session, new ExchangeRequest(ExchangeType.PLAYER_EXCHANGE, other.id(), null));

        requestStack.assertLast(new ExchangeRequested(player, other, ExchangeType.PLAYER_EXCHANGE));

        assertInstanceOf(InitiatorExchangeRequestDialog.class, player.interactions().get(Interaction.class));
        assertInstanceOf(TargetExchangeRequestDialog.class, other.interactions().get(Interaction.class));
    }

    @Test
    void secureCraftRequest() throws Exception {
        // The other player is not a crafter
        assertThrows(ErrorPacket.class, () -> handler.handle(session, new ExchangeRequest(ExchangeType.MULTI_CRAFT_CUSTOMER, other.id(), 101)));
        assertFalse(player.interactions().busy());

        // Not a player
        assertThrows(ErrorPacket.class, () -> handler.handle(session, new ExchangeRequest(ExchangeType.MULTI_CRAFT_CUSTOMER, -404, 101)));
        assertThrows(ErrorPacket.class, () -> handler.handle(session, new ExchangeRequest(ExchangeType.MULTI_CRAFT_CRAFTER, null, 101)));
    }

    @Test
    void notOnMap() throws ErrorPacket {
        player.leave();
        assertThrows(ErrorPacket.class, () -> handler.handle(session, new ExchangeRequest(ExchangeType.PLAYER_EXCHANGE, other.id(), null)));

        assertFalse(player.interactions().busy());
        assertFalse(other.interactions().busy());
    }

    @Test
    void switchBetweenMarketplaceWindows() throws Exception {
        dataSet.pushNpcWithStore();
        dataSet.pushMarketplace(new Marketplace(10001, new int[] {48}, 2, 200, 20, 336));

        GameNpc npc = container.get(NpcService.class).get(10001);
        player.map().add(npc);

        handler.handle(session, new ExchangeRequest(ExchangeType.HDV_SELL, npc.id(), null));
        assertTrue(player.interactions().is(MarketplaceSellDialog.class));
        requestStack.assertOne(ExchangeCreated.withData(ExchangeType.HDV_SELL, "1,10,100;48;2;200;20;" + npc.id() + ";336"));

        requestStack.clear();
        handler.handle(session, new ExchangeRequest(ExchangeType.HDV_BUY, npc.id(), null));
        assertTrue(player.interactions().is(MarketplaceBuyDialog.class));
        requestStack.assertAll(
            ExchangeLeaved.accepted(),
            ExchangeCreated.withData(ExchangeType.HDV_BUY, "1,10,100;48;2;200;20;" + npc.id() + ";336")
        );
        requestStack.assertLast(ExchangeCreated.withData(ExchangeType.HDV_BUY, "1,10,100;48;2;200;20;" + npc.id() + ";336"));

        handler.handle(session, new ExchangeRequest(ExchangeType.HDV_SELL, npc.id(), null));
        assertTrue(player.interactions().is(MarketplaceSellDialog.class));
    }

    @Test
    void marketplaceWithDishonor() throws Exception {
        dataSet.pushNpcWithStore();
        dataSet.pushMarketplace(new Marketplace(10001, new int[] {48}, 2, 200, 20, 336));

        GameNpc npc = container.get(NpcService.class).get(10001);
        player.map().add(npc);
        player.player().properties().alignment().change(fr.quatrevieux.araknemu.data.constant.Alignment.BONTARIAN);
        player.player().properties().alignment().addDishonor(5);

        ErrorPacket error = assertThrows(ErrorPacket.class, () -> handler.handle(session, new ExchangeRequest(ExchangeType.HDV_SELL, npc.id(), null)));
        assertEquals(fr.quatrevieux.araknemu.network.game.out.info.Error.dishonored().toString(), error.packet().toString());
        assertThrows(ErrorPacket.class, () -> handler.handle(session, new ExchangeRequest(ExchangeType.HDV_BUY, npc.id(), null)));
        assertFalse(player.interactions().busy());

        // Below the sanction, the marketplace opens
        player.player().properties().alignment().removeDishonor(1);
        handler.handle(session, new ExchangeRequest(ExchangeType.HDV_BUY, npc.id(), null));
        assertTrue(player.interactions().is(MarketplaceBuyDialog.class));
    }

    @Test
    void successWithNpcStore() throws Exception {
        dataSet.pushNpcWithStore();

        GameNpc npc = container.get(NpcService.class).get(10001);
        player.map().add(npc);

        handler.handle(session, new ExchangeRequest(ExchangeType.NPC_STORE, npc.id(), null));

        requestStack.assertOne(new ExchangeCreated(ExchangeType.NPC_STORE, npc));
        assertInstanceOf(StoreDialog.class, player.interactions().get(Interaction.class));
    }

    @Test
    void invalidTarget() {
        assertThrows(ErrorPacket.class, () -> handler.handle(session, new ExchangeRequest(ExchangeType.PLAYER_EXCHANGE, -8, null)));
    }

    @Test
    void invalidType() {
        assertThrows(ErrorPacket.class, () -> handler.handle(session, new ExchangeRequest(ExchangeType.BANK, other.id(), null)));
    }

    @Test
    void notExploring() {
        session.setExploration(null);

        assertThrows(CloseImmediately.class, () -> handlePacket(new ExchangeRequest(ExchangeType.PLAYER_EXCHANGE, other.id(), null)));
    }

    @Test
    void functional() throws Exception {
        handlePacket(new ExchangeRequest(ExchangeType.PLAYER_EXCHANGE, other.id(), null));

        assertInstanceOf(InitiatorExchangeRequestDialog.class, player.interactions().get(Interaction.class));
        assertInstanceOf(TargetExchangeRequestDialog.class, other.interactions().get(Interaction.class));
    }

    @Test
    void organizeStore() throws Exception {
        handler.handle(session, new ExchangeRequest(ExchangeType.PLAYER_STORE_SELL, null, null));

        requestStack.assertOne(new ExchangeCreated(ExchangeType.PLAYER_STORE_SELL));
        assertInstanceOf(fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store.OrganizeStoreDialog.class, player.interactions().get(Interaction.class));
    }

    @Test
    void successWithMerchant() throws Exception {
        dataSet.pushItemTemplates();
        container.get(PlayerStoreService.class).load(other.id()).add(container.get(fr.quatrevieux.araknemu.game.item.ItemService.class).create(40), 2, 10);
        other.inventory().addKamas(100);
        container.get(fr.quatrevieux.araknemu.game.exploration.merchant.MerchantService.class).start(other);

        fr.quatrevieux.araknemu.game.exploration.merchant.GameMerchant merchant = container.get(fr.quatrevieux.araknemu.game.exploration.merchant.MerchantService.class).get(other.id());

        handler.handle(session, new ExchangeRequest(ExchangeType.PLAYER_STORE_BUY, merchant.id(), null));

        requestStack.assertOne(new ExchangeCreated(ExchangeType.PLAYER_STORE_BUY, merchant));
        assertInstanceOf(fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store.MerchantStoreDialog.class, player.interactions().get(Interaction.class));
    }
}
