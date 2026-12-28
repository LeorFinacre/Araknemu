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

package fr.quatrevieux.araknemu.game.listener.player.incarnation;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.game.player.incarnation.IncarnationService;
import fr.quatrevieux.araknemu.network.game.out.spell.IncarnationSpellList;

/**
 * Send the spells of the incarnation on join game, when the player is transformed
 *
 * @see fr.quatrevieux.araknemu.game.listener.player.spell.SendSpellList The spell book, sent otherwise
 */
public final class SendIncarnationSpells implements Listener<GameJoined> {
    private final GamePlayer player;
    private final IncarnationService service;

    public SendIncarnationSpells(GamePlayer player, IncarnationService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    public void on(GameJoined event) {
        service.spells(player).ifPresent(spells -> player.send(new IncarnationSpellList(spells)));
    }

    @Override
    public Class<GameJoined> event() {
        return GameJoined.class;
    }
}
