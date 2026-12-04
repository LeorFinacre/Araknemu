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

package fr.quatrevieux.araknemu.game.exploration.interaction.action.fight;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ExplorationActionRegistry;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttackService;

/**
 * Register tax collector fight actions
 */
public final class TaxCollectorActionsFactories implements ExplorationActionRegistry.SelfRegisterable {
    private final TaxCollectorAttackService service;

    public TaxCollectorActionsFactories(TaxCollectorAttackService service) {
        this.service = service;
    }

    @Override
    public void register(ExplorationActionRegistry factory) {
        factory.register(ActionType.ATTACK_TAX_COLLECTOR, this::attack);
    }

    private AttackTaxCollector attack(ExplorationPlayer player, ActionType action, String[] arguments) {
        if (arguments.length < 1) {
            throw new IllegalArgumentException("Missing tax collector id");
        }

        return new AttackTaxCollector(player, Integer.parseInt(arguments[0]), service);
    }
}
