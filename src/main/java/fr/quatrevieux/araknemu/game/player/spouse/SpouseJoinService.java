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

package fr.quatrevieux.araknemu.game.player.spouse;

import fr.arakne.utils.value.constant.Gender;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.listener.player.spouse.SendPositionToSpouse;
import fr.quatrevieux.araknemu.game.party.PartyMemberLocator;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.network.game.out.info.Compass;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Join the spouse ("Join" button of the spouse panel), and follow it with the compass
 */
public final class SpouseJoinService implements EventsSubscriber {
    /**
     * The spouse must be at less than this number of maps to be joined
     */
    public static final int MAX_DISTANCE = 10;

    /**
     * Error messages, from the 1.29 lang
     */
    public static final int WIFE_OFFLINE = 36;
    public static final int HUSBAND_OFFLINE = 37;
    public static final int WIFE_UNAVAILABLE = 39;
    public static final int HUSBAND_UNAVAILABLE = 40;
    public static final int HUSBAND_BAD_STATE = 78;
    public static final int WIFE_BAD_STATE = 79;
    public static final int HUSBAND_TOO_FAR = 80;
    public static final int WIFE_TOO_FAR = 81;

    private final MarriageService marriageService;
    private final PartyMemberLocator locator;
    private final Set<Integer> followers = ConcurrentHashMap.newKeySet();

    public SpouseJoinService(MarriageService marriageService, PartyMemberLocator locator) {
        this.marriageService = marriageService;
        this.locator = locator;
    }

    /**
     * Teleport the player on the cell of its spouse
     *
     * Both players must be on outdoor maps (i.e. not in a dungeon or a house), on the same area (ex: Amakna),
     * at less than {@link SpouseJoinService#MAX_DISTANCE} maps, and not busy.
     * An error is sent to the player otherwise.
     *
     * @return true if the player has joined its spouse
     */
    public boolean join(ExplorationPlayer player) {
        final Player spouse = marriageService.spouse(player.player()).orElse(null);

        if (spouse == null) {
            return false;
        }

        final boolean wife = spouse.gender() == Gender.FEMALE;
        final GamePlayer online = marriageService.onlineSpouse(player.player()).orElse(null);
        final int error = online == null ? (wife ? WIFE_OFFLINE : HUSBAND_OFFLINE) : check(player, online, wife);

        if (error != 0 || online == null) {
            player.send(new Error(error));
            return false;
        }

        return teleport(player, online.exploration());
    }

    /**
     * Follow the spouse position with the compass
     */
    public void follow(GamePlayer player) {
        followers.add(player.id());
        player.send(new Compass(marriageService.onlineSpouse(player).map(locator::geolocation).orElse(null)));
    }

    /**
     * Stop following the spouse
     */
    public void unfollow(GamePlayer player) {
        followers.remove(player.id());
        player.send(new Compass(null));
    }

    /**
     * Check if the player follows its spouse with the compass
     */
    public boolean follows(GamePlayer player) {
        return player.properties().spouse().married() && followers.contains(player.id());
    }

    /**
     * Send the new position of the player to its spouse, if it follows it
     *
     * @param player The player who has changed its position
     * @param position The new position
     */
    public void sendPosition(GamePlayer player, Geolocation position) {
        marriageService.onlineSpouse(player)
            .filter(this::follows)
            .ifPresent(spouse -> spouse.send(new Compass(position)))
        ;
    }

    @Override
    public Listener[] listeners() {
        final SpouseJoinService service = this;

        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    event.player().dispatcher().add(new SendPositionToSpouse(event.player(), service));
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
        };
    }

    /**
     * Check if the player can join its spouse
     *
     * @return The error message id, or 0 if the player can join its spouse
     */
    private static int check(ExplorationPlayer player, GamePlayer spouse, boolean wife) {
        final ExplorationMap targetMap = availableMap(spouse);

        if (targetMap == null) {
            return wife ? WIFE_UNAVAILABLE : HUSBAND_UNAVAILABLE;
        }

        final ExplorationMap currentMap = player.map();

        if (currentMap == null || !canTeleport(player, currentMap, targetMap)) {
            return wife ? WIFE_BAD_STATE : HUSBAND_BAD_STATE;
        }

        if (!near(currentMap, targetMap)) {
            return wife ? WIFE_TOO_FAR : HUSBAND_TOO_FAR;
        }

        return 0;
    }

    /**
     * Get the map of the spouse, if it can be joined (i.e. exploring and not busy)
     */
    private static @Nullable ExplorationMap availableMap(GamePlayer spouse) {
        if (!spouse.isExploring() || spouse.exploration().interactions().busy()) {
            return null;
        }

        return spouse.exploration().map();
    }

    /**
     * The player must not be busy, and both maps must be outdoor (i.e. not in a dungeon or a house)
     */
    private static boolean canTeleport(ExplorationPlayer player, ExplorationMap current, ExplorationMap target) {
        return !player.interactions().busy() && !current.indoor() && !target.indoor();
    }

    @SuppressWarnings("argument") // The cell of the spouse is a cell of its map
    private static boolean teleport(ExplorationPlayer player, ExplorationPlayer target) {
        final ExplorationMap map = target.map();

        if (map == null) {
            return false;
        }

        player.leave();
        player.changeMap(map, target.cell().id());

        return true;
    }

    private static boolean near(ExplorationMap current, ExplorationMap target) {
        if (current.subArea().area().id() != target.subArea().area().id()) {
            return false;
        }

        final int dx = current.geolocation().x() - target.geolocation().x();
        final int dy = current.geolocation().y() - target.geolocation().y();

        return dx * dx + dy * dy < MAX_DISTANCE * MAX_DISTANCE;
    }

}
