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

package fr.quatrevieux.araknemu.game.conquest.attack;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.conquest.GamePrism;
import fr.quatrevieux.araknemu.game.conquest.Village;
import fr.quatrevieux.araknemu.game.conquest.event.PrismAttackFinished;
import fr.quatrevieux.araknemu.game.conquest.event.PrismAttacked;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.builder.PrismBuilder;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.conquest.PrismRewardsGenerator;
import fr.quatrevieux.araknemu.game.fight.event.BeforeFightStart;
import fr.quatrevieux.araknemu.game.fight.event.FightCancelled;
import fr.quatrevieux.araknemu.game.fight.event.FightStopped;
import fr.quatrevieux.araknemu.game.fight.event.FighterAdded;
import fr.quatrevieux.araknemu.game.fight.event.FighterRemoved;
import fr.quatrevieux.araknemu.game.fight.exception.JoinFightException;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterFactory;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.state.PlacementState;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.team.PrismTeam;
import fr.quatrevieux.araknemu.game.fight.type.PrismType;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismAttackMessage;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismAttackers;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismDefenders;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismDefenseClosed;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismDefenseInformation;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Handle the attacks of the conquest prisms
 *
 * The rules :
 * - only a bontarian or a brakmarian with PvP enabled can attack a prism of the other alignment
 * - the prism cannot be attacked during its first hour (configurable)
 * - the subarea must be next to a territory of the attacker alignment
 * - the balance of the subarea must be favourable to the attacker
 * - during the preparation, the players of the prism alignment can register as defenders, and are teleported into the fight at its end
 * - if the prism is destroyed, the subarea becomes neutral
 *
 * Honour : the winners of the fight receive the rewards of {@link PrismRewardsGenerator}.
 * When the prism survives, the reservists receive the defense honour points too.
 * When the prism is destroyed, all the online players of the prism alignment with PvP enabled lose 1% of their honour points.
 */
public final class PrismAttackService {
    /**
     * Delay before answering to the opening of the "Defense" tab, to let the client initialise the tab
     */
    public static final Duration DEFENSE_TAB_DELAY = Duration.ofMillis(300);

    private final ConquestService conquestService;
    private final FightService fightService;
    private final FighterFactory fighterFactory;
    private final PlayerService playerService;
    private final ExplorationMapService mapService;
    private final Dispatcher dispatcher;
    private final GameConfiguration.ConquestConfiguration configuration;
    private final Logger logger;
    private final ScheduledExecutorService executor;

    /**
     * The attacks in progress, indexed by the subarea id
     */
    private final Map<Integer, PrismAttack> attacks = new ConcurrentHashMap<>();

    public PrismAttackService(ConquestService conquestService, FightService fightService, FighterFactory fighterFactory, PlayerService playerService, ExplorationMapService mapService, Dispatcher dispatcher, GameConfiguration.ConquestConfiguration configuration, Logger logger, ScheduledExecutorService executor) {
        this.conquestService = conquestService;
        this.fightService = fightService;
        this.fighterFactory = fighterFactory;
        this.playerService = playerService;
        this.mapService = mapService;
        this.dispatcher = dispatcher;
        this.configuration = configuration;
        this.logger = logger;
        this.executor = executor;
    }

    /**
     * Get the attack in progress of the prism of the subarea
     *
     * @return The attack, or null if the subarea is not attacked
     */
    public @Nullable PrismAttack attack(ExplorationSubArea subArea) {
        return attacks.get(subArea.id());
    }

    /**
     * Check if the prism can be attacked, i.e. it's not protected, and it's not already attacked
     */
    public boolean attackable(Prism prism) {
        return !attacks.containsKey(prism.subAreaId()) && !isProtected(prism);
    }

