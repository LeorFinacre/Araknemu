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

package fr.quatrevieux.araknemu.game.listener.party;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.party.Party;
import fr.quatrevieux.araknemu.game.party.PartyMemberLocator;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.party.event.PartyFollowChanged;
import fr.quatrevieux.araknemu.network.game.out.info.Compass;
import fr.quatrevieux.araknemu.network.game.out.party.PartyFollow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SendFollowChangedTest extends GameBaseCase {
    private ExplorationPlayer player;
    private ExplorationPlayer other;
    private Party party;
    private SendFollowChanged listener;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        other = makeOtherExplorationPlayer();
        party = container.get(PartyService.class).join(player.player(), other.player());
        listener = new SendFollowChanged(player.player(), container.get(PartyMemberLocator.class));
        requestStack.clear();
    }

    @Test
    void event() {
        assertEquals(PartyFollowChanged.class, listener.event());
    }

    @Test
    void onFollow() {
        listener.on(new PartyFollowChanged(party, other.player()));

        requestStack.assertAll(new PartyFollow(other.id()), new Compass(container.get(PartyMemberLocator.class).geolocation(other.player())));
    }

    @Test
    void onStopFollow() {
        listener.on(new PartyFollowChanged(party, null));

        requestStack.assertAll(new PartyFollow(null), new Compass(null));
    }
}
