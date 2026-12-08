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

package fr.quatrevieux.araknemu.game.handler.mount;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.data.living.entity.mount.MountItem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.mount.MountShedDialog;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.mount.MountExperience;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import fr.quatrevieux.araknemu.network.game.in.mount.CastrateMountRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.FreeMountRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.MountDetailsRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.MountXpPercentRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.RenameMountRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.RideMountRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.ShedMovementRequest;
import fr.quatrevieux.araknemu.network.game.out.mount.MountData;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MountHandlersTest extends GameBaseCase {
    private MountService service;
    private ExplorationPlayer player;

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

    private GameMount equipped() {
        GameMount mount = service.create(player.player(), 18, false);
        service.addExperience(mount, MountExperience.min(50));
        service.equip(player.player(), mount);

        return mount;
    }

    @Test
    void showDetails() throws Exception {
        GameMount mount = service.create(player.player(), 18, false);

        assertThrows(ErrorPacket.class, () -> new ShowMountDetails(service).handle(session, new MountDetailsRequest(404)));

        new ShowMountDetails(service).handle(session, new MountDetailsRequest(mount.id()));
        requestStack.assertLast("Rd" + MountData.serialize(mount));
        assertEquals(MountDetailsRequest.class, new ShowMountDetails(service).packet());
    }

    @Test
    void ride() throws Exception {
        assertThrows(ErrorPacket.class, () -> new RideMount(service).handle(session, new RideMountRequest()));

        equipped();

        ErrorPacket error = assertThrows(ErrorPacket.class, () -> new RideMount(service).handle(session, new RideMountRequest()));
        assertEquals("ReEr", error.packet().toString());

        player.player().properties().experience().add(
            container.get(PlayerExperienceService.class).byLevel(60).experience() - player.player().properties().experience().current()
        );

        new RideMount(service).handle(session, new RideMountRequest());
        assertTrue(player.player().riding());

        new RideMount(service).handle(session, new RideMountRequest());
        assertFalse(player.player().riding());
        assertEquals(RideMountRequest.class, new RideMount(service).packet());
    }

    @Test
    void rename() throws Exception {
        assertThrows(ErrorPacket.class, () -> new RenameMount(service).handle(session, new RenameMountRequest("Rapide")));

        GameMount mount = equipped();

        new RenameMount(service).handle(session, new RenameMountRequest("Ra:pi;de|"));
        requestStack.assertLast("RnRapide");
        assertEquals("Rapide", service.find(mount.id()).name());

        assertThrows(ErrorPacket.class, () -> new RenameMount(service).handle(session, new RenameMountRequest("abcdefghijklmnopqrstuvwxyz")));
        assertEquals(RenameMountRequest.class, new RenameMount(service).packet());
    }

    @Test
    void xpPercent() throws Exception {
        assertThrows(ErrorPacket.class, () -> new SetMountXpPercent(service).handle(session, new MountXpPercentRequest(10)));

        GameMount mount = equipped();

        new SetMountXpPercent(service).handle(session, new MountXpPercentRequest(30));
        requestStack.assertLast("Rx30");
        assertEquals(30, service.find(mount.id()).entity().xpPercent());

        new SetMountXpPercent(service).handle(session, new MountXpPercentRequest(150));
        requestStack.assertLast("Rx90");

        new SetMountXpPercent(service).handle(session, new MountXpPercentRequest(-5));
        requestStack.assertLast("Rx0");
        assertEquals(MountXpPercentRequest.class, new SetMountXpPercent(service).packet());
    }

    @Test
    void free() throws Exception {
        assertThrows(ErrorPacket.class, () -> new FreeMount(service).handle(session, new FreeMountRequest()));

        GameMount mount = equipped();

        new FreeMount(service).handle(session, new FreeMountRequest());
        requestStack.assertLast("Re-");
        assertNull(service.find(mount.id()));
        assertEquals(FreeMountRequest.class, new FreeMount(service).packet());
    }

    @Test
    void castrate() throws Exception {
        assertThrows(ErrorPacket.class, () -> new CastrateMount(service).handle(session, new CastrateMountRequest()));

        GameMount mount = equipped();

        new CastrateMount(service).handle(session, new CastrateMountRequest());
        assertTrue(service.find(mount.id()).entity().castrated());
        requestStack.assertLast("Re+" + MountData.serialize(mount));
        assertEquals(CastrateMountRequest.class, new CastrateMount(service).packet());
    }

    @Test
    void moveShedMount() throws Exception {
        GameMount mount = service.create(player.player(), 18, false);
        mount.entity().setLocation(Mount.LOCATION_SHED);
        service.save(mount);

        player.interactions().start(new MountShedDialog(player, service, container.get(fr.quatrevieux.araknemu.game.mountpark.ParkMountService.class), new fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark(new fr.quatrevieux.araknemu.data.world.entity.environment.MountPark(10300, 5, 10, 5000), null, null)));

        assertThrows(ErrorPacket.class, () -> new MoveShedMount().handle(session, new ShedMovementRequest('g', 404)));

        new MoveShedMount().handle(session, new ShedMovementRequest('g', mount.id()));
        assertEquals(mount.id(), player.player().mount().id());
        assertEquals(ShedMovementRequest.class, new MoveShedMount().packet());
    }
}
