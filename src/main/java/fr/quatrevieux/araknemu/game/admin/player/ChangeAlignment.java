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
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.admin.AbstractCommand;
import fr.quatrevieux.araknemu.game.admin.AdminPerformer;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.kohsuke.args4j.Argument;

/**
 * Change the alignment of a player
 */
public final class ChangeAlignment extends AbstractCommand<ChangeAlignment.Arguments> {
    private final GamePlayer player;

    public ChangeAlignment(GamePlayer player) {
        this.player = player;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Change the alignment of the player")
                    .line("The honor and dishonor points are reset, and the PvP mode is disabled")
                    .line("Available alignments : neutral, bontarian, brakmarian, mercenary")
                    .example("@John alignment bontarian", "John becomes Bontarian")
                    .example("@John alignment neutral", "John becomes neutral")
            )
            .requires(Permission.MANAGE_PLAYER)
            .arguments(Arguments::new)
        ;
    }

    @Override
    public String name() {
        return "alignment";
    }

    @Override
    public void execute(AdminPerformer performer, Arguments arguments) {
        final Alignment side = switch (arguments.side.toLowerCase()) {
            case "neutral" -> Alignment.NEUTRAL;
            case "bontarian" -> Alignment.BONTARIAN;
            case "brakmarian" -> Alignment.BRAKMARIAN;
            case "mercenary" -> Alignment.MERCENARY;
            default -> null;
        };

        if (side == null) {
            performer.error("Invalid alignment {} : use neutral, bontarian, brakmarian or mercenary", arguments.side);
            return;
        }

        player.properties().alignment().change(side);
        performer.success("{} is now {}", player.name(), arguments.side.toLowerCase());
    }

    public static final class Arguments {
        @Argument(
            required = true,
            metaVar = "ALIGNMENT",
            usage = "The new alignment : neutral, bontarian, brakmarian or mercenary"
        )
        private String side = "";
    }
}