    /**
     * Attack the prism
     * An error is sent to the attacker if the prism cannot be attacked
     *
     * @param attacker The attacker. Must be on the prism map.
     * @param prism The prism to attack
     *
     * @return The attack, or null if the prism cannot be attacked
     */
    public synchronized @Nullable PrismAttack attack(ExplorationPlayer attacker, GamePrism prism) {
        final ExplorationMap map = prism.map();

        if (map == null || attacker.map() != map || !canAttack(attacker.player(), prism, map.subArea())) {
            return null;
        }

        final ExplorationSubArea subArea = map.subArea();
        final PrismAttack attack = new PrismAttack(prism, Instant.now(), configuration.prismAttackPreparation(), configuration.prismMaxDefenders());

        attacks.put(subArea.id(), attack);
        subArea.setAttacked(true);
        prism.leave();

        final Fight fight;

        try {
            fight = fightService.handler(PrismBuilder.class).start(
                builder -> builder
                    .map(map)
                    .initiator(attacker.player())
                    .attack(attack)
            );
        } catch (RuntimeException e) {
            attacks.remove(subArea.id());
            subArea.setAttacked(false);
            prism.join(map);
            throw e;
        }

        attack.setFight(fight);
        fight.dispatcher().register(new AttackListeners(attack, map));
        fight.schedule(() -> teleportDefenders(attack, fight, map), attack.preparation());

        sendToAlignment(prism.alignment(), PrismAttackMessage.attacked(prism.position().map(), geolocation(prism)));
        sendToDefenseTab(attack, PrismAttackers.add(prism, attack.attackers()));
        dispatcher.dispatch(new PrismAttacked(attack));

        return attack;
    }

    /**
     * Answer to the opening of the "Defense" tab of the conquest panel, after {@link PrismAttackService#DEFENSE_TAB_DELAY}
     *
     * The client creates the tab and sends its request in the same frame, but ignores an error answer
     * (no prism, not attacked, already fighting) received before the end of the initialisation of the tab :
     * the tab would stay on "Chargement..." with a fast server.
     *
     * @see PrismAttackService#sendDefenseInformation(GamePlayer)
     */
    public void requestDefenseInformation(GamePlayer player) {
        executor.schedule(() -> sendDefenseInformation(player), DEFENSE_TAB_DELAY.toMillis(), TimeUnit.MILLISECONDS);
    }

    /**
     * Send the information of the "Defense" tab of the conquest panel
     * The information concern the prism of the current subarea of the player
     */
    public void sendDefenseInformation(GamePlayer player) {
        final ExplorationSubArea subArea = player.isExploring() ? subArea(player.exploration()) : null;

        if (subArea == null) {
            player.send(PrismDefenseInformation.noPrism());
            return;
        }

        final PrismAttack attack = attacks.get(subArea.id());
        final GamePrism prism = attack != null ? attack.prism() : conquestService.gamePrism(subArea);

        if (prism == null || prism.alignment() != player.properties().alignment().side()) {
            player.send(PrismDefenseInformation.noPrism());
        } else if (attack == null) {
            player.send(PrismDefenseInformation.notAttacked());
        } else if (attack.started()) {
            player.send(PrismDefenseInformation.fighting());
        } else {
            player.send(PrismDefenseInformation.attacked(attack.remainingTime(), attack.preparation(), attack.maxDefenders()));
            player.send(PrismDefenders.add(prism, defendersList(attack)));
            player.send(PrismAttackers.add(prism, attack.attackers()));
        }
    }

    /**
     * Register the player as defender of the attacked prism of its current subarea
     *
     * @return false if the player cannot defend the prism
     */
    public boolean defend(GamePlayer player) {
        final PrismAttack attack = defensibleAttack(player);

        if (attack == null || attack.isDefender(player)) {
            return false;
        }

        final PrismAttack previous = defendedBy(player);

        if (previous != null && previous.removeDefender(player)) {
            sendToDefenseTab(previous, PrismDefenders.remove(previous.prism(), player));
            sendToDefenseTab(previous, PrismDefenders.add(previous.prism(), defendersList(previous)));
        }

        if (!attack.addDefender(player)) {
            return false;
        }

        sendToDefenseTab(attack, PrismDefenders.add(attack.prism(), defendersList(attack)));

        return true;
    }

