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
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;
import fr.quatrevieux.araknemu.game.player.energy.PlayerEnergy;
import org.checkerframework.checker.index.qual.NonNegative;
import org.kohsuke.args4j.Argument;
import org.kohsuke.args4j.Option;

/**
 * Add or remove energy points of the player, or resurrect him
 */
public final class Energy extends AbstractCommand<Energy.Arguments> {
    private final GamePlayer player;
    private final EnergyService service;

    public Energy(GamePlayer player, EnergyService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Add or remove energy points of the player, or resurrect him")
                    .line("When all the energy is removed, the player becomes a tomb")
                    .example("@John energy 1000", "Give 1000 energy points to John")
                    .example("@John energy --remove 500", "Remove 500 energy points from John")
                    .example("@John energy --resurrect", "Resurrect John (tomb or ghost)")
            )
            .requires(Permission.MANAGE_PLAYER)
            .arguments(Arguments::new)
        ;
    }

    @Override
    public String name() {
        return "energy";
    }

    @Override
    public void execute(AdminPerformer performer, Arguments arguments) {
        final PlayerEnergy energy = player.properties().energy();

        if (arguments.resurrect) {
            if (!player.isExploring()) {
                performer.error("The player must be exploring");
            } else if (!service.resurrect(player.exploration())) {
                performer.error("The player is not dead");
            } else {
                performer.success("{} is resurrected (energy = {})", player.name(), energy.current());
            }

            return;
        }

        final int quantity = arguments.quantity;

        if (quantity <= 0) {
            performer.error("The quantity must be a positive number");
            return;
        }

        if (!energy.alive()) {
            performer.error("The player is dead: use --resurrect");
            return;
        }

        if (arguments.remove) {
            final int removed = service.lose(player, quantity);

            performer.success("Remove {} energy points from {} (energy = {})", removed, player.name(), energy.current());
        } else {
            final int added = service.recover(player, quantity);

            performer.success("Add {} energy points to {} (energy = {})", added, player.name(), energy.current());
        }
    }

    public static final class Arguments {
        @Argument(
            metaVar = "QUANTITY",
            usage = "The energy points. Must be a positive number."
        )
        private @NonNegative int quantity = 0;

        @Option(
            name = "--remove",
            aliases = {"-r"},
            usage = "Remove the energy points instead of adding them. The player becomes a tomb if all his energy is removed."
        )
        private boolean remove = false;

        @Option(
            name = "--resurrect",
            usage = "Resurrect the player (tomb or ghost). The quantity is ignored."
        )
        private boolean resurrect = false;
    }
}
