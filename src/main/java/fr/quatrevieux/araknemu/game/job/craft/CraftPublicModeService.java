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

package fr.quatrevieux.araknemu.game.job.craft;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.event.ExplorationPlayerCreated;
import fr.quatrevieux.araknemu.game.exploration.event.MapJoined;
import fr.quatrevieux.araknemu.game.exploration.event.StopExploration;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.exploration.event.CellChanged;
import fr.quatrevieux.araknemu.game.exploration.interaction.event.PlayerMoveFinished;
import fr.quatrevieux.araknemu.game.exploration.map.cell.Adjacency;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObjectService;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.game.player.inventory.event.EquipmentChanged;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.job.CraftPublicMode;
import fr.quatrevieux.araknemu.network.game.out.job.CrafterReference;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Public mode of the crafters : the other players can ask a crafter to craft for them, with a secure craft
 * The crafter must be on a map with a workshop of his job, with the job tool equipped
 */
public final class CraftPublicModeService implements EventsSubscriber {
    private final JobService jobService;
    private final CraftService craftService;
    private final InteractiveObjectService interactiveObjectService;
    private final PlayerService playerService;
    private @MonotonicNonNull CrafterBook book;

    public CraftPublicModeService(JobService jobService, CraftService craftService, InteractiveObjectService interactiveObjectService, PlayerService playerService) {
        this.jobService = jobService;
        this.craftService = craftService;
        this.interactiveObjectService = interactiveObjectService;
        this.playerService = playerService;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<MapLoaded>() {
                @Override
                public void on(MapLoaded event) {
                    event.map().dispatcher().add(new RefreshOnMove());
                    event.map().dispatcher().add(new RefreshOnCellChanged());
                }

                @Override
                public Class<MapLoaded> event() {
                    return MapLoaded.class;
                }
            },
            new Listener<ExplorationPlayerCreated>() {
                @Override
                public void on(ExplorationPlayerCreated event) {
                    event.player().dispatcher().add(new RefreshOnMapJoined(event.player()));
                    event.player().dispatcher().add(new RefreshOnToolChanged(event.player()));
                    event.player().dispatcher().add(new RemoveFromBook(event.player()));
                }

                @Override
                public Class<ExplorationPlayerCreated> event() {
                    return ExplorationPlayerCreated.class;
                }
            },
        };
    }

    /**
     * Enable or disable the public mode of the crafter
     */
    public void toggle(ExplorationPlayer player, boolean enabled) {
        player.player().jobs().setPublicMode(enabled);

        for (GameJob job : player.player().jobs().all()) {
            if (job.skills().stream().anyMatch(skill -> !skill.harvest())) {
                player.send(new CrafterReference(enabled, job.job().id()));
            }
        }

        player.send(enabled ? CraftPublicMode.enabled() : CraftPublicMode.disabled());
        refresh(player);
    }

    /**
     * Get the craft skills that the player can use for the other players on its current map
     * The public mode must be enabled, the job tool equipped, and the player must be next to a workshop of the skill
     *
     * @return The skills ids. Empty if the player cannot craft for the other players
     */
    public List<Integer> skills(ExplorationPlayer player) {
        final ExplorationMap map = player.map();

        if (map == null || !player.player().jobs().publicMode()) {
            return Collections.emptyList();
        }

        final GameJob job = jobService.currentJob(player.player());

        if (job == null) {
            return Collections.emptyList();
        }

        final Set<Integer> jobSkills = new LinkedHashSet<>();

        for (JobSkill skill : job.skills()) {
            if (!skill.harvest()) {
                jobSkills.add(skill.id());
            }
        }

        final Set<Integer> skills = new LinkedHashSet<>();

        for (InteractiveObject object : interactiveObjectService.all(map)) {
            if (!Adjacency.adjacent(player.cell(), object.cell())) {
                continue;
            }

            for (int skill : object.template().skills()) {
                if (jobSkills.contains(skill)) {
                    skills.add(skill);
                }
            }
        }

        return new ArrayList<>(skills);
    }

    /**
     * Get the public mode packets of the crafters of the map, to send to a player who joins the map
     *
     * @param map The map
     * @param viewer The player who receives the packets. Its own state is not included.
     */
    public List<CraftPublicMode> packets(ExplorationMap map, ExplorationPlayer viewer) {
        final List<CraftPublicMode> packets = new ArrayList<>();

        for (ExplorationCreature creature : map.creatures()) {
            if (!(creature instanceof ExplorationPlayer) || creature == viewer) {
                continue;
            }

            final ExplorationPlayer player = (ExplorationPlayer) creature;
            final List<Integer> skills = skills(player);

            if (!skills.isEmpty()) {
                packets.add(CraftPublicMode.crafter(player.id(), skills));
            }
        }

        return packets;
    }

    /**
     * Send the craft skills of the player to the players of its map
     */
    public void refresh(ExplorationPlayer player) {
        final ExplorationMap map = player.map();

        if (map == null) {
            return;
        }

        final List<Integer> skills = skills(player);

        map.send(skills.isEmpty() ? CraftPublicMode.notCrafter(player.id()) : CraftPublicMode.crafter(player.id(), skills));
        book().update(player);
    }

    /**
     * Get the craftsmen book
     */
    public synchronized CrafterBook book() {
        CrafterBook book = this.book;

        if (book == null) {
            this.book = book = new CrafterBook(this, playerService);
        }

        return book;
    }

    /**
     * Create the request of a secure craft
     *
     * @param initiator The player who asks
     * @param target The requested player
     * @param type MULTI_CRAFT_CUSTOMER if the initiator is the customer, or MULTI_CRAFT_CRAFTER if he's the crafter
     * @param skillId The craft skill
     *
     * @throws IllegalArgumentException When the crafter cannot craft for the other players with the skill
     */
    public SecureCraftRequest request(ExplorationPlayer initiator, ExplorationPlayer target, ExchangeType type, int skillId) {
        if (type != ExchangeType.MULTI_CRAFT_CRAFTER && type != ExchangeType.MULTI_CRAFT_CUSTOMER) {
            throw new IllegalArgumentException("Invalid secure craft type");
        }

        final ExplorationPlayer crafter = type == ExchangeType.MULTI_CRAFT_CRAFTER ? initiator : target;
        final ExplorationPlayer customer = crafter == initiator ? target : initiator;

        if (crafter == customer || !skills(crafter).contains(skillId)) {
            throw new IllegalArgumentException("The crafter cannot craft with this skill");
        }

        return new SecureCraftRequest(initiator, target, type, skillId, this);
    }

    /**
     * Get the job and the skill of the crafter
     *
     * @return The job, or null if the crafter can no longer use the skill
     */
    public @Nullable GameJob crafterJob(ExplorationPlayer crafter, int skillId) {
        if (!skills(crafter).contains(skillId)) {
            return null;
        }

        return jobService.currentJob(crafter.player());
    }

    CraftService craftService() {
        return craftService;
    }

    /**
     * Send the craft skills of the crafter to the players of its new map
     */
    private final class RefreshOnMapJoined implements Listener<MapJoined> {
        private final ExplorationPlayer player;

        private RefreshOnMapJoined(ExplorationPlayer player) {
            this.player = player;
        }

        @Override
        public void on(MapJoined event) {
            if (player.player().jobs().publicMode()) {
                refresh(player);
            }
        }

        @Override
        public Class<MapJoined> event() {
            return MapJoined.class;
        }
    }

    /**
     * Update the craft skills of the crafter when he moves : he must stay next to a workshop
     */
    private final class RefreshOnMove implements Listener<PlayerMoveFinished> {
        @Override
        public void on(PlayerMoveFinished event) {
            if (event.player().player().jobs().publicMode()) {
                refresh(event.player());
            }
        }

        @Override
        public Class<PlayerMoveFinished> event() {
            return PlayerMoveFinished.class;
        }
    }

    /**
     * Update the craft skills of the crafter when he's teleported on the map
     */
    private final class RefreshOnCellChanged implements Listener<CellChanged> {
        @Override
        public void on(CellChanged event) {
            if (event.player().player().jobs().publicMode()) {
                refresh(event.player());
            }
        }

        @Override
        public Class<CellChanged> event() {
            return CellChanged.class;
        }
    }

    /**
     * Remove the player from the craftsmen book when he leaves the exploration (disconnected or in fight)
     */
    private final class RemoveFromBook implements Listener<StopExploration> {
        private final ExplorationPlayer player;

        private RemoveFromBook(ExplorationPlayer player) {
            this.player = player;
        }

        @Override
        public void on(StopExploration event) {
            book().remove(player);
        }

        @Override
        public Class<StopExploration> event() {
            return StopExploration.class;
        }
    }

    /**
     * Update the craft skills of the crafter when the job tool is changed
     */
    private final class RefreshOnToolChanged implements Listener<EquipmentChanged> {
        private final ExplorationPlayer player;

        private RefreshOnToolChanged(ExplorationPlayer player) {
            this.player = player;
        }

        @Override
        public void on(EquipmentChanged event) {
            if (event.slot() == WeaponSlot.SLOT_ID && player.player().jobs().publicMode()) {
                refresh(player);
            }
        }

        @Override
        public Class<EquipmentChanged> event() {
            return EquipmentChanged.class;
        }
    }
}
