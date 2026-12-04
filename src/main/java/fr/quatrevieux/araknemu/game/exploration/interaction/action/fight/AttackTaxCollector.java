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
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.Action;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionQueue;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttackService;
import fr.quatrevieux.araknemu.network.game.out.game.action.GameActionResponse;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorAttackError;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Attack a tax collector
 */
public final class AttackTaxCollector implements Action {
    private final ExplorationPlayer player;
    private final int target;
    private final TaxCollectorAttackService service;

    public AttackTaxCollector(ExplorationPlayer player, int target, TaxCollectorAttackService service) {
        this.player = player;
        this.target = target;
        this.service = service;
    }

    @Override
    public void start(ActionQueue queue) {
        final ExplorationMap map = player.map();

        if (map == null || !map.has(target)) {
            return;
        }

        map.creature(target).apply(new Operation<Void>() {
            @Override
            public @Nullable Void onTaxCollector(GameTaxCollector taxCollector) {
                attack(map, taxCollector);

                return null;
            }
        });
    }

    @Override
    public ExplorationPlayer performer() {
        return player;
    }

    @Override
    public ActionType type() {
        return ActionType.ATTACK_TAX_COLLECTOR;
    }

    @Override
    public Object[] arguments() {
        return new Object[] {target};
    }

    private void attack(ExplorationMap map, GameTaxCollector taxCollector) {
        try {
            service.checkAttack(player, taxCollector);

            // Send the action before the attack: the tax collector sprite must be on the map to display the message
            map.send(new GameActionResponse(this));
            service.attack(player, taxCollector);
        } catch (GuildException e) {
            player.send(TaxCollectorAttackError.fromReason(e.reason()));
        }
    }
}
