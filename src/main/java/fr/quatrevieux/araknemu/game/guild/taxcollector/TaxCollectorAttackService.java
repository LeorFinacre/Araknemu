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

package fr.quatrevieux.araknemu.game.guild.taxcollector;

import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.builder.TaxCollectorBuilder;
import fr.quatrevieux.araknemu.game.fight.event.BeforeFightStart;
import fr.quatrevieux.araknemu.game.fight.event.FightCancelled;
import fr.quatrevieux.araknemu.game.fight.event.FightStopped;
import fr.quatrevieux.araknemu.game.fight.event.FighterAdded;
import fr.quatrevieux.araknemu.game.fight.event.FighterRemoved;
import fr.quatrevieux.araknemu.game.fight.exception.JoinFightException;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterFactory;
import fr.quatrevieux.araknemu.game.fight.state.PlacementState;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.team.TaxCollectorTeam;
import fr.quatrevieux.araknemu.game.fight.type.TaxCollectorType;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorAttackFinished;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorAttacked;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorAttackerJoined;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorAttackerLeft;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorDefenderJoined;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorDefenderLeft;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Instant;

/**
 * Handle the attacks of tax collectors
 */
public final class TaxCollectorAttackService {
    private final TaxCollectorService taxCollectorService;
    private final FightService fightService;
    private final FighterFactory fighterFactory;
    private final Dispatcher dispatcher;
    private final GameConfiguration.GuildConfiguration configuration;
    private final Logger logger;

    public TaxCollectorAttackService(TaxCollectorService taxCollectorService, FightService fightService, FighterFactory fighterFactory, Dispatcher dispatcher, GameConfiguration.GuildConfiguration configuration, Logger logger) {
        this.taxCollectorService = taxCollectorService;
        this.fightService = fightService;
        this.fighterFactory = fighterFactory;
        this.dispatcher = dispatcher;
        this.configuration = configuration;
        this.logger = logger;
    }

    /**
     * Attack a tax collector
     * The fight is created, and the guild members can register as defenders during the preparation
     *
     * @param attacker The player who attacks the tax collector
     * @param taxCollector The attacked tax collector
     *
     * @return The attack
     *
     * @throws GuildException When the tax collector cannot be attacked
     * @throws IllegalStateException When the attacker is not on the map of the tax collector
     */
    public TaxCollectorAttack attack(ExplorationPlayer attacker, GameTaxCollector taxCollector) {
        final ExplorationMap map = checkAttack(attacker, taxCollector);

        final TaxCollectorAttack attack = new TaxCollectorAttack(
            taxCollector,
            Instant.now(),
            configuration.taxCollectorAttackPreparation(),
            map.indoor() ? configuration.taxCollectorMaxIndoorDefenders() : configuration.taxCollectorMaxDefenders()
        );

        taxCollectorService.startAttack(taxCollector, attack);

        final Fight fight;

        try {
            fight = fightService.handler(TaxCollectorBuilder.class).start(
                builder -> builder
                    .map(map)
                    .initiator(attacker.player())
                    .attack(attack)
            );
        } catch (RuntimeException e) {
            taxCollectorService.stopAttack(taxCollector);
            throw e;
        }

        attack.setFight(fight);
        fight.dispatcher().register(new AttackListeners(attack, map));
        fight.schedule(() -> teleportDefenders(attack, fight, map), attack.preparation());

        dispatcher.dispatch(new TaxCollectorAttacked(attack));

        return attack;
    }

    /**
     * Check if the player can attack the tax collector, without starting the attack
     *
     * @param attacker The player who wants to attack the tax collector
     * @param taxCollector The tax collector to attack
     *
     * @return The tax collector map
     *
     * @throws GuildException When the tax collector cannot be attacked
     * @throws IllegalStateException When the attacker is not on the map of the tax collector
     */
    public ExplorationMap checkAttack(ExplorationPlayer attacker, GameTaxCollector taxCollector) {
        final ExplorationMap map = taxCollector.map();

        if (map == null || attacker.map() != map) {
            throw new IllegalStateException("The attacker must be on the tax collector map");
        }

        final GameGuildMember member = attacker.player().guildMember();

        if (member != null && member.guild() == taxCollector.guild()) {
            throw new GuildException(GuildException.Reason.CANNOT_ATTACK_OWN_TAX_COLLECTOR);
        }

        if (taxCollector.harvested() || taxCollector.attack() != null) {
            throw new GuildException(GuildException.Reason.TAX_COLLECTOR_BUSY);
        }

        return map;
    }

    /**
     * Register the player as defender of the attacked tax collector
     * If the player was defending another tax collector of its guild, it is removed from its defenders
     *
     * @param player The guild member
     * @param taxCollector The attacked tax collector
     *
     * @throws GuildException When the player cannot defend the tax collector
     */
    public void defend(GamePlayer player, GameTaxCollector taxCollector) {
        final TaxCollectorAttack attack = taxCollector.attack();

        if (attack == null) {
            throw new GuildException(GuildException.Reason.TAX_COLLECTOR_NOT_ATTACKED);
        }

        if (attack.isDefender(player)) {
            return;
        }

        final TaxCollectorAttack previous = defendedBy(player);

        attack.addDefender(player);

        if (previous != null && previous != attack && previous.removeDefender(player)) {
            dispatcher.dispatch(new TaxCollectorDefenderLeft(previous, player));
        }

        dispatcher.dispatch(new TaxCollectorDefenderJoined(attack, player));
    }

