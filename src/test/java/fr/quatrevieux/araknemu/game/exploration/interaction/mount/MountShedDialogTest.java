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

package fr.quatrevieux.araknemu.game.exploration.interaction.mount;

import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.data.living.entity.mount.MountItem;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.OpenMountShed;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.data.world.entity.environment.MountPark;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark;
import fr.quatrevieux.araknemu.game.mountpark.ParkMount;
import fr.quatrevieux.araknemu.game.mountpark.ParkMountService;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.mount.MountData;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.*;

class MountShedDialogTest extends GameBaseCase {
    private MountService service;
    private ExplorationPlayer player;
    private ScheduledExecutorService executor;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushMountParks()
            .pushItemTemplates()
            .pushExperience()
            .pushMountTemplates()
            .use(Mount.class)
            .use(MountItem.class)
        ;

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        service = container.get(MountService.class);
        service.preload(container.get(Logger.class));
        player = explorationPlayer();
        requestStack.clear();
    }

    @AfterEach
    void shutdown() {
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    private MountShedDialog open() {
        return open(new GameMountPark(new MountPark(10300, 5, 10, 5000, 250, new int[] {250, 251}), null, null));
    }

    private MountShedDialog open(GameMountPark park) {
        MountShedDialog dialog = new MountShedDialog(player, service, container.get(ParkMountService.class), park);
        player.interactions().start(dialog);

        return dialog;
    }

    private GameMount inShed() {
        GameMount mount = service.create(player.player(), 18, false);
        mount.entity().setLocation(Mount.LOCATION_SHED);
        service.save(mount);

        return mount;
    }

    @Test
    void start() {
        GameMount mount = inShed();

        open();

        requestStack.assertLast("ECK16|" + MountData.serialize(mount) + "~");
    }

    @Test
    void startEmpty() {
        open();

        requestStack.assertLast("ECK16|~");
    }

    @Test
    void leave() {
        MountShedDialog dialog = open();

        dialog.leave();

        assertFalse(player.interactions().interacting());
        requestStack.assertLast("EVa");
    }

    @Test
    void invalidAction() {
        assertFalse(open().move('x', 1));
    }

    @Test
    void fromCertificate() {
        GameMount mount = service.create(player.player(), 18, false);
        InventoryEntry entry = player.inventory().add(service.certificate(mount, player.player()));
        MountShedDialog dialog = open();

        assertFalse(dialog.move(MountShedDialog.FROM_CERTIFICATE, 404));
        assertTrue(dialog.move(MountShedDialog.FROM_CERTIFICATE, entry.id()));
        requestStack.assertLast("Ee+" + MountData.serialize(service.find(mount.id())));
    }

    @Test
    void toCertificate() {
        GameMount mount = inShed();
        MountShedDialog dialog = open();

        assertFalse(dialog.move(MountShedDialog.TO_CERTIFICATE, 404));
        assertTrue(dialog.move(MountShedDialog.TO_CERTIFICATE, mount.id()));
        requestStack.assertLast("Ee-" + mount.id());
        assertTrue(player.inventory().stream().anyMatch(entry -> entry.templateId() == 7817));
    }

    @Test
    void equipAndUnequip() {
        GameMount mount = inShed();
        MountShedDialog dialog = open();

        assertFalse(dialog.move(MountShedDialog.EQUIP, 404));
        assertFalse(dialog.move(MountShedDialog.UNEQUIP, mount.id()));
        assertTrue(dialog.move(MountShedDialog.EQUIP, mount.id()));
        requestStack.assertOne("Ee-" + mount.id());
        requestStack.assertOne("Rx0");
        assertEquals(mount.id(), player.player().mount().id());

        GameMount other = inShed();
        assertFalse(dialog.move(MountShedDialog.EQUIP, other.id()));
        requestStack.assertLast("ReE+");

        assertFalse(dialog.move(MountShedDialog.UNEQUIP, other.id()));
        assertTrue(dialog.move(MountShedDialog.UNEQUIP, mount.id()));
        requestStack.assertOne("Re-");
        assertNull(player.player().mount());
    }

    @Test
    void unequipWithItemsInInventory() {
        GameMount mount = inShed();
        MountShedDialog dialog = open();
        dialog.move(MountShedDialog.EQUIP, mount.id());

        dataSet.push(new MountItem(mount.id(), mount.entity().serverId(), 1, 39, java.util.Collections.emptyList(), 1));

        assertFalse(dialog.move(MountShedDialog.UNEQUIP, mount.id()));
        requestStack.assertLast("ReE-");
        assertNotNull(player.player().mount());
    }

    @Test
    void free() {
        GameMount mount = inShed();
        MountShedDialog dialog = open();

        assertFalse(dialog.move(MountShedDialog.FREE, 404));
        assertTrue(dialog.move(MountShedDialog.FREE, mount.id()));
        requestStack.assertLast("Ee-" + mount.id());
        assertNull(service.find(mount.id()));
    }

    @Test
    void cannotMoveMountOfOtherPlayer() throws Exception {
        GameMount mount = service.create(makeOtherPlayer(), 18, false);
        mount.entity().setLocation(Mount.LOCATION_SHED);
        service.save(mount);

        assertFalse(open().move(MountShedDialog.EQUIP, mount.id()));
    }

    @Test
    void skill() throws Exception {
        executor = Executors.newSingleThreadScheduledExecutor();
        OpenMountShed skill = new OpenMountShed(container.get(MountParkService.class), service, container.get(ParkMountService.class), container.get(fr.quatrevieux.araknemu.game.mount.MountBreedingService.class));
        dataSet.use(fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner.class).use(fr.quatrevieux.araknemu.data.living.entity.guild.Guild.class);
        container.get(MountParkService.class).init(container.get(Logger.class));
        InteractiveObjectTemplate template = new InteractiveObjectTemplate(6763, "Enclos", new int[] {175, 177, 178, 176}, 0, 0, 0);

        assertEquals(175, skill.id());

        // Public park
        assertTrue(skill.start(player, new InteractiveObject(player.map().get(200), template, executor)));
        assertTrue(player.interactions().get(MountShedDialog.class) != null);

        // Busy
        assertFalse(skill.start(player, new InteractiveObject(player.map().get(200), template, executor)));
        player.interactions().get(MountShedDialog.class).leave();

        // Not a park
        player.changeMap(container.get(fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService.class).load(10340), 200);
        assertFalse(skill.start(player, new InteractiveObject(player.map().get(200), template, executor)));
    }

    @Test
    void skillWithDishonor() throws Exception {
        executor = Executors.newSingleThreadScheduledExecutor();
        OpenMountShed skill = new OpenMountShed(container.get(MountParkService.class), service, container.get(ParkMountService.class), container.get(fr.quatrevieux.araknemu.game.mount.MountBreedingService.class));
        dataSet.use(fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner.class).use(fr.quatrevieux.araknemu.data.living.entity.guild.Guild.class);
        container.get(MountParkService.class).init(container.get(Logger.class));
        InteractiveObjectTemplate template = new InteractiveObjectTemplate(6763, "Enclos", new int[] {175, 177, 178, 176}, 0, 0, 0);

        player.player().properties().alignment().change(fr.quatrevieux.araknemu.data.constant.Alignment.BONTARIAN);
        player.player().properties().alignment().addDishonor(5);
        requestStack.clear();

        assertFalse(skill.start(player, new InteractiveObject(player.map().get(200), template, executor)));
        assertFalse(player.interactions().interacting());
        requestStack.assertLast(fr.quatrevieux.araknemu.network.game.out.info.Error.dishonored());

        // Below the sanction, the shed opens
        player.player().properties().alignment().removeDishonor(1);
        assertTrue(skill.start(player, new InteractiveObject(player.map().get(200), template, executor)));
    }

    @Test
    void toParkAndBackToShed() {
        GameMount mount = inShed();
        MountShedDialog dialog = open();
        int spriteId = Sprite.Type.MOUNT_PARK.toSpriteId(mount.id());

        assertTrue(dialog.moveInPark(MountShedDialog.TO_PARK, mount.id()));
        requestStack.assertOne("Ee-" + mount.id());
        requestStack.assertOne("Ef+" + MountData.serialize(mount));
        assertTrue(player.map().has(spriteId));
        assertTrue(player.map().creature(spriteId).cell().id() == 250 || player.map().creature(spriteId).cell().id() == 251);

        GameMount stored = service.find(mount.id());
        assertEquals(Mount.LOCATION_PARK, stored.entity().location());
        assertEquals(10300, stored.entity().parkMapId());

        // Listed in the park part of the dialog
        dialog.leave();
        requestStack.clear();
        dialog = open();
        requestStack.assertLast("ECK16|~" + MountData.serialize(mount));

        // Already in park
        assertFalse(dialog.moveInPark(MountShedDialog.TO_PARK, mount.id()));

        assertTrue(dialog.moveInPark(MountShedDialog.TO_SHED, mount.id()));
        requestStack.assertOne("Ef-" + mount.id());
        assertFalse(player.map().has(spriteId));
        assertEquals(Mount.LOCATION_SHED, service.find(mount.id()).entity().location());
        assertEquals(0, service.find(mount.id()).entity().parkMapId());

        assertFalse(dialog.moveInPark(MountShedDialog.TO_SHED, mount.id()));
        assertFalse(dialog.moveInPark('x', mount.id()));
    }

    @Test
    void freeInPark() {
        GameMount mount = inShed();
        MountShedDialog dialog = open();

        assertTrue(dialog.moveInPark(MountShedDialog.TO_PARK, mount.id()));
        assertTrue(dialog.moveInPark(MountShedDialog.FREE_IN_PARK, mount.id()));

        requestStack.assertLast("Ef-" + mount.id());
        assertNull(service.find(mount.id()));
        assertFalse(player.map().has(Sprite.Type.MOUNT_PARK.toSpriteId(mount.id())));
    }

    @Test
    void parkFull() {
        GameMount mount = inShed();
        GameMount other = inShed();
        MountShedDialog dialog = open(new GameMountPark(new MountPark(10300, 1, 10, 5000, 250, new int[0]), null, null));

        assertTrue(dialog.moveInPark(MountShedDialog.TO_PARK, mount.id()));
        assertEquals(250, player.map().creature(Sprite.Type.MOUNT_PARK.toSpriteId(mount.id())).cell().id());
        assertFalse(dialog.moveInPark(MountShedDialog.TO_PARK, other.id()));
    }

    @Test
    void cannotTakeMountOfOtherPlayerFromPark() throws Exception {
        GameMount mount = inShed();
        MountShedDialog dialog = open();
        assertTrue(dialog.moveInPark(MountShedDialog.TO_PARK, mount.id()));
        dialog.leave();

        player = makeOtherExplorationPlayer();
        player.changeMap(container.get(fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService.class).load(10300), 200);
        dialog = open();

        assertFalse(dialog.moveInPark(MountShedDialog.TO_SHED, mount.id()));
        assertFalse(dialog.moveInPark(MountShedDialog.FREE_IN_PARK, mount.id()));
    }

    @Test
    void parkMountSummaries() throws Exception {
        GameMount mount = service.create(player.player(), 18, false);
        mount.entity().setName("Bob");
        mount.entity().setLocation(Mount.LOCATION_PARK);
        mount.entity().setParkMapId(10300);
        service.save(mount);

        ParkMountService parkService = new ParkMountService(
            service,
            container.get(fr.quatrevieux.araknemu.data.living.repository.mount.MountRepository.class),
            container.get(fr.quatrevieux.araknemu.data.living.repository.player.PlayerRepository.class),
            container.get(fr.quatrevieux.araknemu.data.world.repository.environment.MountParkRepository.class),
            container.get(fr.quatrevieux.araknemu.game.mountpark.ParkItemService.class),
            container.get(fr.quatrevieux.araknemu.game.mount.MountBreedingService.class),
            container.get(fr.quatrevieux.araknemu.game.GameConfiguration.class)
        );

        assertTrue(parkService.summaries(4217).isEmpty());

        // Map not loaded
        fr.quatrevieux.araknemu.game.mountpark.ParkMountSummary summary = parkService.summaries(10300).get(0);
        assertEquals(1, parkService.summaries(10300).size());
        assertEquals(18, summary.modelId());
        assertEquals("Bob", summary.name());
        assertEquals(player.player().id(), summary.ownerId());
        assertEquals(player.player().name(), summary.ownerName());

        parkService.listeners()[0].on(new MapLoaded(player.map()));

        summary = parkService.summaries(10300).get(0);
        assertEquals(1, parkService.summaries(10300).size());
        assertEquals(18, summary.modelId());
        assertEquals("Bob", summary.name());
        assertEquals(player.player().name(), summary.ownerName());
    }

    @Test
    void storedMountsAreDisplayedWhenTheMapIsLoaded() throws Exception {
        GameMount mount = service.create(player.player(), 18, false);
        mount.entity().setName("Bob");
        mount.entity().setLocation(Mount.LOCATION_PARK);
        mount.entity().setParkMapId(10300);
        service.save(mount);

        ParkMountService parkService = new ParkMountService(
            service,
            container.get(fr.quatrevieux.araknemu.data.living.repository.mount.MountRepository.class),
            container.get(fr.quatrevieux.araknemu.data.living.repository.player.PlayerRepository.class),
            container.get(fr.quatrevieux.araknemu.data.world.repository.environment.MountParkRepository.class),
            container.get(fr.quatrevieux.araknemu.game.mountpark.ParkItemService.class),
            container.get(fr.quatrevieux.araknemu.game.mount.MountBreedingService.class),
            container.get(fr.quatrevieux.araknemu.game.GameConfiguration.class)
        );

        parkService.listeners()[0].on(new MapLoaded(player.map()));

        int spriteId = Sprite.Type.MOUNT_PARK.toSpriteId(mount.id());
        ParkMount parkMount = (ParkMount) player.map().creature(spriteId);

        assertTrue(parkMount.cell().id() == 250 || parkMount.cell().id() == 251);
        assertEquals(1, parkService.byOwner(player.player(), 10300).size());
        assertEquals(parkMount.cell().id() + ";1;0;" + spriteId + ";Bob;-9;7002^100;" + player.player().name() + ";1;18", parkMount.sprite().toString());

        // Loaded only once
        parkService.listeners()[0].on(new MapLoaded(player.map()));
        assertEquals(1, parkService.byMap(10300).size());
    }
}
