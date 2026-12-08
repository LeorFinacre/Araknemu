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

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.network.game.in.alignment.ConquestBalanceRequest;
import fr.quatrevieux.araknemu.network.game.in.alignment.ConquestBonusRequest;
import fr.quatrevieux.araknemu.network.game.out.alignment.ConquestBalance;
import fr.quatrevieux.araknemu.network.game.out.alignment.ConquestBonus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SendConquestTest extends GameBaseCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        gamePlayer(true);
        requestStack.clear();
    }

    @Test
    void bonus() throws Exception {
        new SendConquestBonus().handle(session, new ConquestBonusRequest());

        requestStack.assertLast(new ConquestBonus());
    }

    @Test
    void balance() throws Exception {
        new SendConquestBalance().handle(session, new ConquestBalanceRequest());

        requestStack.assertLast(new ConquestBalance(0, 0));
    }
}
