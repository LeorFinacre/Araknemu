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

package fr.quatrevieux.araknemu.game.listener.fight;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.fight.team.event.PartyOnlyChanged;
import fr.quatrevieux.araknemu.network.game.out.info.Information;

/**
 * Send to the team a message when the party only option is changed
 */
public final class SendPartyOnlyOptionChangedMessage implements Listener<PartyOnlyChanged> {
    @Override
    public void on(PartyOnlyChanged event) {
        event.options().team().send(
            event.partyOnly()
                ? Information.joinTeamPartyOnly()
                : Information.joinTeamAllParties()
        );
    }

    @Override
    public Class<PartyOnlyChanged> event() {
        return PartyOnlyChanged.class;
    }
}
