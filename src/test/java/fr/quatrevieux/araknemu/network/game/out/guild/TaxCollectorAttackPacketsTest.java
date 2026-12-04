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

import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttack;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttackTestCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.sprite.SpriteInfo;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaxCollectorAttackPacketsTest extends TaxCollectorAttackTestCase {
    private String names() {
        return taxCollector.firstName() + "," + taxCollector.lastName();
    }

    private String id() {
        return Integer.toString(taxCollector.taxCollectorId(), 36);
    }

    @Test
    void attackMessages() {
        Geolocation geolocation = new Geolocation(3, -5);

        assertEquals("gAA" + names() + "|10340|3|-5", TaxCollectorAttackMessage.attacked(taxCollector, geolocation).toString());
        assertEquals("gAS" + names() + "|10340|3|-5", TaxCollectorAttackMessage.survived(taxCollector, geolocation).toString());
        assertEquals("gAD" + names() + "|10340|3|-5", TaxCollectorAttackMessage.died(taxCollector, geolocation).toString());
    }

    @Test
    void defenders() throws Exception {
        GamePlayer defender = owner.player();
        SpriteInfo sprite = defender.spriteInfo();
        String formatted = Integer.toString(defender.id(), 36) + ";" + defender.name() + ";" + sprite.gfxId() + ";" + defender.properties().experience().level() + ";"
            + Integer.toString(sprite.colors().color1(), 36) + ";" + Integer.toString(sprite.colors().color2(), 36) + ";" + Integer.toString(sprite.colors().color3(), 36);

        assertEquals("gITP+" + id() + "|" + formatted, TaxCollectorDefenders.add(taxCollector, defender).toString());
        assertEquals("gITP+" + id() + "|" + formatted + "|" + formatted, TaxCollectorDefenders.add(taxCollector, Arrays.asList(defender, defender)).toString());
        assertEquals("gITP-" + id() + "|" + Integer.toString(defender.id(), 36), TaxCollectorDefenders.remove(taxCollector, defender).toString());
    }

    @Test
    void attackers() {
        TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);
        String fighterId = Integer.toString(attacker.player().fighter().id(), 36);

        assertEquals("gITp+" + id() + "|" + fighterId + ";Bob;" + attacker.player().fighter().level(), TaxCollectorAttackers.add(taxCollector, attack.attackers()).toString());
        assertEquals("gITp+" + id(), TaxCollectorAttackers.add(taxCollector, Collections.emptyList()).toString());
        assertEquals("gITp-" + id() + "|" + fighterId, TaxCollectorAttackers.remove(taxCollector, attacker.player().fighter()).toString());
    }

    @Test
    void taxCollectorsListWithAttack() {
        assertTrue(new GuildTaxCollectors(taxCollector).toString().endsWith(";0;0;45000;7"));

        setConfigValue("guild.taxCollector.attackPreparation", "30s");
        attackService.attack(attacker, taxCollector);

        String packet = new GuildTaxCollectors(taxCollector).toString();
        String[] parts = packet.split(";");

        assertEquals("1", parts[parts.length - 4]);
        assertTrue(Long.parseLong(parts[parts.length - 3]) > 29000);
        assertEquals("30000", parts[parts.length - 2]);
        assertEquals("7", parts[parts.length - 1]);
    }
}