    /**
     * Leave the defense of a prism, before the start of the fight
     * The first reservist takes the place of the player
     */
    public void leaveDefense(GamePlayer player) {
        final PrismAttack attack = defendedBy(player);

        if (attack != null && !attack.started() && attack.removeDefender(player)) {
            sendToDefenseTab(attack, PrismDefenders.remove(attack.prism(), player));
            sendToDefenseTab(attack, PrismDefenders.add(attack.prism(), defendersList(attack)));
        }
    }

    /**
     * Switch the places of the player and another defender of the same prism
     * A reservist can only take the place of a lower grade defender : an error is sent otherwise
     *
     * @param player The player who asks to switch
     * @param otherId The id of the other defender
     */
    public void switchPlaces(GamePlayer player, int otherId) {
        final PrismAttack attack = defendedBy(player);

        if (attack == null) {
            return;
        }

        final GamePlayer other = attack.defenders().stream()
            .filter(defender -> defender.id() == otherId)
            .findFirst()
            .orElse(null)
        ;

        if (other == null) {
            return;
        }

        if (!attack.switchPlaces(player, other)) {
            player.send(Error.prismDefenderHigherGrade());
            return;
        }

        sendToDefenseTab(attack, PrismDefenders.add(attack.prism(), defendersList(attack)));
    }

    /**
     * Get the attack defended by the player
     *
     * @return The attack, or null if the player is not a registered defender
     */
    public @Nullable PrismAttack defendedBy(GamePlayer player) {
        for (PrismAttack attack : attacks.values()) {
            if (attack.isDefender(player)) {
                return attack;
            }
        }

        return null;
    }

    private boolean canAttack(GamePlayer attacker, GamePrism prism, ExplorationSubArea subArea) {
        final PlayerAlignment alignment = attacker.properties().alignment();
        final Alignment side = alignment.side();

        if (!ConquestService.canConquer(side) || side == prism.alignment() || !alignment.pvpEnabled() || attacks.containsKey(subArea.id())) {
            return false;
        }

        final Village village = prism.village();

        // The heart of a village can be attacked only while its prism room is open, without the territory conditions
        if (village != null) {
            if (village.prismRoomOpen()) {
                return true;
            }

            attacker.send(Error.prismCantAccess());

            return false;
        }

        final Error error;

        if (isProtected(prism.entity())) {
            error = Error.prismProtected();
        } else if (!conquestService.isNextTo(subArea, side, Duration.ZERO)) {
            error = Error.prismTooFar();
        } else if (conquestService.territoryBalance(side, subArea) <= ConquestService.DEFAULT_BALANCE) {
            error = Error.prismAttackTooManyEnemies();
        } else {
            return true;
        }

        attacker.send(error);

        return false;
    }

    private boolean isProtected(Prism prism) {
        return prism.placedDate().plus(configuration.prismProtection()).isAfter(Instant.now());
    }

    /**
     * Get the attack of the prism of the player subarea, if the player can register as defender
     */
    private @Nullable PrismAttack defensibleAttack(GamePlayer player) {
        if (!player.isExploring()) {
            return null;
        }

        final ExplorationSubArea subArea = subArea(player.exploration());
        final PrismAttack attack = subArea != null ? attacks.get(subArea.id()) : null;

        if (attack == null || attack.started() || attack.prism().alignment() != player.properties().alignment().side()) {
            return null;
        }

        return attack;
    }

    @SuppressWarnings("argument") // The prism cell is valid on its map
    private void teleportDefenders(PrismAttack attack, Fight fight, ExplorationMap map) {
        attack.setStarted();

        for (GamePlayer defender : attack.fighters()) {
            if (!canDefend(defender, attack)) {
                continue;
            }

            final ExplorationPlayer exploration = defender.exploration();

            defender.send(new PrismDefenseClosed());

            if (exploration.interactions().busy()) {
                exploration.interactions().stop();
            }

            if (exploration.map() != map) {
                exploration.leave();
                exploration.changeMap(map, attack.prism().position().cell());
            }
        }

        fight.schedule(() -> joinDefenders(attack, fight, map), PrismType.DEFENDERS_JOIN_DELAY);
    }

