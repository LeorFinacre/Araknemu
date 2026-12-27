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

package fr.quatrevieux.araknemu.game.player.energy;

import fr.arakne.utils.value.Colors;
import fr.arakne.utils.value.constant.Gender;
import fr.arakne.utils.value.constant.Race;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerItem;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerSpell;
import fr.quatrevieux.araknemu.data.living.entity.account.AccountContact;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.chat.ChannelType;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.ExplorationService;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.ChestService;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.handler.event.Disconnected;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import fr.quatrevieux.araknemu.game.player.sprite.GamePlayerSpriteInfo;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.DefaultCharacteristics;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.out.ServerMessage;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnergyServiceTest extends GameBaseCase {
    private EnergyService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushAreas().pushSubAreas().pushMaps();
        service = container.get(EnergyService.class);
    }

    private List<String> sent() {
        return requestStack.channel.getMessages().stream().map(Object::toString).collect(Collectors.toList());
    }

    private void assertSent(Object packet) {
        assertTrue(sent().contains(packet.toString()), "Packet " + packet + " not found in " + sent());
    }

    private void assertNotSent(Object packet) {
        assertFalse(sent().contains(packet.toString()), "Packet " + packet + " found in " + sent());
    }

    private GamePlayer loadPlayer(int mapId, int energy, Instant offlineSince) throws Exception {
        if (!session.isLogged()) {
            login();
        }

        dataSet
            .pushSpells()
            .pushRaces()
            .pushExperience()
            .use(PlayerItem.class)
            .use(PlayerSpell.class)
            .use(AccountContact.class)
        ;

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));

        Player entity = dataSet.push(new Player(
            -1, session.account().id(), session.account().serverId(), "Bob", Race.FECA, Gender.MALE, new Colors(123, 456, 789), 50,
            new DefaultCharacteristics(), new Position(mapId, 200), EnumSet.noneOf(ChannelType.class), 0, 0, 100, 0,
            new Position(mapId, 200), 0, 0, energy, offlineSince
        ));

        GamePlayer player = container.get(PlayerService.class).load(session, session.account(), entity.id());
        session.setPlayer(player);
        requestStack.clear();

        return player;
    }

    @Test
    void lose() throws Exception {
        GamePlayer player = gamePlayer(true);
        requestStack.clear();

        assertEquals(500, service.lose(player, 500));
        assertEquals(9500, player.properties().energy().current());

        assertSent(Information.energyLost(500));
        assertTrue(sent().stream().anyMatch(packet -> packet.startsWith("As") && packet.contains("|9500,10000|")));
        assertFalse(sent().stream().anyMatch(packet -> packet.startsWith("M111|")));
    }

    @Test
    void loseUnderLowThreshold() throws Exception {
        GamePlayer player = gamePlayer(true);
        player.properties().energy().remove(8000);
        requestStack.clear();

        service.lose(player, 1000);

        assertSent(Information.energyLost(1000));
        assertSent(ServerMessage.lowEnergy(1000));
    }

    @Test
    void loseAllEnergyWhileExploringShouldBecomeTomb() throws Exception {
        ExplorationPlayer player = explorationPlayer();
        requestStack.clear();

        assertEquals(10000, service.lose(player.player(), 20000));

        assertTrue(player.player().properties().energy().tomb());
        assertTrue(player.restrictions().isTomb());
        assertFalse(player.restrictions().isSlow());
        assertFalse(player.player().restrictions().canExchange());
        assertFalse(player.player().restrictions().canUseIO());
        assertFalse(player.player().restrictions().canSpeakNPC());
        assertEquals(13, player.player().spriteInfo().gfxId());

        assertSent(Information.energyLost(10000));
        assertSent(ServerMessage.tomb());
        assertNotSent(ServerMessage.lowEnergy(0));
    }

    @Test
    void loseWhenDeadShouldDoNothing() throws Exception {
        GamePlayer player = gamePlayer(true);
        player.properties().energy().remove(10000);
        requestStack.clear();

        assertEquals(0, service.lose(player, 100));
        requestStack.assertEmpty();
    }

    @Test
    void recover() throws Exception {
        GamePlayer player = gamePlayer(true);
        player.properties().energy().remove(1000);
        requestStack.clear();

        assertEquals(500, service.recover(player, 500));
        assertEquals(9500, player.properties().energy().current());
        assertSent(Information.energyRecovered(500));

        requestStack.clear();
        assertEquals(500, service.recover(player, 5000));
        assertEquals(0, service.recover(player, 5000));
        assertEquals(10000, player.properties().energy().current());
    }

    @Test
    void recoverWhenDeadShouldDoNothing() throws Exception {
        GamePlayer player = gamePlayer(true);
        player.properties().energy().remove(10000);
        requestStack.clear();

        assertEquals(0, service.recover(player, 500));
        requestStack.assertEmpty();
    }

    @Test
    void freeSoul() throws Exception {
        ExplorationPlayer player = explorationPlayer();

        assertFalse(service.freeSoul(player));

        service.lose(player.player(), 10000);
        requestStack.clear();

        assertTrue(service.freeSoul(player));
        assertTrue(player.player().properties().energy().ghost());
        assertFalse(player.restrictions().isTomb());
        assertTrue(player.restrictions().isSlow());
        assertTrue(player.restrictions().forceWalk());
        assertFalse(player.player().restrictions().canExchange());
        assertEquals(GamePlayerSpriteInfo.GHOST_GFX, player.player().spriteInfo().gfxId());

        assertSent(ServerMessage.ghost());
        assertTrue(sent().stream().anyMatch(packet -> packet.startsWith("IH")));

        assertFalse(service.freeSoul(player));
    }

    @Test
    void freeSoulShouldTeleportToNearestCemetery() throws Exception {
        setConfigValue("player.energy.cemeteries", "10340,10540");
        ExplorationPlayer player = explorationPlayer();

        service.lose(player.player(), 10000);
        service.freeSoul(player);

        assertEquals(10340, player.player().position().map());
    }

    @Test
    void freeSoulShouldTeleportToTheForcedCemetery() throws Exception {
        setConfigValue("player.energy.cemeteries", "10340,10540");
        ExplorationPlayer player = explorationPlayer();
        ExplorationMapService mapService = container.get(ExplorationMapService.class);

        EnergyService service = new EnergyService(
            container.get(GameConfiguration.class).energy(),
            mapService,
            container.get(HouseService.class),
            container.get(ChestService.class),
            ghost -> ghost == player ? mapService.load(10540) : null
        );

        service.lose(player.player(), 10000);
        service.freeSoul(player);

        assertEquals(10540, player.player().position().map());
    }

    @Test
    void phoenixesShouldBeOfTheSameWorld() throws Exception {
        setConfigValue("player.energy.phoenixMaps", "10340,10540");
        ExplorationPlayer player = explorationPlayer();

        assertEquals(service.phoenixes(), service.phoenixes(null));

        for (Phoenix phoenix : service.phoenixes(player.map())) {
            assertEquals(
                player.map().subArea().area().superarea(),
                container.get(ExplorationMapService.class).load(phoenix.mapId()).subArea().area().superarea()
            );
        }
    }

    @Test
    void resurrect() throws Exception {
        ExplorationPlayer player = explorationPlayer();

        assertFalse(service.resurrect(player));

        service.lose(player.player(), 10000);
        player.player().properties().life().set(0);
        service.freeSoul(player);
        requestStack.clear();

        assertTrue(service.resurrect(player));
        assertTrue(player.player().properties().energy().alive());
        assertEquals(1000, player.player().properties().energy().current());
        assertEquals(1, player.player().properties().life().current());
        assertFalse(player.restrictions().isSlow());
        assertFalse(player.restrictions().isTomb());
        assertTrue(player.player().restrictions().canExchange());
        assertTrue(player.player().restrictions().canUseIO());
        assertEquals(10, player.player().spriteInfo().gfxId());

        assertSent(Information.resurrected());
        assertSent("IH");
    }

    @Test
    void ghostStartingExplorationShouldBeRestricted() throws Exception {
        GamePlayer player = loadPlayer(10300, 0, null);

        assertTrue(player.properties().energy().ghost());

        player.setPosition(new Position(10300, 279));
        ExplorationPlayer exploration = container.get(ExplorationService.class).create(player);

        assertTrue(exploration.restrictions().isSlow());
        assertTrue(exploration.restrictions().forceWalk());
        assertFalse(player.restrictions().canExchange());
        assertTrue(sent().stream().anyMatch(packet -> packet.startsWith("IH")));
    }

    @Test
    void offlineRecovery() throws Exception {
        GamePlayer player = loadPlayer(10540, 5000, Instant.now().minus(Duration.ofMinutes(125)));

        assertEquals(5125, player.properties().energy().current());
        assertNull(player.properties().energy().offlineSince());

        player.dispatch(new GameJoined());

        assertSent(Information.energyRecoveredByResting(125));
        assertNotSent(ServerMessage.lowEnergy(5125));
    }

    @Test
    void offlineRecoveryInTavern() throws Exception {
        GamePlayer player = loadPlayer(1907, 1000, Instant.now().minus(Duration.ofHours(2)));

        assertEquals(2200, player.properties().energy().current());

        player.dispatch(new GameJoined());

        assertSent(Information.energyRecoveredByResting(1200));
    }

    @Test
    void offlineRecoveryShouldNotExceedMax() throws Exception {
        GamePlayer player = loadPlayer(1907, 9000, Instant.now().minus(Duration.ofDays(10)));

        assertEquals(10000, player.properties().energy().current());
    }

    @Test
    void noOfflineRecoveryWithoutDisconnectionDate() throws Exception {
        GamePlayer player = loadPlayer(10540, 1000, null);

        assertEquals(1000, player.properties().energy().current());

        player.dispatch(new GameJoined());

        assertSent(ServerMessage.lowEnergy(1000));
    }

    @Test
    void noOfflineRecoveryForGhost() throws Exception {
        GamePlayer player = loadPlayer(1907, 0, Instant.now().minus(Duration.ofHours(2)));

        assertEquals(0, player.properties().energy().current());
        assertTrue(player.properties().energy().ghost());
    }

    @Test
    void disconnectShouldSaveOfflineDate() throws Exception {
        GamePlayer player = loadPlayer(10540, 5000, null);

        player.dispatch(new Disconnected());

        Player entity = dataSet.refresh(new Player(player.id()));

        assertNotNull(entity.offlineSince());
        assertEquals(5000, entity.energy());
        assertFalse(container.get(PlayerService.class).online().contains(player));
    }

    @Test
    void phoenixesWithoutMapsShouldBeEmpty() {
        assertTrue(service.phoenixes().isEmpty());
    }
}
