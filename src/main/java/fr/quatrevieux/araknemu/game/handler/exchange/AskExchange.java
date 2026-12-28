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

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.job.craft.CraftPublicModeService;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeFactory;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.marketplace.MarketplaceDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.store.OrganizeStoreDialog;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.game.player.alignment.DishonorSanction;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.exchange.ExchangeRequest;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeRequestError;
import fr.quatrevieux.araknemu.network.game.out.info.Error;

/**
 * Handle the exchange request
 */
public final class AskExchange extends AbstractExploringPacketHandler<ExchangeRequest> {
    private final ExchangeFactory factory;
    private final PlayerStoreService storeService;
    private final CraftPublicModeService craftPublicModeService;
    private final MountService mountService;

    public AskExchange(ExchangeFactory factory, PlayerStoreService storeService, CraftPublicModeService craftPublicModeService, MountService mountService) {
        this.factory = factory;
        this.storeService = storeService;
        this.craftPublicModeService = craftPublicModeService;
        this.mountService = mountService;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, ExchangeRequest packet) throws ErrorPacket {
        final ExplorationMap map = exploration.map();

        if (map == null || !exploration.player().restrictions().canExchange()) {
            throw new ErrorPacket(new ExchangeRequestError(ExchangeRequestError.Error.CANT_EXCHANGE));
        }

        // "Les hôtels de vente et les étables vous sont fermés" : fifth sanction of the dishonor
        if (isMarketplace(packet.type()) && exploration.player().properties().alignment().sanctioned(DishonorSanction.MARKETPLACE)) {
            throw new ErrorPacket(Error.dishonored());
        }

        try {
            if (startWithoutTarget(exploration, packet)) {
                return;
            }

            // Switch between the selling and buying windows of a marketplace : the current window must be closed by the client
            if (exploration.interactions().is(MarketplaceDialog.class) && isMarketplace(packet.type())) {
                exploration.interactions().get(MarketplaceDialog.class).leave();
            }

            // Secure craft with a crafter in public mode : the cell is the craft skill
            if (isSecureCraft(packet.type())) {
                secureCraft(exploration, map, packet);
                return;
            }

            // @todo check creature type ?
            packet.id()
                .map(map::creature)
                .ifPresent(target -> exploration.interactions().start(factory.create(packet.type(), exploration, target)))
            ;
        } catch (RuntimeException e) {
            throw new ErrorPacket(new ExchangeRequestError(ExchangeRequestError.Error.CANT_EXCHANGE));
        }

        // @todo handle cell
    }

    private static boolean isMarketplace(ExchangeType type) {
        return type == ExchangeType.HDV_SELL || type == ExchangeType.HDV_BUY;
    }

    private static boolean isSecureCraft(ExchangeType type) {
        return type == ExchangeType.MULTI_CRAFT_CRAFTER || type == ExchangeType.MULTI_CRAFT_CUSTOMER;
    }

    /**
     * Ask a secure craft to a crafter in public mode, or invite a customer
     */
    private void secureCraft(ExplorationPlayer exploration, ExplorationMap map, ExchangeRequest packet) {
        final ExplorationCreature target = map.creature(packet.id().orElseThrow(IllegalArgumentException::new));

        if (!(target instanceof ExplorationPlayer)) {
            throw new IllegalArgumentException("The target must be a player");
        }

        exploration.interactions().start(craftPublicModeService.request(exploration, (ExplorationPlayer) target, packet.type(), packet.cell().orElse(-1)));
    }

    /**
     * Start the exchanges without target
     *
     * @return true if the exchange is started
     */
    private boolean startWithoutTarget(ExplorationPlayer exploration, ExchangeRequest packet) {
        if (packet.id().isPresent()) {
            return false;
        }

        switch (packet.type()) {
            // Organize the store of the player
            case PLAYER_STORE_SELL:
                exploration.interactions().start(new OrganizeStoreDialog(exploration, storeService.load(exploration.id())));
                return true;

            // Open the inventory of the equipped mount
            case MOUNT:
                if (!mountService.openInventory(exploration)) {
                    throw new IllegalStateException("The player has no equipped mount");
                }

                return true;

            default:
                return false;
        }
    }

    @Override
    public Class<ExchangeRequest> packet() {
        return ExchangeRequest.class;
    }
}