    private void joinDefenders(PrismAttack attack, Fight fight, ExplorationMap map) {
        final PrismTeam team = team(fight);

        if (team == null || !(fight.state() instanceof PlacementState)) {
            return;
        }

        for (GamePlayer defender : attack.fighters()) {
            if (!canDefend(defender, attack) || defender.exploration().map() != map || defender.exploration().interactions().busy()) {
                continue;
            }

            try {
                fight.state(PlacementState.class).joinTeam(fighterFactory.create(defender), team);
            } catch (JoinFightException e) {
                logger.debug("Defender {} cannot join the prism fight: {}", defender.name(), e.error());
            }
        }
    }

    private boolean canDefend(GamePlayer player, PrismAttack attack) {
        return playerService.isOnline(player.name())
            && player.isExploring()
            && player.properties().alignment().side() == attack.prism().alignment()
        ;
    }

    /**
     * The prism survives : it's displayed again, and the reservists win the defense honour points
     */
    private void survived(PrismAttack attack, ExplorationMap map) {
        final GamePrism prism = attack.prism();

        attacks.remove(map.subArea().id());
        map.subArea().setAttacked(false);

        if (conquestService.gamePrism(map.subArea()) == prism) {
            prism.join(map);
        }

        final Set<GamePlayer> fighters = playersInFight(attack);

        for (GamePlayer defender : attack.defenders()) {
            final PlayerAlignment alignment = defender.properties().alignment();

            if (!fighters.contains(defender) && alignment.side() == prism.alignment() && alignment.pvpEnabled()) {
                alignment.addHonor(PrismRewardsGenerator.DEFENSE_HONOR);
            }
        }

        sendToAlignment(prism.alignment(), PrismAttackMessage.survived(prism.position().map(), geolocation(prism)));
        dispatcher.dispatch(new PrismAttackFinished(attack, true));
    }

    /**
     * The prism is destroyed : the subarea becomes neutral, and the players of the prism alignment lose honour points
     */
    private void destroyed(PrismAttack attack, ExplorationMap map) {
        final GamePrism prism = attack.prism();
        final Set<GamePlayer> fighters = playersInFight(attack);

        attacks.remove(map.subArea().id());
        map.subArea().setAttacked(false);

        // The heart of a village is not removed : the village attack service changes the owner
        if (prism.village() == null) {
            conquestService.remove(map.subArea());
        }

        playerService.filter(player -> !fighters.contains(player)).forEach(player -> {
            final PlayerAlignment alignment = player.properties().alignment();

            if (alignment.side() == prism.alignment() && alignment.pvpEnabled()) {
                alignment.removeHonor(PrismRewardsGenerator.lostHonor(alignment.honor()));
            }
        });

        sendToAlignment(prism.alignment(), PrismAttackMessage.died(prism.position().map(), geolocation(prism)));
        dispatcher.dispatch(new PrismAttackFinished(attack, false));
    }

    private void cancelled(PrismAttack attack, ExplorationMap map) {
        attacks.remove(map.subArea().id());
        map.subArea().setAttacked(false);

        if (conquestService.gamePrism(map.subArea()) == attack.prism()) {
            attack.prism().join(map);
        }

        dispatcher.dispatch(new PrismAttackFinished(attack, true));
    }

    /**
     * The players which have fought (or are fighting) for the attack
     */
    private static Set<GamePlayer> playersInFight(PrismAttack attack) {
        final Fight fight = attack.fight();

        return fight.fighters().all().stream()
            .filter(PlayerFighter.class::isInstance)
            .map(fighter -> ((PlayerFighter) fighter).player())
            .collect(Collectors.toSet())
        ;
    }

    /**
     * The registered defenders, with their reservist flag
     */
    private static Map<GamePlayer, Boolean> defendersList(PrismAttack attack) {
        final List<GamePlayer> defenders = attack.defenders();
        final Map<GamePlayer, Boolean> list = new LinkedHashMap<>();

        for (int i = 0; i < defenders.size(); ++i) {
            list.put(defenders.get(i), i >= attack.maxDefenders());
        }

        return list;
    }

