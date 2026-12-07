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
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.exchange.ExchangeRequest;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeRequestError;

/**
 * Handle the exchange request
 */
public final class AskExchange extends AbstractExploringPacketHandler<ExchangeRequest> {
    private final ExchangeFactory factory;
    private final PlayerStoreService storeService;
    private final CraftPublicModeService craftPublicModeService;

    public AskExchange(ExchangeFactory factory, PlayerStoreService storeService, CraftPublicModeService craftPublicModeService) {
        this.factory = factory;
        this.storeService = storeService;
        this.craftPublicModeService = craftPublicModeService;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, ExchangeRequest packet) throws ErrorPacket {
        final ExplorationMap map = exploration.map();

        if (map == null || !exploration.player().restrictions().canExchange()) {
            throw new ErrorPacket(new ExchangeRequestError(ExchangeRequestError.Error.CANT_EXCHANGE));
        }

        try {
            // Organize the store of the player : there is no target
            if (packet.type() == ExchangeType.PLAYER_STORE_SELL && !packet.id().isPresent()) {
                exploration.interactions().start(new OrganizeStoreDialog(exploration, storeService.load(exploration.id())));
                return;
            }

            // Switch between the selling and buying windows of a marketplace : the current window must be closed by the client
            if (exploration.interactions().is(MarketplaceDialog.class) && (packet.type() == ExchangeType.HDV_SELL || packet.type() == ExchangeType.HDV_BUY)) {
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

    @Override
    public Class<ExchangeRequest> packet() {
        return ExchangeRequest.class;
    }
}
