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

package fr.quatrevieux.araknemu.network.game.out.guild;

import fr.quatrevieux.araknemu.game.guild.GuildException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaxCollectorAttackErrorTest {
    @Test
    void fromReason() {
        assertEquals("csVous ne pouvez pas attaquer un percepteur de votre guilde.", TaxCollectorAttackError.fromReason(GuildException.Reason.CANNOT_ATTACK_OWN_TAX_COLLECTOR).toString());
        assertEquals("csCe percepteur ne peut plus être défendu.", TaxCollectorAttackError.fromReason(GuildException.Reason.TAX_COLLECTOR_NOT_ATTACKED).toString());
        assertEquals("csIl y a déjà trop de défenseurs pour ce percepteur.", TaxCollectorAttackError.fromReason(GuildException.Reason.TOO_MANY_DEFENDERS).toString());
        assertEquals("csCe percepteur n'appartient pas à votre guilde.", TaxCollectorAttackError.fromReason(GuildException.Reason.NOT_A_MEMBER).toString());
        assertEquals("csCe percepteur est déjà occupé.", TaxCollectorAttackError.fromReason(GuildException.Reason.TAX_COLLECTOR_BUSY).toString());
    }
}
