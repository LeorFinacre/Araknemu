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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.mountpark.MountParkSaleDialog;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;

/**
 * Open the dialog for buying a mount park, or changing its sale price
 * This class handles the "buy", "sell" and "change sale price" skills of the park door
 */
public final class ManageMountParkSale extends AbstractInstantSkill {
    public static final int BUY = 176;
    public static final int SELL = 177;
    public static final int CHANGE_PRICE = 178;

    private final int id;
    private final MountParkService service;

    /**
     * @param id The skill id. Should be {@link ManageMountParkSale#BUY}, {@link ManageMountParkSale#SELL} or {@link ManageMountParkSale#CHANGE_PRICE}
     * @param service The mount park service
     */
    public ManageMountParkSale(int id, MountParkService service) {
        this.id = id;
        this.service = service;
    }

    @Override
    public int id() {
        return id;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        final GameMountPark park = service.get(object.map().id());

        if (park == null || player.interactions().busy()) {
            return false;
        }

        final Object error = id == BUY
            ? MountParkSaleDialog.purchaseError(service.checkPurchase(park, player.player()))
            : MountParkSaleDialog.saleError(service.checkSale(park, player.player()))
        ;

        if (error != null) {
            player.send(error);
            return false;
        }

        player.interactions().start(new MountParkSaleDialog(player, park, service));

        return true;
    }
}
