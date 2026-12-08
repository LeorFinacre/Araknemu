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
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import org.checkerframework.checker.index.qual.NonNegative;
import org.kohsuke.args4j.Argument;
import org.kohsuke.args4j.Option;

/**
 * Add or remove honor or dishonor points of a player
 */
public final class Honor extends AbstractCommand<Honor.Arguments> {
    private final GamePlayer player;

    public Honor(GamePlayer player) {
        this.player = player;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Add or remove honor (or dishonor) points of an aligned player")
                    .line("The honor points give the grade of the player, from 1 to 10")
                    .example("@John honor 1500", "Give 1500 honor points to John")
                    .example("@John honor --remove 500", "Remove 500 honor points from John")
                    .example("@John honor --dishonor 10", "Give 10 dishonor points to John")
            )
            .requires(Permission.MANAGE_PLAYER)
            .arguments(Arguments::new)
        ;
    }

    @Override
    public String name() {
        return "honor";
    }

    @Override
    public void execute(AdminPerformer performer, Arguments arguments) {
        final PlayerAlignment alignment = player.properties().alignment();

        if (arguments.quantity <= 0) {
            performer.error("The quantity must be a positive number");
            return;
        }

        if (!alignment.aligned()) {
            performer.error("The player is not aligned");
            return;
        }

        if (arguments.dishonor) {
            if (arguments.remove) {
                alignment.removeDishonor(arguments.quantity);
            } else {
                alignment.addDishonor(arguments.quantity);
            }

            performer.success("Dishonor of {} : {}", player.name(), alignment.dishonor());
            return;
        }

        if (arguments.remove) {
            alignment.removeHonor(arguments.quantity);
        } else {
            alignment.addHonor(arguments.quantity);
        }

        performer.success("Honor of {} : {} (grade {})", player.name(), alignment.honor(), alignment.grade());
    }

    public static final class Arguments {
        @Argument(
            metaVar = "QUANTITY",
            usage = "The honor points. Must be a positive number."
        )
        private @NonNegative int quantity = 0;

        @Option(
            name = "--remove",
            aliases = {"-r"},
            usage = "Remove the points instead of adding them."
        )
        private boolean remove = false;

        @Option(
            name = "--dishonor",
            aliases = {"-d"},
            usage = "Change the dishonor points instead of the honor points."
        )
        private boolean dishonor = false;
    }
}
