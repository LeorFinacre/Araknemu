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

package fr.quatrevieux.araknemu.game.exploration.interactive;

import fr.arakne.utils.maps.serializer.CellData;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.data.world.repository.environment.InteractiveObjectTemplateRepository;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.event.GameStopped;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Skill;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Supplier;

/**
 * Service for handle interactive objects of maps
 *
 * Objects are created from the map cells data : a cell contains an interactive object
 * if its layer 2 object number corresponds to an interactive object template
 */
public final class InteractiveObjectService implements PreloadableService, EventsSubscriber {
    private final InteractiveObjectTemplateRepository repository;
    private final ScheduledExecutorService executor;
    private final Map<Integer, Skill> skills = new ConcurrentHashMap<>();
    private final Supplier<Collection<? extends Skill>> lazySkills;

    private final Map<Integer, InteractiveObjectTemplate> templates = new ConcurrentHashMap<>();
    private final Map<Integer, Map<Integer, InteractiveObject>> objectsByMap = new ConcurrentHashMap<>();
    private volatile boolean loaded = false;
    private volatile boolean skillsLoaded = false;

    public InteractiveObjectService(InteractiveObjectTemplateRepository repository, ScheduledExecutorService executor, Skill[] skills) {
        this(repository, executor, skills, Collections::emptyList);
    }

    /**
     * @param repository The interactive object templates repository
     * @param executor The executor used for respawn objects
     * @param skills The supported skills
     * @param lazySkills Skills loaded on the first call of {@link InteractiveObjectService#skill(int)}, used for skills which depend on database data (like job skills)
     */
    public InteractiveObjectService(InteractiveObjectTemplateRepository repository, ScheduledExecutorService executor, Skill[] skills, Supplier<Collection<? extends Skill>> lazySkills) {
        this.repository = repository;
        this.executor = executor;
        this.lazySkills = lazySkills;

        for (Skill skill : skills) {
            this.skills.put(skill.id(), skill);
        }
    }

    @Override
    public void preload(Logger logger) {
        logger.info("Loading interactive objects...");
        loadTemplates();
        logger.info("{} interactive objects loaded", templates.size());
    }

    @Override
    public String name() {
        return "map.interactive";
    }

    /**
     * Get an interactive object
     *
     * @param map The map
     * @param cell The cell id of the object
     *
     * @return The object, or null if there is no interactive object on the cell
     */
    public @Nullable InteractiveObject get(ExplorationMap map, int cell) {
        return objects(map).get(cell);
    }

    /**
     * Get all interactive objects of the map
     *
     * @param map The map
     */
    public Collection<InteractiveObject> all(ExplorationMap map) {
        return objects(map).values();
    }

    /**
     * Get a skill by its id
     *
     * @param id The skill id
     *
     * @return The skill, or null if the skill is not supported
     */
    public @Nullable Skill skill(int id) {
        if (!skillsLoaded) {
            loadSkills();
        }

        return skills.get(id);
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<GameStopped>() {
                @Override
                public void on(GameStopped event) {
                    executor.shutdownNow();
                }

                @Override
                public Class<GameStopped> event() {
                    return GameStopped.class;
                }
            },
        };
    }

    private Map<Integer, InteractiveObject> objects(ExplorationMap map) {
        return objectsByMap.computeIfAbsent(map.id(), id -> createObjects(map));
    }

    private Map<Integer, InteractiveObject> createObjects(ExplorationMap map) {
        if (!loaded) {
            loadTemplates();
        }

        final Map<Integer, InteractiveObject> objects = new HashMap<>();
        final CellData[] cells = map.template().cells();

        for (int cellId = 0; cellId < map.size() && cellId < cells.length; ++cellId) {
            final InteractiveObjectTemplate template = templates.get(cells[cellId].layer2().number());

            if (template != null) {
                objects.put(cellId, new InteractiveObject(map.get(cellId), template, executor));
            }
        }

        return objects;
    }

    private synchronized void loadSkills() {
        if (skillsLoaded) {
            return;
        }

        for (Skill skill : lazySkills.get()) {
            skills.putIfAbsent(skill.id(), skill);
        }

        skillsLoaded = true;
    }

    private synchronized void loadTemplates() {
        if (loaded) {
            return;
        }

        for (InteractiveObjectTemplate template : repository.all()) {
            templates.put(template.id(), template);
        }

        loaded = true;
    }
}
