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
import org.checkerframework.checker.index.qual.NonNegative;
import org.kohsuke.args4j.Argument;
import org.kohsuke.args4j.Option;

/**
 * Add or remove kamas of the player
 */
public final class Kamas extends AbstractCommand<Kamas.Arguments> {
    private final GamePlayer player;

    public Kamas(GamePlayer player) {
        this.player = player;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Add or remove kamas of the player")
                    .example("@John kamas 1000", "Give 1000 kamas to John")
                    .example("@John kamas --remove 500", "Remove 500 kamas from John")
            )
            .requires(Permission.MANAGE_PLAYER)
            .arguments(Arguments::new)
        ;
    }

    @Override
    public String name() {
        return "kamas";
    }

    @Override
    public void execute(AdminPerformer performer, Arguments arguments) {
        final long quantity = arguments.quantity;

        if (quantity <= 0) {
            performer.error("The quantity must be a positive number");
            return;
        }

        if (!arguments.remove) {
            player.inventory().addKamas(quantity);
            performer.success("Add {} kamas to {} (kamas = {})", quantity, player.name(), player.inventory().kamas());
            return;
        }

        final long removed = Math.min(quantity, player.inventory().kamas());

        if (removed > 0) {
            player.inventory().removeKamas(removed);
        }

        performer.success("Remove {} kamas from {} (kamas = {})", removed, player.name(), player.inventory().kamas());
    }

    public static final class Arguments {
        @Argument(
            required = true,
            metaVar = "QUANTITY",
            usage = "The kamas quantity. Must be a positive number."
        )
        private @NonNegative long quantity = 0;

        @Option(
            name = "--remove",
            aliases = {"-r"},
            usage = "Remove the kamas instead of adding them. If the player has not enough kamas, all its kamas are removed."
        )
        private boolean remove = false;
    }
}
