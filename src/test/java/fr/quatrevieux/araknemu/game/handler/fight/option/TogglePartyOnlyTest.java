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

package fr.quatrevieux.araknemu.game.handler.fight.option;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.network.game.in.fight.option.PartyOnlyRequest;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;
import fr.quatrevieux.araknemu.network.game.out.fight.FightOption;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import io.github.artsok.RepeatedIfExceptionsTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TogglePartyOnlyTest extends FightBaseCase {
    @RepeatedIfExceptionsTest
    void shouldToggleWhenInParty() throws Exception {
        Fight fight = createFight();
        container.get(PartyService.class).join(gamePlayer(), makeSimpleGamePlayer(100));

        handlePacket(new PartyOnlyRequest());
        requestStack.assertLast(Information.joinTeamPartyOnly());
        assertTrue(fight.team(0).options().partyOnly());
        assertTrue(fight.team(0).options().partyOnlyHasBeenUpdated());

        handlePacket(new PartyOnlyRequest());
        requestStack.assertLast(Information.joinTeamAllParties());
        assertFalse(fight.team(0).options().partyOnly());
    }

    @Test
    void shouldIgnoreIfNotInParty() throws Exception {
        Fight fight = createFight();

        handlePacket(new PartyOnlyRequest());

        requestStack.assertLast(new Noop());
        assertFalse(fight.team(0).options().partyOnly());
    }

    @Test
    void shouldIgnoreIfActiveFight() throws Exception {
        Fight fight = createFight();
        container.get(PartyService.class).join(gamePlayer(), makeSimpleGamePlayer(100));
        fight.nextState();

        handlePacket(new PartyOnlyRequest());

        requestStack.assertLast(new Noop());
        assertFalse(fight.team(0).options().partyOnly());
    }

    @Test
    void notInFightShouldFail() {
        assertThrows(ErrorPacket.class, () -> handlePacket(new PartyOnlyRequest()));
    }

    @Test
    void fightOptionPacket() throws Exception {
        Fight fight = createFight();

        assertFalse(fight.team(0).options().partyOnlyHasBeenUpdated());
        assertEquals("Go-P" + fight.team(0).id(), FightOption.blockJoinerExceptParty(fight.team(0).options()).toString());
    }
}
