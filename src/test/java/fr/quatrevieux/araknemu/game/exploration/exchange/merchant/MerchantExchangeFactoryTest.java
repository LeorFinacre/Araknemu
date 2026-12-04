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

package fr.quatrevieux.araknemu.game.exploration.exchange.merchant;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.DefaultExchangeFactory;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeFactory;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store.MerchantStoreDialog;
import fr.quatrevieux.araknemu.game.exploration.merchant.GameMerchant;
import fr.quatrevieux.araknemu.game.exploration.merchant.MerchantService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MerchantExchangeFactoryTest extends GameBaseCase {
    private ExplorationPlayer buyer;
    private GameMerchant merchant;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        buyer = explorationPlayer();

        ExplorationPlayer seller = makeOtherExplorationPlayer();
        seller.changeMap(buyer.map(), 250);
        seller.inventory().addKamas(1000);
        container.get(PlayerStoreService.class).load(seller.id()).add(container.get(ItemService.class).create(40), 5, 100);
        container.get(MerchantService.class).start(seller);
        merchant = container.get(MerchantService.class).get(seller.id());
    }

    @Test
    void create() {
        MerchantStoreDialog dialog = (MerchantStoreDialog) new MerchantExchangeFactory().create(ExchangeType.PLAYER_STORE_BUY, buyer, merchant);

        assertSame(merchant, dialog.merchant());
    }

    @Test
    void createUnsupportedType() {
        assertThrows(IllegalArgumentException.class, () -> new MerchantExchangeFactory().create(ExchangeType.PLAYER_EXCHANGE, buyer, merchant));
    }

    @Test
    void defaultFactoryShouldHandleMerchants() {
        assertInstanceOf(MerchantStoreDialog.class, container.get(ExchangeFactory.class).create(ExchangeType.PLAYER_STORE_BUY, buyer, merchant));
    }

    @Test
    void defaultFactoryWithoutMerchantFactory() {
        DefaultExchangeFactory factory = new DefaultExchangeFactory(
            (type, initiator, target) -> null,
            (type, initiator, target) -> null
        );

        assertThrows(IllegalArgumentException.class, () -> factory.create(ExchangeType.PLAYER_STORE_BUY, buyer, merchant));
    }
}
