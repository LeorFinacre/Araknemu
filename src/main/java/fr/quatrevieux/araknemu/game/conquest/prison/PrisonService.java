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

package fr.quatrevieux.araknemu.game.conquest.prison;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prisoner;
import fr.quatrevieux.araknemu.data.living.repository.conquest.PrisonerRepository;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.TeleportationTarget;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.team.PrismTeam;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handle the alignment prisons
 *
 * An aligned player who loses in front of an enemy prism, or an aggression in an enemy city or in a conquest village
 * of the enemy, is sent into the prison of the enemy city.
 * He leaves it by talking to the jailer : after a sentence of 10 minutes per grade, or by paying a bail of
 * 1000 kamas doubled at each grade. The grades 9 and 10 cannot leave the prison by themselves.
 */
public final class PrisonService implements PreloadableService {
    /**
     * The prison of Bonta, kept by the captain Essacarf
     */
    public static final Position BONTA_PRISON = new Position(6164, 236);

    /**
     * The prison of Brakmar
     */
    public static final Position BRAKMAR_PRISON = new Position(6171, 397);

    /**
     * The phoenix room of the prison of Bonta : a prisoner which frees its soul is teleported there
     */
    public static final int BONTA_PRISON_PHOENIX = 8316;

    /**
     * The phoenix room of the prison of Brakmar : a prisoner which frees its soul is teleported there
     */
    public static final int BRAKMAR_PRISON_PHOENIX = 8320;

    /**
     * Grade from which the player cannot leave the prison by himself
     */
    public static final int LIFE_SENTENCE_GRADE = 9;

    /**
     * Bail of the first grade
     */
    public static final long BASE_BAIL = 1000;

    private final PrisonerRepository repository;
    private final ExplorationMapService mapService;
    private final ConquestService conquestService;
    private final Clock clock;
    private final Map<Integer, Prisoner> prisoners = new ConcurrentHashMap<>();

    public PrisonService(PrisonerRepository repository, ExplorationMapService mapService, ConquestService conquestService, Clock clock) {
        this.repository = repository;
        this.mapService = mapService;
        this.conquestService = conquestService;
        this.clock = clock;
    }

    @Override
    public void preload(Logger logger) {
        logger.info("Loading prisoners...");

        for (Prisoner prisoner : repository.all()) {
            prisoners.put(prisoner.playerId(), prisoner);
        }

        logger.info("{} prisoners loaded", prisoners.size());
    }

    @Override
    public String name() {
        return "conquest.prison";
    }

    /**
     * Get the prison of an alignment city
     *
     * @return The position of the prison, or null if the alignment has no prison
     */
    public static @Nullable Position prison(Alignment alignment) {
        switch (alignment) {
            case BONTARIAN:
                return BONTA_PRISON;

            case BRAKMARIAN:
                return BRAKMAR_PRISON;

            default:
                return null;
        }
    }

    /**
     * Get the duration of the sentence of a grade
     * The client dialog gives 2 minutes for the first grade, and 10 minutes per grade for the others
     *
     * @return The sentence, or null if the player cannot leave the prison by himself
     */
    public static @Nullable Duration sentence(int grade) {
        if (grade >= LIFE_SENTENCE_GRADE) {
            return null;
        }

        return grade <= 1 ? Duration.ofMinutes(2) : Duration.ofMinutes(10L * grade);
    }

    /**
     * Get the bail to pay to leave the prison
     *
     * @return The kamas to pay, or -1 if the player cannot leave the prison by himself
     */
    public static long bail(int grade) {
        if (grade >= LIFE_SENTENCE_GRADE) {
            return -1;
        }

        return BASE_BAIL << (Math.max(grade, 1) - 1);
    }

    /**
     * Send the player into the prison of the given alignment
     * The player must be out of the exploration (i.e. at the end of a fight) : only its position is changed
     *
     * @param player The imprisoned player
     * @param alignment The alignment of the prison
     *
     * @return true if the player is imprisoned
     */
    public boolean imprison(GamePlayer player, Alignment alignment) {
        final Position position = prison(alignment);

        if (position == null) {
            return false;
        }

        final Prisoner prisoner = new Prisoner(player.id(), alignment, clock.instant());

        repository.add(prisoner);
        prisoners.put(player.id(), prisoner);
        player.setPosition(position);

        return true;
    }

    /**
     * Check if the player is in prison
     */
    public boolean isPrisoner(GamePlayer player) {
        return prisoners.containsKey(player.id());
    }

