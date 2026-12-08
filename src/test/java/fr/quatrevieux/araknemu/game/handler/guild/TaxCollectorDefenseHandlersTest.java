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

package fr.quatrevieux.araknemu.game.handler.guild;

import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttack;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttackTestCase;
import fr.quatrevieux.araknemu.network.game.in.guild.GuildInformationRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.JoinTaxCollectorDefenseRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.LeaveTaxCollectorDefenseRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectors;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorAttackers;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorDefenders;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaxCollectorDefenseHandlersTest extends TaxCollectorAttackTestCase {
    private JoinTaxCollectorDefense join() {
        return new JoinTaxCollectorDefense(service, attackService);
    }

    private LeaveTaxCollectorDefense leave() {
        return new LeaveTaxCollectorDefense(service, attackService);
    }

    @Test
    void joinSuccess() throws Exception {
        TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);
        stackOf(owner.player()).clear();

        join().handle(sessionOf(owner.player()), owner.player(), new JoinTaxCollectorDefenseRequest(taxCollector.taxCollectorId()));

        assertTrue(attack.isDefender(owner.player()));
        stackOf(owner.player()).assertLast(TaxCollectorDefenders.add(taxCollector, owner.player()));
    }

    @Test
    void joinNotAttacked() throws Exception {
        stackOf(owner.player()).clear();

        join().handle(sessionOf(owner.player()), owner.player(), new JoinTaxCollectorDefenseRequest(taxCollector.taxCollectorId()));

        stackOf(owner.player()).assertLast("csCe percepteur ne peut plus être défendu.");
    }

    @Test
    void joinUnknownTaxCollector() throws Exception {
        stackOf(owner.player()).clear();

        join().handle(sessionOf(owner.player()), owner.player(), new JoinTaxCollectorDefenseRequest(-5));

        stackOf(owner.player()).assertLast("csCe percepteur ne peut plus être défendu.");
    }

    @Test
    void leaveSuccess() throws Exception {
        TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);
        attackService.defend(owner.player(), taxCollector);
        stackOf(owner.player()).clear();

        leave().handle(sessionOf(owner.player()), owner.player(), new LeaveTaxCollectorDefenseRequest(taxCollector.taxCollectorId()));

        assertFalse(attack.isDefender(owner.player()));
        stackOf(owner.player()).assertLast(TaxCollectorDefenders.remove(taxCollector, owner.player()));
    }

    @Test
    void leaveNotDefender() throws Exception {
        attackService.attack(attacker, taxCollector);
        stackOf(owner.player()).clear();

        leave().handle(sessionOf(owner.player()), owner.player(), new LeaveTaxCollectorDefenseRequest(taxCollector.taxCollectorId()));
        leave().handle(sessionOf(owner.player()), owner.player(), new LeaveTaxCollectorDefenseRequest(-5));

        stackOf(owner.player()).assertEmpty();
    }

    @Test
    void guildInformationWithAttackedTaxCollector() throws Exception {
        TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);
        attackService.defend(owner.player(), taxCollector);
        stackOf(owner.player()).clear();

        new SendGuildInformation(service, container.get(MountParkService.class), container.get(fr.quatrevieux.araknemu.game.exploration.house.GuildHouseService.class), container.get(fr.quatrevieux.araknemu.game.mountpark.ParkMountService.class)).handle(sessionOf(owner.player()), owner.player(), new GuildInformationRequest(GuildInformationRequest.Type.TAX_COLLECTORS));

        stackOf(owner.player()).assertCount(3);
        stackOf(owner.player()).assertContains(GuildTaxCollectors.class);
        stackOf(owner.player()).assertOne(TaxCollectorAttackers.add(taxCollector, attack.attackers()));
        stackOf(owner.player()).assertLast(TaxCollectorDefenders.add(taxCollector, attack.defenders()));
    }
}
