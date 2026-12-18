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
import fr.quatrevieux.araknemu.game.player.alignment.order.AlignmentOrders;
import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.kohsuke.args4j.Option;

/**
 * Change the alignment level or the order of a player
 */
public final class AlignmentOrder extends AbstractCommand<AlignmentOrder.Arguments> {
    private final GamePlayer player;

    public AlignmentOrder(GamePlayer player) {
        this.player = player;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Change the alignment level or the order of an aligned player")
                    .line("The alignment level (0 to 100) and the order give the specialization, and its feats (\"dons\")")
                    .line("Orders : 2 Coeur Vaillant, 3 Esprit Salvateur, 4 Oeil Attentif (Bonta), 6 Coeur Saignant, 7 Esprit Malsain, 8 Oeil Putride (Brakmar)")
                    .example("@John order", "Display the alignment level, the order and the specialization of John")
                    .example("@John order --level 40", "Set the alignment level of John to 40")
                    .example("@John order --join 2", "John joins the \"Ordre du Coeur Vaillant\"")
                    .example("@John order --leave", "John leaves its order")
            )
            .requires(Permission.MANAGE_PLAYER)
            .arguments(Arguments::new)
        ;
    }

    @Override
    public String name() {
        return "order";
    }

    @Override
    public void execute(AdminPerformer performer, Arguments arguments) {
        final PlayerAlignment alignment = player.properties().alignment();

        if (!alignment.aligned()) {
            performer.error("The player is not aligned");
            return;
        }

        final Integer level = arguments.level;

        if (level != null) {
            if (level < 0 || level > AlignmentOrders.MAX_LEVEL) {
                performer.error("The alignment level must be between 0 and {}", AlignmentOrders.MAX_LEVEL);
                return;
            }

            alignment.setLevel(Asserter.castNonNegative(level));
        }

        final Integer order = arguments.join;

        if (order != null && !alignment.joinOrder(order)) {
            performer.error("The order {} cannot be joined by {}", order, player.name());
            return;
        }

        if (arguments.leave) {
            alignment.leaveOrder();
        }

        performer.success(
            "{} : alignment level {}, order {}, specialization {}",
            player.name(), alignment.level(), alignment.order(), alignment.specialization()
        );
    }

    public static final class Arguments {
        @Option(
            name = "--level",
            usage = "Set the alignment level, between 0 and 100."
        )
        private @Nullable Integer level = null;

        @Option(
            name = "--join",
            usage = "Join the given order."
        )
        private @Nullable Integer join = null;

        @Option(
            name = "--leave",
            usage = "Leave the joined order, and go back to the default order of the alignment."
        )
        private boolean leave = false;
    }
}
