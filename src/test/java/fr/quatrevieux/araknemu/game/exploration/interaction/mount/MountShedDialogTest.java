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
        MountShedDialog dialog = new MountShedDialog(player, service);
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
        OpenMountShed skill = new OpenMountShed(container.get(MountParkService.class), service);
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
}
