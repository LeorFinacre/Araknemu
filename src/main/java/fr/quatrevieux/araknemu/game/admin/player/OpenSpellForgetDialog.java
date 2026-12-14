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
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.spell.SpellForgetInteraction;
import fr.quatrevieux.araknemu.game.player.GamePlayer;

/**
 * Open the spell forget dialog for the player
 */
public final class OpenSpellForgetDialog extends AbstractCommand<Void> {
    private final GamePlayer player;

    public OpenSpellForgetDialog(GamePlayer player) {
        this.player = player;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Open the spell forget dialog : the chosen spell is set to level 1, and all its upgrade points are given back")
                    .example("@John spellforget", "Open the spell forget dialog for John")
            )
            .requires(Permission.MANAGE_PLAYER)
        ;
    }

    @Override
    public String name() {
        return "spellforget";
    }

    @Override
    public void execute(AdminPerformer performer, Void arguments) {
        if (!player.isExploring()) {
            performer.error("The player {} must be exploring", player.name());
            return;
        }

        final ExplorationPlayer exploration = player.exploration();

        if (exploration.interactions().busy()) {
            performer.error("The player {} is busy", player.name());
            return;
        }

        exploration.interactions().start(new SpellForgetInteraction(exploration));
        performer.success("Spell forget dialog opened for {}", player.name());
    }
}
