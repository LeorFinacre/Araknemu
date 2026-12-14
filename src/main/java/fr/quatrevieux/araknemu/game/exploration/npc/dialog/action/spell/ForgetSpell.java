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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.spell;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.dialog.NpcDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.spell.SpellForgetInteraction;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;

/**
 * Open the spell forget dialog, like the "Fée Risette" of Incarnam
 * The player chooses a spell : it is set to level 1, and all its upgrade points are given back
 * The action can be limited to a maximal level : the response is not displayed to the higher level players
 *
 * Usage: SPELL_FORGET with the maximal level as argument, like "30", or without argument for no limit
 */
public final class ForgetSpell implements Action {
    private final int maxLevel;

    /**
     * @param maxLevel The maximal level of the player, or 0 for no limit
     */
    public ForgetSpell(int maxLevel) {
        this.maxLevel = maxLevel;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return maxLevel <= 0 || player.player().properties().experience().level() <= maxLevel;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        // The forget dialog replaces the NPC dialog
        if (player.interactions().is(NpcDialog.class)) {
            player.interactions().get(NpcDialog.class).stop();
        }

        player.interactions().start(new SpellForgetInteraction(player));
    }

    public int maxLevel() {
        return maxLevel;
    }

    public static final class Factory implements ActionFactory {
        @Override
        public String type() {
            return "SPELL_FORGET";
        }

        @Override
        public Action create(ResponseAction entity) {
            final String arguments = entity.arguments().trim();

            return new ForgetSpell(arguments.isEmpty() ? 0 : Integer.parseInt(arguments));
        }
    }
}
