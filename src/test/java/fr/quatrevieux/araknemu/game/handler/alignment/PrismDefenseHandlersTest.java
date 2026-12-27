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

package fr.quatrevieux.araknemu.game.handler.alignment;

import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttack;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackService;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackTestCase;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.alignment.PrismDefenseRequest;
import fr.quatrevieux.araknemu.network.game.in.alignment.PrismFightRequest;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismDefenseInformation;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PrismDefenseHandlersTest extends PrismAttackTestCase {
    @Test
    void defenseTab() throws Exception {
        stackOf(defender.player()).clear();
        new SendPrismDefense(service).handle(sessionOf(defender), new PrismDefenseRequest(true));

        // The answer is delayed, to let the client initialise the tab
        stackOf(defender.player()).assertEmpty();
        Thread.sleep(PrismAttackService.DEFENSE_TAB_DELAY.toMillis() + 200);
        stackOf(defender.player()).assertLast(PrismDefenseInformation.notAttacked());

        stackOf(defender.player()).clear();
        new SendPrismDefense(service).handle(sessionOf(defender), new PrismDefenseRequest(false));
        stackOf(defender.player()).assertEmpty();
    }

    @Test
    void joinLeaveAndSwitch() throws Exception {
        setConfigValue("conquest.prism.attackPreparation", "1m");

        final PrismAttack attack = service.attack(attacker, prism);
        final ManagePrismDefense handler = new ManagePrismDefense(service);

        handler.handle(sessionOf(defender), new PrismFightRequest(PrismFightRequest.Action.JOIN, null));
        assertSame(attack, service.defendedBy(defender.player()));

        handler.handle(sessionOf(defender), new PrismFightRequest(PrismFightRequest.Action.SWITCH, null));
        handler.handle(sessionOf(defender), new PrismFightRequest(PrismFightRequest.Action.SWITCH, 123));
        assertEquals(1, attack.defenders().size());

        handler.handle(sessionOf(defender), new PrismFightRequest(PrismFightRequest.Action.LEAVE, null));
        assertNull(service.defendedBy(defender.player()));
    }

    private GameSession sessionOf(fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer player) throws Exception {
        final Field field = fr.quatrevieux.araknemu.game.player.GamePlayer.class.getDeclaredField("session");
        field.setAccessible(true);

        return (GameSession) field.get(player.player());
    }
}
