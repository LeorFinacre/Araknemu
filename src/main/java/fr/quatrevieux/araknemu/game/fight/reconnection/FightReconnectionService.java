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

package fr.quatrevieux.araknemu.game.fight.reconnection;

import fr.arakne.utils.maps.MapCell;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.game.CreateGameRequest;
import fr.quatrevieux.araknemu.network.game.out.account.Stats;
import fr.quatrevieux.araknemu.network.game.out.fight.RejoinFight;
import fr.quatrevieux.araknemu.network.game.out.game.FightStartPositions;
import fr.quatrevieux.araknemu.network.game.out.game.GameCreated;
import fr.quatrevieux.araknemu.network.game.out.game.MapData;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.StopLifeTimer;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keep the fighters of disconnected players, to let them come back into their fight
 *
 * The flow is :
 * 1. the player is disconnected during an active fight : the {@link ReconnectionModule} keeps its fighter (see {@link FightReconnectionService#keep(PlayerFighter)})
 * 2. the player selects its character : the newly loaded player is attached to the fighter (see {@link FightReconnectionService#reattach(PlayerFighter, GamePlayer, GameSession)})
 * 3. the client asks for the game creation : the fight is sent instead of the exploration (see {@link FightReconnectionService#rejoin(GamePlayer, Runnable)})
 * 4. the client loads the map and asks for its information : the fight state is sent (see {@link fr.quatrevieux.araknemu.game.handler.fight.LoadFightExtraInfo})
 *
 * The fighter is forgotten when it leaves the fight, or when the fight ends.
 */
public final class FightReconnectionService {
    private final GameConfiguration.FightConfiguration configuration;
    private final ExplorationMapService mapService;
    private final Logger logger;

    /**
     * Fighters of disconnected players, indexed by the player id
     */
    private final Map<Integer, PlayerFighter> fighters = new ConcurrentHashMap<>();

    public FightReconnectionService(GameConfiguration.FightConfiguration configuration, ExplorationMapService mapService, Logger logger) {
        this.configuration = configuration;
        this.mapService = mapService;
        this.logger = logger;
    }

    /**
     * Number of turns a disconnected player can miss before leaving its fight
     * If 0, the disconnected players leave their fight immediately
     */
    public @NonNegative int maxMissedTurns() {
        return configuration.reconnectionTurns();
    }

    /**
     * Keep the fighter of a disconnected player, waiting for its come back
     * Must be called into the fight thread
     */
    public void keep(PlayerFighter fighter) {
        fighters.put(fighter.player().id(), fighter);
    }

    /**
     * Forget a fighter, which has left the fight
     * Do nothing if the fighter is not kept
     */
    public void forget(PlayerFighter fighter) {
        fighters.remove(fighter.player().id(), fighter);
    }

    /**
     * Forget all the fighters of a fight
     */
    public void forget(Fight fight) {
        fighters.values().removeIf(fighter -> fighter.fight() == fight);
    }

    /**
     * Get the fighter of a disconnected player
     *
     * @param playerId The player id
     *
     * @return The kept fighter, or null if the player is not waited by any fight
     */
    public @Nullable PlayerFighter fighter(int playerId) {
        return fighters.get(playerId);
    }

    /**
     * Attach the newly loaded player to its fighter
     *
     * If the fighter has left its fight between the loading of the player and the attachment,
     * the player data may be outdated (the fight rewards may have been saved after the loading) :
     * in this case, the session is closed to force a new loading.
     *
     * @param fighter The fighter, as returned by {@link FightReconnectionService#fighter(int)} before the loading of the player
     * @param player The newly loaded player
     * @param session The session of the player
     */
    public void reattach(PlayerFighter fighter, GamePlayer player, GameSession session) {
        final Fight fight = fighter.fight();

        try {
            fight.execute(() -> {
                if (fighters.get(player.id()) != fighter) {
                    logger.info("The fight of the player {} has ended during its reconnection : close the session", player.name());
                    session.close();
                    return;
                }

                fighter.reattach(player);
            });
        } catch (IllegalStateException e) {
            logger.info("The fight of the player {} has ended during its reconnection : close the session", player.name());
            session.close();
        }
    }

    /**
     * Make the player come back into its fight, instead of creating the exploration
     *
     * The fight packets are sent into the fight thread.
     * If the fighter has left the fight in the meantime, the fallback is called instead.
     *
     * @param player The player
     * @param fallback Action to perform if the player cannot come back into its fight (i.e. create the exploration)
     *
     * @return true if the player is waited by a fight, so the fallback will be called if the fight is no longer available
     */
    public boolean rejoin(GamePlayer player, Runnable fallback) {
        final PlayerFighter fighter = fighters.get(player.id());

        if (fighter == null) {
            return false;
        }

        try {
            fighter.fight().execute(() -> {
                if (!fighters.remove(player.id(), fighter)) {
                    fallback.run();
                    return;
                }

                // The player has been loaded before the fighter was kept : it was not attached at the character selection
                if (fighter.player() != player) {
                    fighter.reattach(player);
                }

                rejoin(fighter);
            });
        } catch (IllegalStateException e) {
            fallback.run();
        }

        return true;
    }

    private void rejoin(PlayerFighter fighter) {
        final Fight fight = fighter.fight();

        fighter.detach(DisconnectedFighter.class);
        fighter.rejoin();

        fighter.send(new GameCreated(CreateGameRequest.Type.EXPLORATION));
        fighter.send(new Stats(fighter.properties()));
        fighter.send(new MapData(mapService.load(fight.map().id())));
        fighter.send(new RejoinFight(fight));
        fighter.send(
            new FightStartPositions(
                new MapCell[][] {
                    fight.team(0).startPlaces().toArray(new MapCell[0]),
                    fight.team(1).startPlaces().toArray(new MapCell[0]),
                },
                fighter.team().number()
            )
        );
        fighter.send(new StopLifeTimer());

        fight.send(Error.fighterReconnected(fighter.player().name()));
    }
}
