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

import fr.quatrevieux.araknemu.core.network.exception.CloseImmediately;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.ground.GroundItem;
import fr.quatrevieux.araknemu.game.exploration.ground.GroundItemService;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.ChestService;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObjectService;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.PassageService;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.mountpark.ParkItemService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.state.PlacementState;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.team.TeamOptions;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import fr.quatrevieux.araknemu.game.job.craft.CraftPublicModeService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.game.AskExtraInfo;
import fr.quatrevieux.araknemu.network.game.out.fight.FightOption;
import fr.quatrevieux.araknemu.network.game.out.fight.exploration.AddTeamFighters;
import fr.quatrevieux.araknemu.network.game.out.fight.exploration.FightsCount;
import fr.quatrevieux.araknemu.network.game.out.fight.exploration.ShowFight;
import fr.quatrevieux.araknemu.network.game.out.game.AddSprites;
import fr.quatrevieux.araknemu.network.game.out.game.GroundItems;
import fr.quatrevieux.araknemu.network.game.out.game.MapReady;

import java.util.Collection;

/**
 * Load map extra info for join the map
 *
 * @todo refactor with extract info provider
 */
public final class LoadExtraInfo extends AbstractExploringPacketHandler<AskExtraInfo> {
    private final FightService fightService;
    private final GroundItemService groundItemService;
    private final InteractiveObjectService interactiveObjectService;
    private final PassageService passageService;
    private final HouseService houseService;
    private final ChestService chestService;
    private final MountParkService mountParkService;
    private final QuestService questService;
    private final CraftPublicModeService craftPublicModeService;
    private final ParkItemService parkItemService;

    public LoadExtraInfo(FightService fightService, GroundItemService groundItemService, InteractiveObjectService interactiveObjectService, PassageService passageService, HouseService houseService, ChestService chestService, MountParkService mountParkService, QuestService questService, CraftPublicModeService craftPublicModeService, ParkItemService parkItemService) {
        this.parkItemService = parkItemService;
        this.questService = questService;
        this.craftPublicModeService = craftPublicModeService;
        this.fightService = fightService;
        this.groundItemService = groundItemService;
        this.interactiveObjectService = interactiveObjectService;
        this.passageService = passageService;
        this.houseService = houseService;
        this.chestService = chestService;
        this.mountParkService = mountParkService;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, AskExtraInfo packet) throws Exception {
        final ExplorationMap map = exploration.map();

        if (map == null) {
            throw new CloseImmediately("A map should be loaded before get extra info");
        }

        session.send(new AddSprites(questService.markers().sprites(map, exploration)));
        sendCrafters(session, map, exploration);

        final Collection<GroundItem> groundItems = groundItemService.items(map);

        if (!groundItems.isEmpty()) {
            session.send(GroundItems.add(groundItems));
        }

        sendMapObjects(session, map, exploration);

        final Collection<Fight> fights = fightService.fightsByMap(map.id());

        for (Fight fight : fights) {
            if (!(fight.state() instanceof PlacementState)) {
                continue;
            }

            session.send(new ShowFight(fight));

            for (FightTeam team : fight.teams()) {
                session.send(new AddTeamFighters(team));

                final TeamOptions options = team.options();

                if (options.allowJoinTeamHasBeenUpdated()) {
                    session.send(FightOption.blockJoiner(options));
                }

                if (options.allowSpectatorHasBeenUpdated()) {
                    session.send(FightOption.blockSpectators(options));
                }

                if (options.needHelpHasBeenUpdated()) {
                    session.send(FightOption.needHelp(options));
                }

                if (options.partyOnlyHasBeenUpdated()) {
                    session.send(FightOption.blockJoinerExceptParty(options));
                }
            }
        }

        session.send(new FightsCount(fights.size()));

        session.send(new MapReady());
    }

    /**
     * Send the crafters of the map in public mode : must be sent after the sprites
     */
    private void sendCrafters(GameSession session, ExplorationMap map, ExplorationPlayer exploration) {
        for (Object crafter : craftPublicModeService.packets(map, exploration)) {
            session.send(crafter);
        }
    }

    /**
     * Send the state of the interactive objects and passages which differ from the map data,
     * and the properties of the houses and mount park of the map
     */
    private void sendMapObjects(GameSession session, ExplorationMap map, ExplorationPlayer exploration) {
        for (InteractiveObject object : interactiveObjectService.all(map)) {
            if (!object.available()) {
                session.send(object.frame());
            }
        }

        for (Object packet : passageService.packets(map)) {
            session.send(packet);
        }

        for (Object packet : houseService.packets(map.id(), exploration.player())) {
            session.send(packet);
        }

        for (Object packet : chestService.packets(map.id())) {
            session.send(packet);
        }

        final Object mountPark = mountParkService.packet(map.id());

        if (mountPark != null) {
            session.send(mountPark);
        }

        final Object parkItems = parkItemService.packet(map.id());

        if (parkItems != null) {
            session.send(parkItems);
        }
    }

    @Override
    public Class<AskExtraInfo> packet() {
        return AskExtraInfo.class;
    }
}