    /**
     * Unregister the player from the defenders of the tax collector
     * Do nothing if the player is not a defender
     *
     * @param player The guild member
     * @param taxCollector The attacked tax collector
     */
    public void leaveDefense(GamePlayer player, GameTaxCollector taxCollector) {
        final TaxCollectorAttack attack = taxCollector.attack();

        if (attack != null && !attack.started() && attack.removeDefender(player)) {
            dispatcher.dispatch(new TaxCollectorDefenderLeft(attack, player));
        }
    }

    /**
     * Get the attack defended by the player
     *
     * @return The attack, or null if the player is not a defender
     */
    public @Nullable TaxCollectorAttack defendedBy(GamePlayer player) {
        final GameGuildMember member = player.guildMember();

        if (member == null) {
            return null;
        }

        for (GameTaxCollector taxCollector : taxCollectorService.byGuild(member.guild())) {
            final TaxCollectorAttack attack = taxCollector.attack();

            if (attack != null && attack.isDefender(player)) {
                return attack;
            }
        }

        return null;
    }

    /**
     * End of the preparation: teleport the defenders to the tax collector map
     * Defenders which are not available (disconnected, in fight...) are removed
     * The defenders join the fight after a short delay, to let the client load the map,
     * and then have the remaining placement time to choose their cell
     */
    @SuppressWarnings("argument") // The tax collector cell is valid on its map
    private void teleportDefenders(TaxCollectorAttack attack, Fight fight, ExplorationMap map) {
        attack.setStarted();

        for (GamePlayer defender : attack.defenders()) {
            if (!canDefend(defender, attack)) {
                attack.removeDefender(defender);
                continue;
            }

            final ExplorationPlayer exploration = defender.exploration();

            if (exploration.interactions().busy()) {
                exploration.interactions().stop();
            }

            if (exploration.map() != map) {
                exploration.leave();
                exploration.changeMap(map, attack.taxCollector().position().cell());
            }
        }

        fight.schedule(() -> joinDefenders(attack, fight, map), TaxCollectorType.DEFENDERS_JOIN_DELAY);
    }

    /**
     * The teleported defenders join the tax collector team
     * Called after the teleportation, and before the start of the fight for the late defenders
     */
    private void joinDefenders(TaxCollectorAttack attack, Fight fight, ExplorationMap map) {
        final TaxCollectorTeam team = team(fight);

        if (team == null || !(fight.state() instanceof PlacementState)) {
            return;
        }

        for (GamePlayer defender : attack.defenders()) {
            if (!canDefend(defender, attack) || defender.exploration().map() != map || defender.exploration().interactions().busy()) {
                continue;
            }

            try {
                fight.state(PlacementState.class).joinTeam(fighterFactory.create(defender), team);
            } catch (JoinFightException e) {
                logger.debug("Defender {} cannot join the tax collector fight: {}", defender.name(), e.error());
            }
        }
    }

    private boolean canDefend(GamePlayer player, TaxCollectorAttack attack) {
        final GameGuildMember member = player.guildMember();

        return member != null
            && member.guild() == attack.taxCollector().guild()
            && member.isOnline()
            && player.isExploring()
        ;
    }

    private static @Nullable TaxCollectorTeam team(Fight fight) {
        for (FightTeam team : fight.teams()) {
            if (team instanceof TaxCollectorTeam) {
                return (TaxCollectorTeam) team;
            }
        }

        return null;
    }

    /**
     * Listeners registered on the attack fight
     */
    private final class AttackListeners implements EventsSubscriber {
        private final TaxCollectorAttack attack;
        private final ExplorationMap map;

        private AttackListeners(TaxCollectorAttack attack, ExplorationMap map) {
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
                        if (!(event.fighter().team() instanceof TaxCollectorTeam)) {
                            dispatcher.dispatch(new TaxCollectorAttackerJoined(attack, event.fighter()));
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
                        if (!(event.fighter().team() instanceof TaxCollectorTeam)) {
                            dispatcher.dispatch(new TaxCollectorAttackerLeft(attack, event.fighter()));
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
                        final TaxCollectorTeam team = team(event.fight());

                        if (team != null && !team.alive()) {
                            attack.setLoot(taxCollectorService.defeat(attack.taxCollector()));
                            dispatcher.dispatch(new TaxCollectorAttackFinished(attack, false));
                        } else {
                            taxCollectorService.stopAttack(attack.taxCollector());
                            dispatcher.dispatch(new TaxCollectorAttackFinished(attack, true));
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
                        taxCollectorService.stopAttack(attack.taxCollector());
                        dispatcher.dispatch(new TaxCollectorAttackFinished(attack, true));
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
