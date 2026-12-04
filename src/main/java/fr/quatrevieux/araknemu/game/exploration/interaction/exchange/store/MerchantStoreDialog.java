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

package fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.BuyInteraction;
import fr.quatrevieux.araknemu.game.exploration.merchant.GameMerchant;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.world.util.Sender;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.ItemBought;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.PlayerStoreList;
import org.checkerframework.checker.index.qual.Positive;

/**
 * Dialog for buying items to a player in merchant mode
 */
public final class MerchantStoreDialog implements BuyInteraction, Sender {
    private final ExplorationPlayer buyer;
    private final GameMerchant merchant;

    public MerchantStoreDialog(ExplorationPlayer buyer, GameMerchant merchant) {
        this.buyer = buyer;
        this.merchant = merchant;
    }

    @Override
    public Interaction start() {
        merchant.addCustomer(this);

        buyer.send(new ExchangeCreated(ExchangeType.PLAYER_STORE_BUY, merchant));
        buyer.send(new PlayerStoreList(merchant.store().entries()));

        return this;
    }

    @Override
    public void stop() {
        leave();
    }

    @Override
    public void leave() {
        merchant.removeCustomer(this);

        if (buyer.interactions().interacting()) {
            buyer.interactions().remove();
        }

        buyer.send(ExchangeLeaved.accepted());
    }

    @Override
    public void buy(int itemId, @Positive int quantity) {
        try {
            merchant.buy(buyer, itemId, quantity);
            buyer.send(ItemBought.success());
        } catch (IllegalArgumentException | InventoryException e) {
            buyer.send(ItemBought.failed());
        }
    }

    @Override
    public void send(Object packet) {
        buyer.send(packet);
    }

    /**
     * The merchant
     */
    public GameMerchant merchant() {
        return merchant;
    }
}
