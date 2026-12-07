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

package fr.quatrevieux.araknemu.game.mountpark;

import fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark;
import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountBank;
import fr.quatrevieux.araknemu.data.living.entity.account.BankItem;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner;
import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.data.living.entity.mount.MountItem;
import fr.quatrevieux.araknemu.data.living.entity.mountpark.MountParkItem;
import fr.quatrevieux.araknemu.data.living.repository.mountpark.MountParkItemRepository;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class ParkItemServiceTest extends GameBaseCase {
    private ParkItemService service;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();
        setConfigValue("guild.mountPark.minAge", "0");

        dataSet
            .pushMountParks()
            .pushExperience()
            .pushMountTemplates()
            .use(MountParkOwner.class)
            .use(MountParkItem.class)
            .use(Mount.class)
            .use(MountItem.class)
            .use(Guild.class)
            .use(GuildMember.class)
            .use(Account.class)
            .use(AccountBank.class)
            .use(BankItem.class)
        ;

        for (int id : new int[] {7590, 7605}) {
            dataSet.pushItemTemplate(new ItemTemplate(id, 93, "Abreuvoir", 1, Arrays.asList(new ItemTemplateEffectEntry(Effect.BREAKABLE_ITEM_POINTS, 100, 0, 0, "0d0+100")), 10, "", 0, "", 0));
        }

        player = explorationPlayer();

        GuildService guildService = container.get(GuildService.class);
        guildService.init(container.get(Logger.class));
        int guildId = guildService.create(player.player(), "My Guild", new GuildEmblem(1, 20, 37, 1234)).id();

        dataSet.push(new MountParkOwner(10300, configuration.id(), guildId, 1, 0));
        container.get(MountParkService.class).init(container.get(Logger.class));

        service = container.get(ParkItemService.class);
        requestStack.clear();
    }

    private Item item(int id) {
        Item item = container.get(ItemService.class).create(id);
        player.player().inventory().add(item);

        return item;
    }

    @Test
    void isBreedingItem() {
        assertTrue(service.isBreedingItem(container.get(ItemService.class).create(7590)));
    }

    @Test
    void placeAndRemove() {
        Item item = item(7590);

        assertTrue(service.place(player, item, 250));
        requestStack.assertLast("GDO+250;7590;1;100;100");
        assertEquals(1, service.byMap(10300).size());
        assertEquals(100, service.get(10300, 250).durability());
        assertEquals("GDO+250;7590;1;100;100", service.packet(10300).toString());
        assertNull(service.packet(10540));

        // Already used cell, cell outside the park
        assertFalse(service.place(player, item, 250));
        assertFalse(service.place(player, item, 300));

        // Saved
        assertTrue(container.get(MountParkItemRepository.class).has(new MountParkItem(10300, configuration.id(), 250, 0, 0, 0)));

        assertTrue(service.remove(player, 250));
        requestStack.assertOne("GDO-250");
        assertNull(service.get(10300, 250));
        assertFalse(service.remove(player, 250));
        assertFalse(container.get(MountParkItemRepository.class).has(new MountParkItem(10300, configuration.id(), 250, 0, 0, 0)));
        assertTrue(player.player().inventory().stream().anyMatch(entry -> entry.templateId() == 7590));
    }

    @Test
    void removedItemKeepsItsDurability() {
        assertTrue(service.place(player, item(7590), 250));
        service.wear(player.map(), service.get(10300, 250));
        assertTrue(service.remove(player, 250));

        InventoryEntry entry = player.player().inventory().stream().filter(e -> e.templateId() == 7590 && e.item().specials().stream().anyMatch(s -> s.arguments()[0] == 100 && s.arguments()[1] == 99 && s.arguments()[2] == 100)).findFirst().get();

        assertTrue(service.place(player, entry.item(), 251));
        assertEquals(99, service.get(10300, 251).durability());
        assertEquals(100, service.get(10300, 251).maxDurability());
    }

    @Test
    void wear() {
        service.place(player, item(7590), 250);
        service.place(player, item(7605), 251);

        service.wear(player.map(), service.get(10300, 250));
        requestStack.assertLast("GDO+250;7590;1;99;100");
        assertEquals(99, container.get(MountParkItemRepository.class).get(new MountParkItem(10300, configuration.id(), 250, 0, 0, 0)).durability());

        // Classic item
        service.wear(player.map(), service.get(10300, 251));
        assertEquals(100, service.get(10300, 251).durability());

        // Worn out
        service.get(10300, 250).setDurability(0);
        service.wear(player.map(), service.get(10300, 250));
        assertEquals(0, service.get(10300, 250).durability());
    }

    @Test
    void cannotPlaceIntoPublicPark() throws Exception {
        player.changeMap(container.get(fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService.class).load(10540), 200);

        assertFalse(service.place(player, item(7590), 250));
        requestStack.assertLast("Im192;");
    }

    @Test
    void cannotPlaceWithoutGuild() throws Exception {
        player = makeOtherExplorationPlayer();
        player.changeMap(container.get(fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService.class).load(10300), 200);

        assertFalse(service.place(player, item(7590), 250));
        assertFalse(service.remove(player, 250));
    }

    @Test
    void loadedFromDatabase() {
        container.get(MountParkItemRepository.class).add(new MountParkItem(10300, configuration.id(), 251, 7590, 50, 100));

        ParkItemService other = new ParkItemService(container.get(MountParkItemRepository.class), container.get(MountParkService.class), container.get(ItemService.class), configuration);

        assertEquals(50, other.get(10300, 251).durability());
        assertEquals(1, other.byMap(10300).size());
    }

    /**
     * Find two walkable cells of the map, the second one at east of the first one
     */
    private int walkableCell() {
        for (int cell = 100; cell < 400; ++cell) {
            if (player.map().get(cell).walkable() && player.map().get(cell + 1).walkable() && player.map().get(cell + 2).walkable() && player.map().get(cell + 15).walkable() && player.map().get(cell + 30).walkable()) {
                return cell;
            }
        }

        throw new IllegalStateException("No walkable cells");
    }

    @Test
    void mountTouchesItem() throws InterruptedException {
        int cell = walkableCell();
        container.get(MountParkItemRepository.class).add(new MountParkItem(10300, configuration.id(), cell + 2, 7590, 100, 100));

        MountService mountService = container.get(MountService.class);
        ParkMountService parkMountService = container.get(ParkMountService.class);
        GameMount mount = mountService.create(player.player(), 18, true);

        ParkMount parkMount = new ParkMount(mount, "Bob", player.map(), cell, new int[] {cell, cell + 1, cell + 2});
        requestStack.clear();

        parkMountService.move(parkMount, Direction.EAST, 3, true);

        assertEquals(cell + 1, parkMount.cell().id());
        assertEquals(1, mountService.find(mount.id()).entity().maturity());
        assertEquals(1, mountService.find(mount.id()).entity().tiredness());
        assertEquals(99, service.get(10300, cell + 2).durability());
        requestStack.assertLast("GDO+" + (cell + 2) + ";7590;1;99;100");

        // No move : the item is not used
        parkMountService.move(parkMount, Direction.EAST, 1, true);
        assertEquals(cell + 1, parkMount.cell().id());
        assertEquals(99, service.get(10300, cell + 2).durability());

        // Move of one cell, which stops in front of the item : the item is used
        parkMount.setCell(cell);
        parkMountService.move(parkMount, Direction.EAST, 1, true);
        assertEquals(cell + 1, parkMount.cell().id());
        assertEquals(98, service.get(10300, cell + 2).durability());

        // Tired mount
        parkMount.setCell(cell);
        mount.entity().setTiredness(240);
        parkMountService.move(parkMount, Direction.EAST, 3, true);
        assertEquals(98, service.get(10300, cell + 2).durability());

        // The rest animation is played when the mount is arrived
        Thread.sleep(ParkMountService.ITEM_ANIMATION_MARGIN + 800);
        requestStack.assertLast("eUK" + parkMount.id() + "|19");
    }

    @Test
    void mountMoves() {
        int cell = walkableCell();
        MountService mountService = container.get(MountService.class);
        ParkMountService parkMountService = container.get(ParkMountService.class);
        GameMount mount = mountService.create(player.player(), 18, true);

        ParkMount parkMount = new ParkMount(mount, "Bob", player.map(), cell, new int[] {cell, cell + 1});
        player.map().add(parkMount);
        requestStack.clear();

        // Opposite of west : east, stopped at the limit of the park
        parkMountService.move(parkMount, Direction.WEST, 3, false);
        assertEquals(cell + 1, parkMount.cell().id());
        // The start cell is kept in the encoded path : west start step, then east steps to the target
        requestStack.assertLast("GA;1;" + parkMount.id() + ";" + Direction.WEST.toChar() + fr.arakne.utils.encoding.Base64.encode(cell, 2) + Direction.EAST.toChar() + fr.arakne.utils.encoding.Base64.encode(cell + 1, 2));

        // Outside the park
        requestStack.clear();
        parkMountService.move(parkMount, Direction.EAST, 3, true);
        assertEquals(cell + 1, parkMount.cell().id());
        requestStack.assertEmpty();

        // Random moves stay in the park
        for (int i = 0; i < 20; ++i) {
            parkMountService.moveAll();
            assertTrue(parkMount.cell().id() == cell || parkMount.cell().id() == cell + 1);
        }
    }

    @Test
    void emotesMoveAllTheMountsOfThePark() {
        int cell = walkableCell();
        MountService mountService = container.get(MountService.class);
        ParkMountService parkMountService = container.get(ParkMountService.class);
        fr.quatrevieux.araknemu.game.listener.map.mountpark.MoveParkMountOnEmote listener = new fr.quatrevieux.araknemu.game.listener.map.mountpark.MoveParkMountOnEmote(parkMountService);

        GameMount mine = mountService.create(player.player(), 18, true);
        GameMount other = mountService.create(player.player(), 18, true);
        other.entity().setOwnerId(-5);

        ExplorationPlayer viewer = player;
        mine.entity().setLocation(Mount.LOCATION_SHED);
        other.entity().setLocation(Mount.LOCATION_SHED);
        mountService.save(mine);
        mountService.save(other);

        fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark park = new fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark(new fr.quatrevieux.araknemu.data.world.entity.environment.MountPark(10300, 5, 5, 0, cell, new int[0]), null, null);
        parkMountService.put(viewer.map(), park, mine, viewer.player());
        parkMountService.put(viewer.map(), park, other, viewer.player());
        viewer.changeCell(cell + 30); // Two cells in south east direction

        // Not active, or no move emote
        listener.on(new fr.quatrevieux.araknemu.game.exploration.event.EmoteChanged(viewer, fr.quatrevieux.araknemu.data.constant.Emote.BYE, false));
        listener.on(new fr.quatrevieux.araknemu.game.exploration.event.EmoteChanged(viewer, fr.quatrevieux.araknemu.data.constant.Emote.SIT, true));

        for (ParkMount parkMount : parkMountService.byMap(10300)) {
            assertEquals(cell, parkMount.cell().id());
        }

        // Bye : attract all the mounts by one cell, in south east direction
        listener.on(new fr.quatrevieux.araknemu.game.exploration.event.EmoteChanged(viewer, fr.quatrevieux.araknemu.data.constant.Emote.BYE, true));

        assertEquals(2, parkMountService.byMap(10300).size());

        for (ParkMount parkMount : parkMountService.byMap(10300)) {
            assertEquals(cell + 15, parkMount.cell().id());
        }

        // Mad : push all the mounts by one cell
        listener.on(new fr.quatrevieux.araknemu.game.exploration.event.EmoteChanged(viewer, fr.quatrevieux.araknemu.data.constant.Emote.MAD, true));

        for (ParkMount parkMount : parkMountService.byMap(10300)) {
            assertEquals(cell, parkMount.cell().id());
        }
    }

    @Test
    void itemsOfPublicParkDoNotWear() throws Exception {
        container.get(MountParkItemRepository.class).add(new MountParkItem(10540, configuration.id(), 250, 7590, 100, 100));
        fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap map = container.get(fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService.class).load(10540);

        ParkItemService other = new ParkItemService(container.get(MountParkItemRepository.class), container.get(MountParkService.class), container.get(ItemService.class), configuration);
        other.wear(map, other.get(10540, 250));

        assertEquals(100, other.get(10540, 250).durability());
        assertFalse(other.remove(player, 250));
    }

    @Test
    void mountTouchesAllTheItemsAround() {
        int cell = walkableCell();
        MountParkItemRepository repository = container.get(MountParkItemRepository.class);

        // Items placed in U around the mount : the blocking item in south east, and the items on the sides
        repository.add(new MountParkItem(10300, configuration.id(), cell + 30, 7590, 100, 100));
        repository.add(new MountParkItem(10300, configuration.id(), cell + 29, 7590, 100, 100));
        repository.add(new MountParkItem(10300, configuration.id(), cell + 1, 7590, 100, 100));

        MountService mountService = container.get(MountService.class);
        ParkMountService parkMountService = container.get(ParkMountService.class);
        GameMount mount = mountService.create(player.player(), 18, true);
        ParkMount parkMount = new ParkMount(mount, "Bob", player.map(), cell, new int[0]);

        parkMountService.move(parkMount, Direction.SOUTH_EAST, 3, true);

        assertEquals(cell + 15, parkMount.cell().id());
        assertEquals(3, mountService.find(mount.id()).entity().maturity());
        assertEquals(3, mountService.find(mount.id()).entity().tiredness());
        assertEquals(99, service.get(10300, cell + 30).durability());
        assertEquals(99, service.get(10300, cell + 29).durability());
        assertEquals(99, service.get(10300, cell + 1).durability());
    }

    @Test
    void fecundableMountsMateWhenTheyMeet() {
        int cell = walkableCell();
        MountService mountService = container.get(MountService.class);
        ParkMountService parkMountService = container.get(ParkMountService.class);
        GameMount male = mountService.create(player.player(), 18, false);
        GameMount female = mountService.create(player.player(), 18, false);

        for (GameMount mount : new GameMount[] {male, female}) {
            mount.entity().setGender(mount == male ? 0 : 1);
            mount.entity().setLevel(5);
            mount.entity().setLove(10000);
            mount.entity().setStamina(10000);
            mountService.save(mount);
        }

        ParkMount maleSprite = new ParkMount(male, "Bob", player.map(), cell, new int[0]);
        fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark park = new fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark(new fr.quatrevieux.araknemu.data.world.entity.environment.MountPark(10300, 5, 5, 0, cell + 15, new int[0]), null, null);
        parkMountService.put(player.map(), park, female, player.player());

        parkMountService.move(maleSprite, Direction.SOUTH_EAST, 3, true);

        assertEquals(cell, maleSprite.cell().id());
        assertTrue(mountService.find(female.id()).entity().fecundationDate() > 0);
        assertEquals(male.id(), mountService.find(female.id()).entity().coupleId());
        assertEquals(1, mountService.find(male.id()).entity().reproductions());
    }

    @Test
    void parkCellIsKept() {
        int cell = walkableCell();
        MountService mountService = container.get(MountService.class);
        ParkMountService parkMountService = container.get(ParkMountService.class);
        GameMount mount = mountService.create(player.player(), 18, true);

        ParkMount parkMount = new ParkMount(mount, "Bob", player.map(), cell, new int[0]);
        assertEquals(cell, mount.entity().parkCell());

        parkMountService.move(parkMount, Direction.EAST, 1, true);
        assertEquals(parkMount.cell().id(), mount.entity().parkCell());
    }

    @Test
    void showParkMountDetails() throws Exception {
        int cell = walkableCell();
        MountService mountService = container.get(MountService.class);
        ParkMountService parkMountService = container.get(ParkMountService.class);
        GameMount mount = mountService.create(player.player(), 18, true);
        fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark park = new fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark(new fr.quatrevieux.araknemu.data.world.entity.environment.MountPark(10300, 5, 5, 0, cell, new int[0]), null, null);
        parkMountService.put(player.map(), park, mount, player.player());
        requestStack.clear();

        fr.quatrevieux.araknemu.game.handler.mountpark.ShowParkMountDetails handler = new fr.quatrevieux.araknemu.game.handler.mountpark.ShowParkMountDetails(parkMountService);
        handler.handle(session, new fr.quatrevieux.araknemu.network.game.in.mountpark.ParkMountDetailsRequest(fr.quatrevieux.araknemu.game.world.creature.Sprite.Type.MOUNT_PARK.toSpriteId(mount.id())));

        requestStack.assertLast(new fr.quatrevieux.araknemu.network.game.out.mount.MountDetails(mount));

        assertThrows(fr.quatrevieux.araknemu.core.network.exception.ErrorPacket.class, () -> handler.handle(session, new fr.quatrevieux.araknemu.network.game.in.mountpark.ParkMountDetailsRequest(-1)));
    }

    @Test
    void cannotPlaceWhenParkIsFull() {
        GameMountPark park = container.get(MountParkService.class).get(10300);

        for (int i = 0; i < park.itemCapacity(); ++i) {
            container.get(MountParkItemRepository.class).add(new MountParkItem(10300, configuration.id(), 400 + i, 7590, 100, 100));
        }

        ParkItemService other = new ParkItemService(container.get(MountParkItemRepository.class), container.get(MountParkService.class), container.get(ItemService.class), configuration);
        requestStack.clear();

        assertFalse(other.place(player, item(7590), 250));
        requestStack.assertLast("Im1107;");
    }
}