    /**
     * Check if the sentence of the prisoner is over
     */
    public boolean canLeave(GamePlayer player) {
        final Prisoner prisoner = prisoners.get(player.id());

        if (prisoner == null) {
            return false;
        }

        final Duration sentence = sentence(player.properties().alignment().grade());

        return sentence != null && !clock.instant().isBefore(prisoner.imprisonmentDate().plus(sentence));
    }

    /**
     * Check if the prisoner can pay its bail
     */
    public boolean canPayBail(GamePlayer player) {
        final long bail = bail(player.properties().alignment().grade());

        return bail > 0 && isPrisoner(player) && player.inventory().kamas() >= bail;
    }

    /**
     * Leave the prison when the sentence is over
     *
     * @return true on success
     */
    public boolean leave(ExplorationPlayer player) {
        if (!canLeave(player.player())) {
            return false;
        }

        release(player);

        return true;
    }

    /**
     * Pay the bail to leave the prison
     *
     * @return true on success
     */
    public boolean payBail(ExplorationPlayer player) {
        if (!canPayBail(player.player())) {
            return false;
        }

        final long bail = bail(player.player().properties().alignment().grade());

        if (bail > 0) {
            player.inventory().removeKamas(bail);
        }

        release(player);

        return true;
    }

    /**
     * Release the prisoner : it's teleported to its save position
     *
     * @return false if the player is not in prison
     */
    public boolean release(ExplorationPlayer player) {
        final Prisoner prisoner = prisoners.remove(player.player().id());

        if (prisoner == null) {
            return false;
        }

        delete(prisoner);

        final Position saved = player.player().savedPosition();

        new TeleportationTarget(mapService.load(saved.map()), saved.cell())
            .ensureCellWalkable()
            .apply(player)
        ;

        return true;
    }

    /**
     * Free a prisoner of the given prison, without moving it (i.e. by the lever of the prison)
     * The prisoner must leave the prison by itself
     *
     * @param player The prisoner
     * @param prison The alignment of the prison city
     *
     * @return false if the player is not a prisoner of this prison
     */
    public boolean free(GamePlayer player, Alignment prison) {
        final Prisoner prisoner = prisoners.get(player.id());

        if (prisoner == null || prisoner.prison() != prison || !prisoners.remove(player.id(), prisoner)) {
            return false;
        }

        delete(prisoner);

        return true;
    }

    /**
     * Get the cemetery of a prisoner which frees its soul : the phoenix room of its prison
     * So a prisoner cannot leave the prison by losing all its energy
     *
     * @return The phoenix room map, or null if the player is not a prisoner
     */
    public @Nullable ExplorationMap cemetery(ExplorationPlayer player) {
        final Prisoner prisoner = prisoners.get(player.player().id());

        if (prisoner == null) {
            return null;
        }

        try {
            return mapService.load(prisoner.prison() == Alignment.BONTARIAN ? BONTA_PRISON_PHOENIX : BRAKMAR_PRISON_PHOENIX);
        } catch (EntityNotFoundException e) {
            return null;
        }
    }

    /**
     * Get the prison of the loser of a prism fight : the alignment of the enemy prism
     *
     * @return The prison alignment, or null if the player is not imprisoned
     */
    public @Nullable Alignment prismFightPrison(PlayerFighter fighter) {
        for (FightTeam team : fighter.fight().teams()) {
            if (team instanceof PrismTeam) {
                return enemyPrison(fighter.player(), team.alignment());
            }
        }

        return null;
    }

    /**
     * Get the prison of the loser of an aggression :
     * the alignment of the enemy city or conquest village where the fight takes place
     *
     * @return The prison alignment, or null if the player is not imprisoned
     */
    public @Nullable Alignment aggressionPrison(PlayerFighter fighter) {
        final ExplorationSubArea subArea;

        try {
            subArea = mapService.load(fighter.fight().map().id()).subArea();
        } catch (EntityNotFoundException e) {
            return null;
        }

        // A city is not conquestable, unlike the conquest villages
        if (subArea.conquestable() && conquestService.village(subArea) == null) {
            return null;
        }

        return enemyPrison(fighter.player(), subArea.alignment());
    }

    private static @Nullable Alignment enemyPrison(GamePlayer player, Alignment alignment) {
        final Alignment side = player.properties().alignment().side();

        if (!ConquestService.canConquer(side) || !ConquestService.canConquer(alignment) || side == alignment) {
            return null;
        }

        return alignment;
    }

    private void delete(Prisoner prisoner) {
        try {
            repository.delete(prisoner);
        } catch (EntityNotFoundException e) {
            // Already released
        }
    }
}
