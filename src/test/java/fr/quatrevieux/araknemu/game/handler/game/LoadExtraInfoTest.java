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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.handler.game;

import fr.quatrevieux.araknemu.game.job.craft.CraftPublicModeService;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestStorage;
import fr.quatrevieux.araknemu.data.living.entity.account.HouseOwner;
import fr.quatrevieux.araknemu.data.living.entity.guild.MountParkOwner;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.HouseChest;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupPosition;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.ChestService;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObjectService;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.Passage;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.PassageService;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.exploration.npc.NpcSprite;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import fr.quatrevieux.araknemu.network.game.out.game.ObjectFrame;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.npc.NpcService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.team.ConfigurableTeamOptions;
import fr.quatrevieux.araknemu.game.monster.environment.MonsterEnvironmentService;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import fr.quatrevieux.araknemu.network.game.in.game.AskExtraInfo;
import fr.quatrevieux.araknemu.network.game.out.fight.FightOption;
import fr.quatrevieux.araknemu.network.game.out.fight.exploration.AddTeamFighters;
import fr.quatrevieux.araknemu.network.game.out.fight.exploration.FightsCount;
import fr.quatrevieux.araknemu.network.game.out.fight.exploration.ShowFight;
import fr.quatrevieux.araknemu.network.game.out.game.AddSprites;
import fr.quatrevieux.araknemu.network.game.out.game.MapReady;
import fr.quatrevieux.araknemu.game.exploration.ground.GroundItem;
import fr.quatrevieux.araknemu.game.exploration.ground.GroundItemService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.network.game.out.game.GroundItems;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

