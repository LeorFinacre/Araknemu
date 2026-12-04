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

package fr.quatrevieux.araknemu.game.admin.player;

import fr.quatrevieux.araknemu.common.account.Permission;
import fr.quatrevieux.araknemu.game.admin.AbstractCommand;
import fr.quatrevieux.araknemu.game.admin.AdminPerformer;
import fr.quatrevieux.araknemu.game.monster.aggression.MonsterAggressionService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;

/**
 * Toggle the aggression of the monsters on the player
 */
public final class Aggression extends AbstractCommand<Void> {
    private final GamePlayer player;
    private final MonsterAggressionService service;

    public Aggression(GamePlayer player, MonsterAggressionService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Toggle the aggression of the monsters on the player")
                    .line("The aggressive monsters ignore the player until this command is used again, or until the server restarts")
                    .example("aggression", "Aggressive monsters will not attack you anymore, or will attack you again")
                    .example("@John aggression", "Toggle the aggression of the monsters on John")
            )
            .requires(Permission.MANAGE_PLAYER)
        ;
    }

    @Override
    public String name() {
        return "aggression";
    }

    @Override
    public void execute(AdminPerformer performer, Void arguments) {
        final boolean canBeAttacked = !service.canBeAttacked(player);

        service.setCanBeAttacked(player, canBeAttacked);

        if (canBeAttacked) {
            performer.success("{} can now be attacked by aggressive monsters", player.name());
        } else {
            performer.success("{} will be ignored by aggressive monsters", player.name());
        }
    }
}
