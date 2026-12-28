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

import fr.quatrevieux.araknemu.game.exploration.merchant.MerchantModeException;
import fr.quatrevieux.araknemu.game.exploration.merchant.MerchantService;
import fr.quatrevieux.araknemu.network.game.out.info.Error;

/**
 * Convert merchant mode errors to packets
 */
final class MerchantModeErrors {
    private MerchantModeErrors() {
        // Utility class
    }

    /**
     * Get the error packet to send
     */
    static Error packet(MerchantModeException exception, MerchantService service) {
        switch (exception.reason()) {
            case EMPTY_STORE:
                return Error.merchantStoreEmpty();

            case TOO_MANY_MERCHANTS:
                return Error.tooManyMerchantsOnMap(service.maxMerchantsPerMap());

            case NOT_ENOUGH_KAMAS:
                return Error.cantPayMerchantTax();

            case DISHONORED:
                return Error.dishonored();

            default:
                return Error.cantDoOnCurrentState();
        }
    }
}