class LoadExtraInfoTest extends FightBaseCase {
    private LoadExtraInfo handler;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        handler = new LoadExtraInfo(container.get(FightService.class), container.get(GroundItemService.class), container.get(InteractiveObjectService.class), container.get(PassageService.class), container.get(HouseService.class), container.get(ChestService.class), container.get(MountParkService.class), container.get(QuestService.class), container.get(CraftPublicModeService.class), container.get(fr.quatrevieux.araknemu.game.mountpark.ParkItemService.class));
        dataSet.pushMaps().pushSubAreas().pushAreas();
        login();
        explorationPlayer();
    }

    @Test
    void handleSuccess() throws Exception {
        ExplorationPlayer player = explorationPlayer();
        requestStack.clear();

        handler.handle(session, new AskExtraInfo());

        requestStack.assertAll(
            new AddSprites(
                player.map().sprites()
            ),
            new FightsCount(0),
            new MapReady()
        );
    }

    @Test
    void handleWithUsedInteractiveObject() throws Exception {
        ExplorationPlayer player = explorationPlayer();
        dataSet.pushInteractiveObject(new InteractiveObjectTemplate(3801, "Puits", new int[] {102}, 1500, 120000, 4));
        container.get(InteractiveObjectService.class).get(player.map(), 267).change(InteractiveObject.STATE_USED, false);
        requestStack.clear();

        handler.handle(session, new AskExtraInfo());

        requestStack.assertAll(
            new AddSprites(
                player.map().sprites()
            ),
            new ObjectFrame(267, InteractiveObject.STATE_EMPTY, false),
            new FightsCount(0),
            new MapReady()
        );
    }

    @Test
    void handleWithPassage() throws Exception {
        ExplorationPlayer player = explorationPlayer();
        Passage passage = container.get(PassageService.class).register(player.map().id(), 274, new int[] {267}, new int[0], Duration.ofSeconds(120));
        passage.open(player.map());
        requestStack.clear();

        handler.handle(session, new AskExtraInfo());

        requestStack.assertAll(
            new AddSprites(
                player.map().sprites()
            ),
            new ObjectFrame(267, Passage.FRAME_OPENED),
            new FightsCount(0),
            new MapReady()
        );

        passage.close(player.map());
    }

    @Test
    void handleWithHouseChests() throws Exception {
        ExplorationPlayer player = explorationPlayer();
        dataSet
            .pushHouses()
            .use(HouseOwner.class)
            .use(HouseChestStorage.class)
        ;
        dataSet.pushHouseChest(new HouseChest(10, 66, new Position(10300, 200)));
        dataSet.push(new HouseChestStorage(10, configuration.id(), 0, "1234____"));
        container.get(HouseService.class).init(container.get(Logger.class));
        container.get(ChestService.class).init(container.get(Logger.class));
        requestStack.clear();

        handler.handle(session, new AskExtraInfo());

        requestStack.assertAll(
            new AddSprites(
                player.map().sprites()
            ),
            "hP66|;1",
            "hX66|0",
            "hP67|;1",
            "hX67|0",
            "sX10300_200|1",
            new FightsCount(0),
            new MapReady()
        );
    }

    @Test
    void handleWithHousesAndMountPark() throws Exception {
        ExplorationPlayer player = explorationPlayer();
        dataSet
            .pushHouses()
            .pushMountParks()
            .use(HouseOwner.class)
            .use(MountParkOwner.class)
            .use(fr.quatrevieux.araknemu.data.living.entity.mountpark.MountParkItem.class)
        ;
        container.get(HouseService.class).init(container.get(Logger.class));
        container.get(MountParkService.class).init(container.get(Logger.class));
        requestStack.clear();

        handler.handle(session, new AskExtraInfo());

        requestStack.assertAll(
            new AddSprites(
                player.map().sprites()
            ),
            "hP66|;1",
            "hX66|0",
            "hP67|;1",
            "hX67|0",
            "Rp0;5000;5;10;;",
            new FightsCount(0),
            new MapReady()
        );
    }

    @Test
    void handleWithGroundItems() throws Exception {
        ExplorationPlayer player = explorationPlayer();
        dataSet.pushItemTemplates();
        player.inventory().add(container.get(ItemService.class).create(40), 10);
        GroundItem item = container.get(GroundItemService.class).drop(player, player.inventory().iterator().next().id(), 3);
        requestStack.clear();

        handler.handle(session, new AskExtraInfo());

        requestStack.assertAll(
            new AddSprites(
                player.map().sprites()
            ),
            GroundItems.add(item),
            new FightsCount(0),
            new MapReady()
        );
    }

    @Test
    void handleWithFightsInPlacementState() throws Exception {
        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);

        List<Fight> fights = Arrays.asList(
            createSimpleFight(map),
            createSimpleFight(map),
            createSimpleFight(map)
        );

        ExplorationPlayer player = explorationPlayer();
        player.changeMap(map, 123);

        requestStack.clear();

        handler.handle(session, new AskExtraInfo());

        requestStack.assertAll(
            new AddSprites(
                player.map().sprites()
            ),

            new ShowFight(fights.get(0)),
            new AddTeamFighters(fights.get(0).team(0)),
            new AddTeamFighters(fights.get(0).team(1)),

            new ShowFight(fights.get(1)),
            new AddTeamFighters(fights.get(1).team(0)),
            new AddTeamFighters(fights.get(1).team(1)),

            new ShowFight(fights.get(2)),
            new AddTeamFighters(fights.get(2).team(0)),
            new AddTeamFighters(fights.get(2).team(1)),

            new FightsCount(3),
            new MapReady()
        );
    }

    @Test
    void handleWithTeamOptions() throws Exception {
        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);

        Fight fight = createSimpleFight(map);
        ConfigurableTeamOptions options = (ConfigurableTeamOptions) fight.team(0).options();
        options.toggleNeedHelp();
        options.toggleAllowSpectators();
        options.toggleAllowJoinTeam();

        ExplorationPlayer player = explorationPlayer();
        player.changeMap(map, 123);

        requestStack.clear();

        handler.handle(session, new AskExtraInfo());

        requestStack.assertAll(
            new AddSprites(player.map().sprites()),

            new ShowFight(fight),
            new AddTeamFighters(fight.team(0)),
            new FightOption(fight.team(0).id(), FightOption.Type.BLOCK_JOINER, true),
            new FightOption(fight.team(0).id(), FightOption.Type.BLOCK_SPECTATOR, true),
            new FightOption(fight.team(0).id(), FightOption.Type.NEED_HELP, true),
            new AddTeamFighters(fight.team(1)),

            new FightsCount(1),
            new MapReady()
        );
    }

    @Test
    void handleWithFightsInActiveState() throws Exception {
        ExplorationMap map = container.get(ExplorationMapService.class).load(10340);

        List<Fight> fights = Arrays.asList(
            createSimpleFight(map),
            createSimpleFight(map)
        );

        fights.forEach(Fight::nextState);

        ExplorationPlayer player = explorationPlayer();
        player.changeMap(map, 123);

        requestStack.clear();

        handler.handle(session, new AskExtraInfo());

        requestStack.assertAll(
            new AddSprites(
                player.map().sprites()
            ),

            new FightsCount(2),
            new MapReady()
        );
    }

    @Test
    void handleWithNpc() throws Exception {
        dataSet.pushNpcs();

        ExplorationPlayer player = explorationPlayer();
        player.changeMap(container.get(ExplorationMapService.class).load(10340), 123);

        requestStack.clear();

        handler.handle(session, new AskExtraInfo());

        requestStack.assertAll(
            new AddSprites(
                Arrays.asList(
                    player.sprite(),
                    // The template quest marker is not displayed : the npc offers no quest
                    new NpcSprite(container.get(NpcService.class).get(472), -1)
                )
            ),
            new FightsCount(0),
            new MapReady()
        );
    }

    @Test
    void handleWithMonsters() throws Exception {
        dataSet
            .pushMonsterSpells()
            .pushMonsterGroups()
            .pushMonsterTemplates()
        ;

        dataSet.pushMonsterGroupPosition(new MonsterGroupPosition(10340, -1, 1));

        ExplorationPlayer player = explorationPlayer();
        player.changeMap(container.get(ExplorationMapService.class).load(10340), 123);

        requestStack.clear();

        handler.handle(session, new AskExtraInfo());

        List<MonsterGroup> groups = container.get(MonsterEnvironmentService.class).byMap(10340).stream().findFirst().get().available();

        requestStack.assertAll(
            new AddSprites(
                Arrays.asList(
                    player.sprite(),
                    groups.get(0).sprite(),
                    groups.get(1).sprite()
                )
            ),
            new FightsCount(0),
            new MapReady()
        );
    }
}
