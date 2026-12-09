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
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.player.spell.SpellBook;
import fr.quatrevieux.araknemu.game.spell.SpellLevels;
import fr.quatrevieux.araknemu.game.spell.SpellService;

/**
 * Teach a spell to the player, like the spell "Capture d'âmes" given at the end of the Bulbes dungeon
 * Nothing is done if the spell is already known, or if the player level is too low
 *
 * Usage: LEARN_SPELL with the spell id as argument, like "413"
 */
public final class LearnSpell implements Action {
    private final SpellLevels spell;

    public LearnSpell(SpellLevels spell) {
        this.spell = spell;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return true;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        final SpellBook spells = player.properties().spells();

        if (spells.canLearn(spell)) {
            spells.learn(spell);
        }
    }

    public SpellLevels spell() {
        return spell;
    }

    public static final class Factory implements ActionFactory {
        private final SpellService service;

        public Factory(SpellService service) {
            this.service = service;
        }

        @Override
        public String type() {
            return "LEARN_SPELL";
        }

        @Override
        public Action create(ResponseAction entity) {
            return new LearnSpell(service.get(Integer.parseInt(entity.arguments().trim())));
        }
    }
}
