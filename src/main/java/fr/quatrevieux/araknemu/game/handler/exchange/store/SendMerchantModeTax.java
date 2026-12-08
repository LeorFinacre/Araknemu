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

package fr.quatrevieux.araknemu.game.handler.exchange.store;

import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.merchant.MerchantModeException;
import fr.quatrevieux.araknemu.game.exploration.merchant.MerchantService;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.game.player.store.PlayerStore;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.exchange.store.AskMerchantMode;
import fr.quatrevieux.araknemu.network.game.out.exchange.store.MerchantModeTax;
import fr.quatrevieux.araknemu.network.game.out.info.Error;

/**
 * Send the tax to pay for the merchant mode, so the player can confirm it
 */
public final class SendMerchantModeTax extends AbstractExploringPacketHandler<AskMerchantMode> {
    private final MerchantService service;
    private final GameConfiguration.EconomyConfiguration configuration;

    public SendMerchantModeTax(MerchantService service, GameConfiguration.EconomyConfiguration configuration) {
        this.service = service;
        this.configuration = configuration;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, AskMerchantMode packet) {
        if (exploration.interactions().busy()) {
            session.send(Error.cantDoOnCurrentState());
            return;
        }

        try {
            final PlayerStore store = service.prepare(exploration);

            session.send(new MerchantModeTax(store.totalPrice(), configuration.merchantTaxRate(), service.tax(store)));
        } catch (MerchantModeException e) {
            session.send(MerchantModeErrors.packet(e, service));
        }
    }

    @Override
    public Class<AskMerchantMode> packet() {
        return AskMerchantMode.class;
    }
}
