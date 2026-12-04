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

package fr.quatrevieux.araknemu.game.listener.guild;

import fr.quatrevieux.araknemu.game.fight.state.PlacementState;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttack;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttackTestCase;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectorRemoved;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectors;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorAttackMessage;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorAttackers;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorDefenders;
import org.junit.jupiter.api.Test;

class SendTaxCollectorAttackNotificationsTest extends TaxCollectorAttackTestCase {
    @Test
    void attacked() throws Exception {
        stackOf(owner.player()).clear();

        TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);

        stackOf(owner.player()).assertCount(3);
        stackOf(owner.player()).assertContains(GuildTaxCollectors.class);
        stackOf(owner.player()).assertOne(TaxCollectorAttackers.add(taxCollector, attack.attackers()));
        stackOf(owner.player()).assertLast(TaxCollectorAttackMessage.attacked(taxCollector, mapService.load(10340).geolocation()));
    }

    @Test
    void defenderJoinedAndLeft() throws Exception {
        attackService.attack(attacker, taxCollector);
        stackOf(owner.player()).clear();

        attackService.defend(owner.player(), taxCollector);
        stackOf(owner.player()).assertLast(TaxCollectorDefenders.add(taxCollector, owner.player()));

        attackService.leaveDefense(owner.player(), taxCollector);
        stackOf(owner.player()).assertLast(TaxCollectorDefenders.remove(taxCollector, owner.player()));
    }

    @Test
    void survived() throws Exception {
        TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);
        stackOf(owner.player()).clear();

        attack.fight().state(PlacementState.class).leave(attacker.player().fighter());

        stackOf(owner.player()).assertOne(new GuildTaxCollectors(taxCollector));
        stackOf(owner.player()).assertOne(TaxCollectorAttackMessage.survived(taxCollector, mapService.load(10340).geolocation()));
    }

    @Test
    void died() throws Exception {
        TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);

        waitUntilActive(attack.fight());
        stackOf(owner.player()).clear();

        taxCollectorTeam(attack.fight()).taxCollector().life().kill(attacker.player().fighter());

        stackOf(owner.player()).assertOne(new GuildTaxCollectorRemoved(taxCollector));
        stackOf(owner.player()).assertOne(TaxCollectorAttackMessage.died(taxCollector, mapService.load(10340).geolocation()));
    }
}