    private void sendToAlignment(Alignment alignment, Object packet) {
        playerService.filter(player -> player.properties().alignment().side() == alignment).forEach(player -> player.send(packet));
    }

    /**
     * Send the packet to the players which can see the "Defense" tab of the attacked prism :
     * the players of the prism alignment present in its subarea, and the registered defenders
     */
    private void sendToDefenseTab(PrismAttack attack, Object packet) {
        final ExplorationSubArea subArea = subArea(attack);
        final Set<GamePlayer> defenders = Collections.unmodifiableSet(new HashSet<>(attack.defenders()));

        playerService.filter(player -> player.properties().alignment().side() == attack.prism().alignment())
            .filter(player -> defenders.contains(player) || subArea != null && player.isExploring() && subArea(player.exploration()) == subArea)
            .forEach(player -> player.send(packet))
        ;
    }

    private @Nullable ExplorationSubArea subArea(PrismAttack attack) {
        try {
            return mapService.load(attack.prism().position().map()).subArea();
        } catch (EntityNotFoundException e) {
            return null;
        }
    }

    private static @Nullable ExplorationSubArea subArea(ExplorationPlayer player) {
        final ExplorationMap map = player.map();

        return map != null ? map.subArea() : null;
    }

    private Geolocation geolocation(GamePrism prism) {
        try {
            return mapService.load(prism.position().map()).geolocation();
        } catch (EntityNotFoundException e) {
            return new Geolocation(0, 0);
        }
    }

    private static @Nullable PrismTeam team(Fight fight) {
        for (FightTeam team : fight.teams()) {
            if (team instanceof PrismTeam prismTeam) {
                return prismTeam;
            }
        }

        return null;
    }

    private final class AttackListeners implements EventsSubscriber {
        private final PrismAttack attack;
        private final ExplorationMap map;

        private AttackListeners(PrismAttack attack, ExplorationMap map) {
            this.attack = attack;
            this.map = map;
        }

        @Override
        public Listener[] listeners() {
            return new Listener[] {
                new Listener<BeforeFightStart>() {
                    @Override
                    public void on(BeforeFightStart event) {
                        joinDefenders(attack, event.fight(), map);
                    }

                    @Override
                    public Class<BeforeFightStart> event() {
                        return BeforeFightStart.class;
                    }
                },
                new Listener<FighterAdded>() {
                    @Override
                    public void on(FighterAdded event) {
                        if (!(event.fighter().team() instanceof PrismTeam)) {
                            sendToDefenseTab(attack, PrismAttackers.add(attack.prism(), Collections.singleton(event.fighter())));
                        }
                    }

                    @Override
                    public Class<FighterAdded> event() {
                        return FighterAdded.class;
                    }
                },
                new Listener<FighterRemoved>() {
                    @Override
                    public void on(FighterRemoved event) {
                        final Fighter fighter = event.fighter();

                        if (!(fighter.team() instanceof PrismTeam)) {
                            sendToDefenseTab(attack, PrismAttackers.remove(attack.prism(), fighter));
                        }
                    }

                    @Override
                    public Class<FighterRemoved> event() {
                        return FighterRemoved.class;
                    }
                },
                new Listener<FightStopped>() {
                    @Override
                    public void on(FightStopped event) {
                        final PrismTeam team = team(event.fight());

                        if (team != null && !team.alive()) {
                            destroyed(attack, map);
                        } else {
                            survived(attack, map);
                        }
                    }

                    @Override
                    public Class<FightStopped> event() {
                        return FightStopped.class;
                    }
                },
                new Listener<FightCancelled>() {
                    @Override
                    public void on(FightCancelled event) {
                        cancelled(attack, map);
                    }

                    @Override
                    public Class<FightCancelled> event() {
                        return FightCancelled.class;
                    }
                },
            };
        }
    }
}
