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
import fr.quatrevieux.araknemu.data.living.entity.conquest.ConquestVillageOwner;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.living.repository.conquest.ConquestVillageOwnerRepository;
import fr.quatrevieux.araknemu.data.living.repository.conquest.PrismRepository;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.data.world.entity.environment.area.SubArea;
import fr.quatrevieux.araknemu.data.world.repository.conquest.ConquestVillageRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Duration;
import java.time.Instant;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConquestServiceTest extends GameBaseCase {
    private ConquestService service;
    private AreaService areaService;
    private PrismRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushAreas();
        dataSet.pushSubArea(new SubArea(1, 0, "Port de Madrestam", true, Alignment.NONE));
        dataSet.pushSubArea(new SubArea(2, 0, "La montagne des Craqueleurs", true, Alignment.NEUTRAL));
        dataSet.pushSubArea(new SubArea(3, 0, "Le champ des Ingalsses", true, Alignment.BONTARIAN));
        dataSet.pushSubArea(new SubArea(4, 0, "La forêt d'Amakna", true, Alignment.BRAKMARIAN));
        dataSet.pushSubArea(new SubArea(440, 45, "Pitons rocheux", false, Alignment.NONE));
        // Conquerable for the test : the maps 10340 and 10342 of this subarea have fight places
        dataSet.pushSubArea(new SubArea(449, 45, "Cimetière", true, Alignment.NONE, new int[] {3, 454}));
        dataSet.pushSubArea(new SubArea(454, 46, "Plaines herbeuses", true, Alignment.NONE));
        dataSet.pushMaps().use(Prism.class, ConquestVillage.class, ConquestVillageOwner.class);

        areaService = container.get(AreaService.class);
        areaService.preload(container.get(Logger.class));
        repository = container.get(PrismRepository.class);

        service = new ConquestService(repository, container.get(ConquestVillageRepository.class), container.get(ConquestVillageOwnerRepository.class), areaService, container.get(PlayerService.class), container.get(ExplorationMapService.class), configuration, container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class));
    }

    @Test
    void name() {
        assertEquals("conquest", service.name());
    }

    @Test
    void preload() {
        repository.add(new Prism(-1, configuration.id(), Alignment.BRAKMARIAN, 454, new Position(10540, 123), Instant.now()));
        repository.add(new Prism(-1, configuration.id() + 1, Alignment.BONTARIAN, 1, new Position(10340, 123), Instant.now()));
        repository.add(new Prism(-1, configuration.id(), Alignment.BONTARIAN, 404, new Position(10340, 123), Instant.now()));

        service.preload(container.get(Logger.class));

        assertEquals(Alignment.BRAKMARIAN, areaService.get(454).alignment());
        assertEquals(Alignment.BRAKMARIAN, service.prism(areaService.get(454)).alignment());

        // The prism of the other server is not loaded
        assertEquals(Alignment.NONE, areaService.get(1).alignment());
        assertNull(service.prism(areaService.get(1)));
    }

    @Test
    void placeAndRemove() throws Exception {
        gamePlayer(true);
        requestStack.clear();

        ExplorationSubArea subArea = areaService.get(454);
        Prism prism = service.place(subArea, Alignment.BONTARIAN, new Position(10540, 123), 1);

        assertEquals(Alignment.BONTARIAN, subArea.alignment());
        assertEquals(Alignment.NONE, subArea.defaultAlignment());
        assertSame(prism, service.prism(subArea));
        assertEquals(configuration.id(), prism.serverId());
        assertEquals(454, prism.subAreaId());
        assertEquals(new Position(10540, 123), prism.position());
        assertTrue(repository.has(prism));
        requestStack.assertLast("am454|1|0");

        assertTrue(service.remove(subArea));

        assertEquals(Alignment.NONE, subArea.alignment());
        assertNull(service.prism(subArea));
        assertFalse(repository.has(prism));
        requestStack.assertLast("am454|-1|0");

        assertFalse(service.remove(subArea));
    }

    @Test
    void placeInvalid() {
        ExplorationSubArea subArea = areaService.get(454);

        assertThrows(IllegalArgumentException.class, () -> service.place(areaService.get(440), Alignment.BONTARIAN, new Position(10300, 123), 1));
        assertThrows(IllegalArgumentException.class, () -> service.place(subArea, Alignment.NEUTRAL, new Position(10540, 123), 1));
        assertThrows(IllegalArgumentException.class, () -> service.place(subArea, Alignment.MERCENARY, new Position(10540, 123), 1));
        assertThrows(IllegalArgumentException.class, () -> service.place(subArea, Alignment.NONE, new Position(10540, 123), 1));

        service.place(subArea, Alignment.BONTARIAN, new Position(10540, 123), 1);
        assertThrows(IllegalArgumentException.class, () -> service.place(subArea, Alignment.BRAKMARIAN, new Position(10540, 124), 1));
        assertEquals(Alignment.BONTARIAN, subArea.alignment());
    }

    @Test
    void conquestableSubAreas() {
        assertEquals(
            "1,2,3,4,449,454",
            service.conquestableSubAreas().stream().map(s -> Integer.toString(s.id())).sorted().collect(Collectors.joining(","))
        );
    }

    @Test
    void owned() {
        // The subarea 3 is Bontarian by default
        assertEquals(1, service.owned(Alignment.BONTARIAN));
        assertEquals(1, service.owned(Alignment.BRAKMARIAN));

        service.place(areaService.get(454), Alignment.BONTARIAN, new Position(10540, 123), 1);

        assertEquals(2, service.owned(Alignment.BONTARIAN));
        assertEquals(1, service.owned(Alignment.BRAKMARIAN));
    }

    @Test
    void possibleWithoutVillages() {
        assertEquals(0, service.ownedVillages(Alignment.BONTARIAN));
        assertEquals(0, service.possible(Alignment.BONTARIAN));
    }

    @Test
    void preloadVillagesWithDefaultOwner() throws Exception {
        pushVillages();

        service.preload(container.get(Logger.class));

        assertEquals(2, service.villages().size());
        assertEquals(601, service.villages().iterator().next().id());

        Village village = service.village(areaService.get(600));

        assertEquals(601, village.id());
        assertSame(village, service.village(areaService.get(601)));
        assertSame(areaService.get(601), village.prismRoom());
        assertEquals(2, village.subAreas().size());
        assertEquals(Alignment.BONTARIAN, village.owner());
        assertFalse(village.doorOpen());
        assertFalse(village.prismRoomOpen());
        assertNull(service.village(areaService.get(454)));

        // The subareas of the village take the alignment of the owner
        assertEquals(Alignment.BONTARIAN, areaService.get(600).alignment());
        assertEquals(Alignment.BONTARIAN, areaService.get(601).alignment());

        // A neutral village keeps the default alignment of its subareas
        assertEquals(Alignment.NEUTRAL, service.village(areaService.get(603)).owner());
        assertEquals(Alignment.NONE, areaService.get(603).alignment());

        assertEquals(1, service.ownedVillages(Alignment.BONTARIAN));
        assertEquals(0, service.ownedVillages(Alignment.BRAKMARIAN));
        assertEquals(17, service.possible(Alignment.BONTARIAN));
        assertEquals(0, service.possible(Alignment.BRAKMARIAN));
        assertEquals(0, service.possible(Alignment.NEUTRAL));

        // The default owners are saved
        assertEquals(2, container.get(ConquestVillageOwnerRepository.class).byServer(configuration.id()).size());
    }

    @Test
    void preloadVillagesWithSavedOwner() throws Exception {
        pushVillages();
        dataSet.push(new ConquestVillageOwner(configuration.id(), 601, Alignment.BRAKMARIAN, Instant.now()));
        dataSet.push(new ConquestVillageOwner(configuration.id() + 1, 603, Alignment.BONTARIAN, Instant.now()));

        service.preload(container.get(Logger.class));

        assertEquals(Alignment.BRAKMARIAN, service.village(areaService.get(600)).owner());
        assertEquals(Alignment.BRAKMARIAN, areaService.get(600).alignment());

        // The owner of the other server is ignored
        assertEquals(Alignment.NEUTRAL, service.village(areaService.get(603)).owner());
        assertEquals(2, container.get(ConquestVillageOwnerRepository.class).byServer(configuration.id()).size());
    }

    @Test
    void preloadVillageWithoutPrismRoom() throws Exception {
        dataSet.pushSubArea(new SubArea(600, 0, "Village", false, Alignment.NONE));
        areaService.preload(container.get(Logger.class));
        dataSet.pushConquestVillage(new ConquestVillage(650, new int[] {600, 404}, new Position(10540, 123), Alignment.BONTARIAN));

        service.preload(container.get(Logger.class));

        assertTrue(service.villages().isEmpty());
        assertNull(service.village(areaService.get(600)));
    }

    @Test
    void changeVillageOwner() throws Exception {
        pushVillages();
        service.preload(container.get(Logger.class));
        gamePlayer(true);
        requestStack.clear();

        Village village = service.village(areaService.get(600));

        service.changeVillageOwner(village, Alignment.BRAKMARIAN);

        assertEquals(Alignment.BRAKMARIAN, village.owner());
        assertEquals(Alignment.BRAKMARIAN, areaService.get(600).alignment());
        assertEquals(Alignment.BRAKMARIAN, areaService.get(601).alignment());
        assertEquals(1, service.ownedVillages(Alignment.BRAKMARIAN));
        assertEquals(0, service.ownedVillages(Alignment.BONTARIAN));
        assertEquals(Alignment.BRAKMARIAN, container.get(ConquestVillageOwnerRepository.class).get(new ConquestVillageOwner(configuration.id(), 601, Alignment.NONE, Instant.EPOCH)).alignment());
        requestStack.assertAll("am600|2|0", "am601|2|0");

        service.changeVillageOwner(village, Alignment.NEUTRAL);

        assertEquals(Alignment.NEUTRAL, village.owner());
        assertEquals(Alignment.NONE, areaService.get(600).alignment());

        assertThrows(IllegalArgumentException.class, () -> service.changeVillageOwner(village, Alignment.MERCENARY));
        assertThrows(IllegalArgumentException.class, () -> service.changeVillageOwner(village, Alignment.NONE));
    }

    @Test
    void placeDisplaysThePrismOnItsMap() throws Exception {
        ExplorationMap map = container.get(ExplorationMapService.class).load(10540);
        Prism prism = service.place(areaService.get(454), Alignment.BONTARIAN, new Position(10540, 123), 1);
        int spriteId = Sprite.Type.PRISM.toSpriteId(prism.id());

        assertTrue(map.has(spriteId));
        assertEquals("123;1;0;" + spriteId + ";1111;-10;8101^100;1;1;1", map.creature(spriteId).sprite().toString());

        service.remove(areaService.get(454));

        assertFalse(map.has(spriteId));
    }

    @Test
    void preloadDisplaysThePrismWhenTheMapIsLoaded() throws Exception {
        Prism prism = repository.add(new Prism(-1, configuration.id(), Alignment.BRAKMARIAN, 454, new Position(10540, 123), Instant.now()));

        service.preload(container.get(Logger.class));

        ExplorationMap map = container.get(ExplorationMapService.class).load(10540);
        int spriteId = Sprite.Type.PRISM.toSpriteId(prism.id());

        assertFalse(map.has(spriteId));

        for (Listener listener : service.listeners()) {
            if (listener.event() == MapLoaded.class) {
                listener.on(new MapLoaded(map));
            }
        }

        assertTrue(map.has(spriteId));
        assertEquals("123;1;0;" + spriteId + ";1112;-10;8100^100;1;1;2", map.creature(spriteId).sprite().toString());
    }

    @Test
    void placeFromItem() throws Exception {
        ExplorationPlayer player = prismPlacer(Alignment.BONTARIAN);
        player.player().properties().alignment().addHonor(3000);
        int grade = player.player().properties().alignment().grade();

        assertTrue(service.placeFromItem(player));

        Prism prism = service.prism(areaService.get(449));

        assertEquals(Alignment.BONTARIAN, prism.alignment());
        assertEquals(player.position(), prism.position());
        assertTrue(grade > 1);
        assertEquals(grade, prism.grade());
        assertTrue(player.map().creature(Sprite.Type.PRISM.toSpriteId(prism.id())).sprite().toString().endsWith(";" + prism.grade() + ";1"));
        assertEquals(Alignment.BONTARIAN, areaService.get(449).alignment());
        assertTrue(player.map().has(Sprite.Type.PRISM.toSpriteId(prism.id())));
    }

    @Test
    void placeFromItemNotAligned() throws Exception {
        ExplorationPlayer player = prismPlacer(Alignment.BONTARIAN);
        player.player().properties().alignment().change(Alignment.MERCENARY);
        requestStack.clear();

        assertFalse(service.placeFromItem(player));
        requestStack.assertLast(Error.cantPlacePrismInSubArea());
        assertNull(service.prism(areaService.get(449)));
    }

    @Test
    void placeFromItemWithDishonor() throws Exception {
        ExplorationPlayer player = prismPlacer(Alignment.BONTARIAN);
        player.player().properties().alignment().addDishonor(1);
        requestStack.clear();

        assertFalse(service.placeFromItem(player));
        requestStack.assertLast(Error.cantPlacePrismInSubArea());
    }

    @Test
    void placeFromItemPvpEnabledRecently() throws Exception {
        ExplorationPlayer player = prismPlacer(Alignment.BONTARIAN);
        pvpEnabledSince(player, Duration.ofMinutes(4));

        assertFalse(service.placeFromItem(player));
        requestStack.assertLast(Error.prismRequiresWings());

        player.player().properties().alignment().disablePvp();
        requestStack.clear();

        assertFalse(service.placeFromItem(player));
        requestStack.assertLast(Error.prismRequiresWings());
    }

    @Test
    void placeFromItemWithoutFightPlaces() throws Exception {
        ExplorationPlayer player = prismPlacer(Alignment.BONTARIAN);
        player.changeMap(container.get(ExplorationMapService.class).load(10540), 123);
        requestStack.clear();

        assertFalse(service.placeFromItem(player));
        requestStack.assertLast(Error.cantPlacePrismOnMap());
        assertNull(service.prism(areaService.get(454)));
    }

    @Test
    void placeFromItemAlreadyPrism() throws Exception {
        ExplorationPlayer player = prismPlacer(Alignment.BONTARIAN);
        service.place(areaService.get(449), Alignment.BRAKMARIAN, new Position(10340, 200), 1);
        requestStack.clear();

        assertFalse(service.placeFromItem(player));
        requestStack.assertLast(Error.prismAlreadyInSubArea());
        assertEquals(Alignment.BRAKMARIAN, service.prism(areaService.get(449)).alignment());
    }

    @Test
    void placeFromItemWithoutAlliedNeighbour() throws Exception {
        // The neighbour 3 of the subarea 449 is bontarian
        ExplorationPlayer player = prismPlacer(Alignment.BRAKMARIAN);

        assertFalse(service.placeFromItem(player));
        requestStack.assertLast(Error.cantPlacePrismInSubArea());
    }

    @Test
    void placeFromItemNeighbourAlliedRecently() throws Exception {
        // The neighbour 454 is brakmarian since 1 minute
        repository.add(new Prism(-1, configuration.id(), Alignment.BRAKMARIAN, 454, new Position(10540, 123), Instant.now().minus(Duration.ofMinutes(1))));
        ExplorationPlayer player = prismPlacer(Alignment.BRAKMARIAN);

        assertFalse(service.placeFromItem(player));
        requestStack.assertLast(Error.cantPlacePrismInSubArea());
    }

    @Test
    void placeFromItemNotEnoughVillages() throws Exception {
        // The neighbour 454 is brakmarian since 10 minutes, but Brakmar has no village
        repository.add(new Prism(-1, configuration.id(), Alignment.BRAKMARIAN, 454, new Position(10540, 123), Instant.now().minus(Duration.ofMinutes(10))));
        ExplorationPlayer player = prismPlacer(Alignment.BRAKMARIAN);

        assertFalse(service.placeFromItem(player));
        requestStack.assertLast(Error.notEnoughBaseTerritories());
    }

    @Test
    void placeFromItemBalanceNotFavourable() throws Exception {
        ExplorationPlayer player = prismPlacer(Alignment.BONTARIAN);

        ExplorationPlayer enemy = makeOtherExplorationPlayer();
        enemy.player().properties().alignment().change(Alignment.BRAKMARIAN);
        enemy.player().properties().alignment().enablePvp();
        enemy.changeMap(container.get(ExplorationMapService.class).load(10342), 123);
        requestStack.clear();

        assertFalse(service.placeFromItem(player));
        requestStack.assertLast(Error.prismTooManyEnemies());
    }

    /**
     * Prepare a player which can place a prism into the subarea 449 :
     * aligned with PvP enabled since 6 minutes, on the map 10340, and its alignment owns a village
     */
    private ExplorationPlayer prismPlacer(Alignment alignment) throws Exception {
        pushVillages();
        service.preload(container.get(Logger.class));

        ExplorationPlayer player = explorationPlayer();
        player.player().properties().alignment().change(alignment);
        player.player().properties().alignment().enablePvp();
        pvpEnabledSince(player, Duration.ofMinutes(6));
        player.changeMap(container.get(ExplorationMapService.class).load(10340), 123);
        requestStack.clear();

        return player;
    }

    private void pvpEnabledSince(ExplorationPlayer player, Duration duration) throws Exception {
        Field field = PlayerAlignment.class.getDeclaredField("pvpEnabledDate");
        field.setAccessible(true);
        field.set(player.player().properties().alignment(), Instant.now().minus(duration));
    }

    private void pushVillages() throws Exception {
        dataSet.pushSubArea(new SubArea(600, 0, "Village", false, Alignment.NONE));
        dataSet.pushSubArea(new SubArea(601, 0, "Prism room", false, Alignment.NONE));
        dataSet.pushSubArea(new SubArea(602, 0, "Other village", false, Alignment.NONE));
        dataSet.pushSubArea(new SubArea(603, 0, "Other prism room", false, Alignment.NONE));
        areaService.preload(container.get(Logger.class));

        dataSet.pushConquestVillage(new ConquestVillage(603, new int[] {602, 603}, new Position(10340, 123), Alignment.NEUTRAL));
        dataSet.pushConquestVillage(new ConquestVillage(601, new int[] {600, 601}, new Position(10540, 123), Alignment.BONTARIAN));
    }

    @Test
    void balanceWithoutPlayers() {
        assertEquals(50, service.worldBalance(Alignment.BONTARIAN));
        assertEquals(50, service.territoryBalance(Alignment.BONTARIAN, areaService.get(449)));
        assertEquals(4, service.bonus(Alignment.BONTARIAN));
    }

    @Test
    void balanceWithPlayers() throws Exception {
        ExplorationPlayer bob = explorationPlayer();
        bob.player().properties().alignment().change(Alignment.BONTARIAN);
        bob.player().properties().alignment().enablePvp();
        bob.changeMap(container.get(ExplorationMapService.class).load(10340), 123);

        assertEquals(100, service.territoryBalance(Alignment.BONTARIAN, areaService.get(449)));
        assertEquals(0, service.territoryBalance(Alignment.BRAKMARIAN, areaService.get(449)));
        assertEquals(100, service.worldBalance(Alignment.BONTARIAN));
        assertEquals(0, service.worldBalance(Alignment.BRAKMARIAN));
        assertEquals(2, service.bonus(Alignment.BONTARIAN));
        assertEquals(25, service.bonus(Alignment.BRAKMARIAN));

        ExplorationPlayer other = makeOtherExplorationPlayer();
        other.player().properties().alignment().change(Alignment.BRAKMARIAN);
        other.changeMap(container.get(ExplorationMapService.class).load(10342), 123);

        // The PvP of the other player is not enabled
        assertEquals(100, service.territoryBalance(Alignment.BONTARIAN, areaService.get(449)));

        other.player().properties().alignment().enablePvp();

        assertEquals(50, service.territoryBalance(Alignment.BONTARIAN, areaService.get(449)));
        assertEquals(50, service.territoryBalance(Alignment.BRAKMARIAN, areaService.get(449)));
        assertEquals(50, service.worldBalance(Alignment.BRAKMARIAN));

        // The map 10540 has no fight places : no aggression is possible
        other.changeMap(container.get(ExplorationMapService.class).load(10540), 123);

        assertEquals(100, service.territoryBalance(Alignment.BONTARIAN, areaService.get(449)));
        assertEquals(50, service.territoryBalance(Alignment.BONTARIAN, areaService.get(454)));
    }

    @Test
    void balanceIgnoreNotAlignedPlayers() throws Exception {
        ExplorationPlayer bob = explorationPlayer();
        bob.player().properties().alignment().change(Alignment.MERCENARY);
        bob.player().properties().alignment().enablePvp();
        bob.changeMap(container.get(ExplorationMapService.class).load(10340), 123);

        assertEquals(50, service.worldBalance(Alignment.BONTARIAN));
        assertEquals(50, service.territoryBalance(Alignment.BONTARIAN, areaService.get(449)));
    }

    @Test
    void bonusFromBalance() {
        // Values from the bonus table of Dofus 1.29
        assertEquals(2, ConquestService.bonus(100));
        assertEquals(2, ConquestService.bonus(90));
        assertEquals(3, ConquestService.bonus(70));
        assertEquals(4, ConquestService.bonus(55));
        assertEquals(5, ConquestService.bonus(45));
        assertEquals(6, ConquestService.bonus(38));
        assertEquals(7, ConquestService.bonus(33));
        assertEquals(8, ConquestService.bonus(29));
        assertEquals(9, ConquestService.bonus(26));
        assertEquals(10, ConquestService.bonus(23));
        assertEquals(11, ConquestService.bonus(21));
        assertEquals(12, ConquestService.bonus(19.5));
        assertEquals(13, ConquestService.bonus(18));
        assertEquals(14, ConquestService.bonus(16.8));
        assertEquals(15, ConquestService.bonus(15.8));
        assertEquals(16, ConquestService.bonus(15));
        assertEquals(17, ConquestService.bonus(14));
        assertEquals(18, ConquestService.bonus(13.5));
        assertEquals(20, ConquestService.bonus(12.2));
        assertEquals(24, ConquestService.bonus(10));
        assertEquals(25, ConquestService.bonus(5));
        assertEquals(25, ConquestService.bonus(0));
    }

    @Test
    void rankMultiplier() {
        assertEquals(1, ConquestService.rankMultiplier(0));
        assertEquals(1, ConquestService.rankMultiplier(1));
        assertEquals(1, ConquestService.rankMultiplier(3));
        assertEquals(2, ConquestService.rankMultiplier(4));
        assertEquals(2, ConquestService.rankMultiplier(6));
        assertEquals(3, ConquestService.rankMultiplier(7));
        assertEquals(3, ConquestService.rankMultiplier(9));
        assertEquals(4, ConquestService.rankMultiplier(10));
    }

    @Test
    void canConquer() {
        assertTrue(ConquestService.canConquer(Alignment.BONTARIAN));
        assertTrue(ConquestService.canConquer(Alignment.BRAKMARIAN));
        assertFalse(ConquestService.canConquer(Alignment.NONE));
        assertFalse(ConquestService.canConquer(Alignment.NEUTRAL));
        assertFalse(ConquestService.canConquer(Alignment.MERCENARY));
    }
}
