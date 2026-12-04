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

package fr.quatrevieux.araknemu.game.guild.taxcollector;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollectorItem;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.event.CreatureMoving;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MoveTaxCollectorsTest extends GameBaseCase {
    private TaxCollectorService service;
    private GameTaxCollector taxCollector;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushExperience().pushMaps().pushSubAreas().pushAreas();
        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
            .use(TaxCollector.class)
            .use(TaxCollectorItem.class)
        ;

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        container.get(GuildService.class).init(container.get(Logger.class));
        GameGuild guild = container.get(GuildService.class).create(gamePlayer(), "My Guild", new GuildEmblem(1, 2, 3, 4));
        TaxCollector entity = dataSet.push(new TaxCollector(-1, container.get(GameConfiguration.class).id(), guild.id(), new Position(10340, 123), Direction.SOUTH_WEST, 3, 4, 1, Instant.now()));

        service = container.get(TaxCollectorService.class);
        service.init(container.get(Logger.class));
        taxCollector = service.get(entity.id());
    }

    @Test
    void execute() {
        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);
        AtomicReference<CreatureMoving> ref = new AtomicReference<>();
        map.dispatcher().add(CreatureMoving.class, ref::set);

        new MoveTaxCollectors(service, Duration.ofSeconds(10), 100, 5).execute(container.get(Logger.class));

        assertSame(taxCollector, ref.get().creature());
        assertEquals(ref.get().path().target().id(), taxCollector.cell().id());
        assertNotEquals(123, taxCollector.position().cell());
    }

    @Test
    void executeWithoutChance() {
        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);
        AtomicReference<CreatureMoving> ref = new AtomicReference<>();
        map.dispatcher().add(CreatureMoving.class, ref::set);

        new MoveTaxCollectors(service, Duration.ofSeconds(10), 0, 5).execute(container.get(Logger.class));

        assertNull(ref.get());
        assertEquals(123, taxCollector.position().cell());
    }

    @Test
    void executeShouldIgnoreTaxCollectorNotOnMap() {
        taxCollector.leave();

        new MoveTaxCollectors(service, Duration.ofSeconds(10), 100, 5).execute(container.get(Logger.class));

        assertEquals(123, taxCollector.position().cell());
    }

    @Test
    void values() {
        MoveTaxCollectors task = new MoveTaxCollectors(service, Duration.ofSeconds(10), 100, 5);

        assertEquals(Duration.ofSeconds(10), task.delay());
        assertFalse(task.retry(null));
        assertEquals("Move tax collectors", task.toString());
    }
}
