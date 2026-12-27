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

package fr.quatrevieux.araknemu.game.conquest;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.NpcTemplate;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackTestCase;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.game.exploration.exchange.Exchange;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.npc.ExchangeProvider;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The village 454 (map 10540) is owned by Brakmar. The map 10340 is outside the village.
 */
class VillageStoreTest extends PrismAttackTestCase {
    private ExchangeProvider.Factory innerFactory;
    private ExchangeProvider.Factory factory;
    private Village village;
    private GameNpc npc;
    private Exchange exchange;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushConquestVillage(new ConquestVillage(454, new int[] {454}, new Position(10540, 123), Alignment.BRAKMARIAN, new int[0], -1, Duration.ofMinutes(10)));
        conquestService.preload(container.get(Logger.class));
        village = conquestService.village(container.get(AreaService.class).get(454));

        final NpcTemplate template = mock(NpcTemplate.class);
        final ExchangeProvider provider = mock(ExchangeProvider.class);
        innerFactory = mock(ExchangeProvider.Factory.class);
        exchange = mock(Exchange.class);
        npc = mock(GameNpc.class);

        when(innerFactory.type()).thenReturn(ExchangeType.NPC_STORE);
        when(innerFactory.create(any(), any())).thenReturn(exchange);
        when(provider.load(template)).thenAnswer(invocation -> Optional.of(innerFactory));

        factory = new VillageStore(provider, () -> conquestService).load(template).get();

        attacker.leave();
        attacker.changeMap(mapService.load(10540), 200);
        defender.leave();
        defender.changeMap(mapService.load(10540), 210);
    }

    @Test
    void type() {
        assertEquals(ExchangeType.NPC_STORE, factory.type());
    }

    @Test
    void notAvailable() {
        final NpcTemplate other = mock(NpcTemplate.class);
        final ExchangeProvider provider = mock(ExchangeProvider.class);
        when(provider.load(other)).thenReturn(Optional.empty());

        assertFalse(new VillageStore(provider, () -> conquestService).load(other).isPresent());
    }

    @Test
    void ownerCanUseIt() {
        assertSame(exchange, factory.create(defender, npc));
    }

    @Test
    void enemyCannotUseIt() {
        assertThrows(IllegalStateException.class, () -> factory.create(attacker, npc));
        verify(innerFactory, never()).create(attacker, npc);
    }

    @Test
    void neutralVillage() {
        conquestService.changeVillageOwner(village, Alignment.NEUTRAL);

        assertSame(exchange, factory.create(attacker, npc));
    }

    @Test
    void outsideTheVillage() {
        attacker.leave();
        attacker.changeMap(mapService.load(10340), 200);

        assertSame(exchange, factory.create(attacker, npc));
    }
}
