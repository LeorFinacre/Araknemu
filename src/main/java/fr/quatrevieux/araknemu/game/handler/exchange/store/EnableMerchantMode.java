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

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.merchant.MerchantModeException;
import fr.quatrevieux.araknemu.game.exploration.merchant.MerchantService;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.exchange.store.StartMerchantMode;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;

/**
 * Start the merchant mode : pay the tax, display the merchant on the map and disconnect the player
 */
public final class EnableMerchantMode extends AbstractExploringPacketHandler<StartMerchantMode> {
    private final MerchantService service;

    public EnableMerchantMode(MerchantService service) {
        this.service = service;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, StartMerchantMode packet) {
        if (exploration.interactions().busy()) {
            session.send(Error.cantDoOnCurrentState());
            return;
        }

        final long tax;

        try {
            tax = service.start(exploration);
        } catch (MerchantModeException e) {
            session.send(MerchantModeErrors.packet(e, service));
            return;
        }

        if (tax > 0) {
            session.send(Information.kamasLost(tax));
        }

        session.close();
    }

    @Override
    public Class<StartMerchantMode> packet() {
        return StartMerchantMode.class;
    }
}
