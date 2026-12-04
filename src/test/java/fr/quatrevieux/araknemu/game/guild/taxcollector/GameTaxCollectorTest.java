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
import fr.arakne.utils.maps.path.Decoder;
import fr.arakne.utils.maps.path.Path;
import fr.arakne.utils.maps.path.PathStep;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollectorItem;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.event.CreatureMoving;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTaxCollectorTest extends GameBaseCase {
    private GameTaxCollector taxCollector;
    private GameGuild guild;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushAreas()
            .pushSubAreas()
            .pushMaps()
        ;
        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
        ;

        guild = container.get(GuildService.class).create(gamePlayer(), "My Guild", new GuildEmblem(1, 20, 37, 1234));
        taxCollector = new GameTaxCollector(
            new TaxCollector(5, 1, guild.id(), new Position(10340, 123), Direction.SOUTH_WEST, 12, 45, 1, Instant.parse("2026-12-04T10:15:30Z")),
            guild
        );
    }

    @Test
    void getters() {
        assertEquals(-506, taxCollector.id());
        assertEquals(5, taxCollector.taxCollectorId());
        assertSame(guild, taxCollector.guild());
        assertEquals(new Position(10340, 123), taxCollector.position());
        assertEquals(Direction.SOUTH_WEST, taxCollector.orientation());
        assertEquals(12, taxCollector.firstName());
        assertEquals(45, taxCollector.lastName());
        assertEquals(1, taxCollector.hirerId());
        assertEquals(Instant.parse("2026-12-04T10:15:30Z"), taxCollector.hireDate());
        assertNull(taxCollector.map());
        assertThrows(IllegalStateException.class, taxCollector::cell);
    }

    @Test
    void sprite() {
        Sprite sprite = taxCollector.sprite();

        assertEquals(-506, sprite.id());
        assertEquals(123, sprite.cell());
        assertEquals(6000, sprite.gfxId());
        assertEquals(Direction.SOUTH_WEST, sprite.orientation());
        assertEquals(Sprite.Type.COLLECTOR, sprite.type());
        assertEquals("12,45", sprite.name());
        assertEquals("123;3;0;-506;12,45;-6;6000^100;1;My Guild;1,k,11,ya", sprite.toString());
    }

    @Test
    void joinAndLeave() throws Exception {
        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);

        taxCollector.join(map);

        assertSame(map, taxCollector.map());
        assertSame(taxCollector, map.creature(-506));
        assertEquals(123, taxCollector.cell().id());
        assertSame(map, taxCollector.cell().map());

        taxCollector.join(map);
        assertEquals(1, map.creatures().stream().filter(creature -> creature == taxCollector).count());

        taxCollector.leave();

        assertNull(taxCollector.map());
        assertFalse(map.has(-506));

        taxCollector.leave();
    }

    @Test
    void apply() {
        assertTrue(taxCollector.apply(new Operation<Boolean>() {
            @Override
            public Boolean onTaxCollector(GameTaxCollector creature) {
                return creature == taxCollector;
            }
        }));
    }

    @Test
    void move() throws Exception {
        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);
        taxCollector.join(map);

        AtomicReference<CreatureMoving> ref = new AtomicReference<>();
        map.dispatcher().add(CreatureMoving.class, ref::set);

        Path<ExplorationMapCell> path = new Path<>(
            new Decoder<>(map),
            Arrays.asList(
                new PathStep<>(map.get(123), Direction.EAST),
                new PathStep<>(map.get(138), Direction.SOUTH_EAST)
            )
        );

        taxCollector.move(path);

        assertEquals(138, taxCollector.cell().id());
        assertEquals(new Position(10340, 138), taxCollector.position());
        assertEquals(138, taxCollector.sprite().cell());
        assertSame(taxCollector, ref.get().creature());
        assertSame(path, ref.get().path());
    }

    @Test
    void moveWithoutMapShouldBeIgnored() throws Exception {
        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);

        taxCollector.move(new Path<>(new Decoder<>(map), Collections.singletonList(new PathStep<>(map.get(138), Direction.EAST))));

        assertEquals(new Position(10340, 123), taxCollector.position());
    }

    @Test
    void loot() throws Exception {
        dataSet.pushItemTemplates();

        ItemService itemService = container.get(ItemService.class);
        TaxCollector entity = new TaxCollector(5, 1, guild.id(), new Position(10340, 123), Direction.SOUTH_WEST, 12, 45, 1, Instant.now(), 1500, 250);
        Item salt = itemService.create(284);
        Item sword = itemService.create(40);

        taxCollector = new GameTaxCollector(entity, guild, Arrays.asList(
            new TaxCollectorEntry(new TaxCollectorItem(5, 1, 284, Collections.emptyList(), 10), salt),
            new TaxCollectorEntry(new TaxCollectorItem(5, 3, 40, Collections.emptyList(), 2), sword)
        ));

        assertEquals(1500, taxCollector.experience());
        assertEquals(250, taxCollector.kamas());
        assertEquals(2, taxCollector.items().size());
        assertEquals(10 + 2 * 20, taxCollector.weight());
        assertSame(salt, taxCollector.entry(itemService.create(284)).item());
        assertNull(taxCollector.entry(itemService.create(39)));
        assertEquals(4, taxCollector.nextEntryId());
        assertThrows(UnsupportedOperationException.class, () -> taxCollector.items().clear());
    }
}
