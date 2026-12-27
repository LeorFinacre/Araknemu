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

package fr.quatrevieux.araknemu.game.conquest;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.NpcTemplate;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.Exchange;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.npc.ExchangeProvider;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Npc exchanges of the conquest villages, like the potion seller of the Village des Brigandins
 *
 * When the npc is on a subarea of a village owned by a conquering alignment, only the players of this alignment
 * can start the exchange. Elsewhere, or in a neutral village, the exchange is open to everyone.
 */
public final class VillageStore implements ExchangeProvider {
    private final ExchangeProvider provider;
    private final Supplier<ConquestService> conquestService;

    /**
     * @param provider The decorated exchange provider
     * @param conquestService The conquest service, lazy loaded because the maps (so the npcs) are needed by the service
     */
    public VillageStore(ExchangeProvider provider, Supplier<ConquestService> conquestService) {
        this.provider = provider;
        this.conquestService = conquestService;
    }

    @Override
    public Optional<? extends ExchangeProvider.Factory> load(NpcTemplate template) {
        return provider.load(template).map(Factory::new);
    }

    private final class Factory implements ExchangeProvider.Factory {
        private final ExchangeProvider.Factory factory;

        private Factory(ExchangeProvider.Factory factory) {
            this.factory = factory;
        }

        @Override
        public Exchange create(ExplorationPlayer initiator, GameNpc npc) {
            final ExplorationMap map = initiator.map();
            final Village village = map != null ? conquestService.get().village(map.subArea()) : null;

            if (village != null && !village.canUseAdvantages(initiator.player().properties().alignment().side())) {
                throw new IllegalStateException("The village store is reserved to its owner alignment");
            }

            return factory.create(initiator, npc);
        }

        @Override
        public ExchangeType type() {
            return factory.type();
        }
    }
}
