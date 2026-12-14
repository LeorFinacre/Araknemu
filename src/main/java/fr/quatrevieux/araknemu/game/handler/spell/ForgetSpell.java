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

package fr.quatrevieux.araknemu.game.handler.spell;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.spell.SpellForgetInteraction;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.spell.SpellForget;

/**
 * Forget the chosen spell, or close the spell forget dialog
 */
public final class ForgetSpell extends AbstractExploringPacketHandler<SpellForget> {
    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, SpellForget packet) {
        final SpellForgetInteraction interaction = exploration.interactions().get(SpellForgetInteraction.class);

        if (packet.cancelled()) {
            interaction.cancel();
        } else {
            interaction.forget(packet.spellId());
        }
    }

    @Override
    public Class<SpellForget> packet() {
        return SpellForget.class;
    }
}
