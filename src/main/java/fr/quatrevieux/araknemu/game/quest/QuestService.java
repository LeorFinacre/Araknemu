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

package fr.quatrevieux.araknemu.game.quest;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerQuest;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerQuestRepository;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.data.world.repository.quest.QuestObjectiveRepository;
import fr.quatrevieux.araknemu.data.world.repository.quest.QuestRepository;
import fr.quatrevieux.araknemu.data.world.repository.quest.QuestStepRepository;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.JobException;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.spell.SpellBook;
import fr.quatrevieux.araknemu.game.spell.SpellLevels;
import fr.quatrevieux.araknemu.game.spell.SpellService;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.Function;

/**
 * Handle the quests : start, objectives validation, steps rewards
 */
public final class QuestService implements EventsSubscriber {
    /**
     * Information messages (Im) : the client displays the quest name from its id
     */
    private static final int MESSAGE_STARTED = 54;
    private static final int MESSAGE_UPDATED = 55;
    private static final int MESSAGE_FINISHED = 56;

    private final QuestRepository questRepository;
    private final QuestStepRepository stepRepository;
    private final QuestObjectiveRepository objectiveRepository;
    private final PlayerQuestRepository playerQuestRepository;
    private final ItemService itemService;
    private final SpellService spellService;
    private final JobService jobService;

    private @MonotonicNonNull Map<Integer, Quest> quests;
    private @MonotonicNonNull Map<Integer, QuestStep> steps;
    private @MonotonicNonNull Map<Integer, QuestObjective> objectives;

    public QuestService(QuestRepository questRepository, QuestStepRepository stepRepository, QuestObjectiveRepository objectiveRepository, PlayerQuestRepository playerQuestRepository, ItemService itemService, SpellService spellService, JobService jobService) {
        this.questRepository = questRepository;
        this.stepRepository = stepRepository;
        this.objectiveRepository = objectiveRepository;
        this.playerQuestRepository = playerQuestRepository;
        this.itemService = itemService;
        this.spellService = spellService;
        this.jobService = jobService;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    load(event.player());
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
        };
    }

    /**
     * Get a quest
     *
     * @return The quest, or null if it does not exist
     */
    public @Nullable Quest quest(int questId) {
        return quests().get(questId);
    }

    /**
     * Get a quest step
     *
     * @return The step, or null if it does not exist
     */
    public @Nullable QuestStep step(int stepId) {
        return steps().get(stepId);
    }

    /**
     * Get a quest objective
     *
     * @return The objective, or null if it does not exist
     */
    public @Nullable QuestObjective objective(int objectiveId) {
        return objectives().get(objectiveId);
    }

    /**
     * Start a quest : the player starts at its first step
     *
     * @throws QuestException When the quest does not exist, has no step, or is already started
     */
    public GameQuest start(GamePlayer player, int questId) {
        final Quest quest = quest(questId);

        final OptionalInt firstStep = quest == null ? OptionalInt.empty() : Arrays.stream(quest.steps()).findFirst();

        if (quest == null || !firstStep.isPresent()) {
            throw new QuestException("The quest " + questId + " does not exist");
        }

        if (player.quests().has(questId)) {
            throw new QuestException("The quest " + questId + " is already started");
        }

        final GameQuest started = new GameQuest(quest, new PlayerQuest(player.id(), questId, firstStep.getAsInt()));

        player.quests().add(started);
        playerQuestRepository.add(started.entity());
        player.send(new Information(MESSAGE_STARTED, questId));

        return started;
    }

    /**
     * Remove a quest of the player, to be able to start it again
     *
     * @return false if the quest is not started
     */
    public boolean forget(GamePlayer player, int questId) {
        final GameQuest quest = player.quests().remove(questId);

        if (quest == null) {
            return false;
        }

        playerQuestRepository.delete(quest.entity());

        return true;
    }

    /**
     * Get the started and not finished quest of the player, whose current step contains the objective not yet validated
     *
     * @return The quest, or null if the objective cannot be validated
     */
    public @Nullable GameQuest pending(GamePlayer player, int objectiveId) {
        for (GameQuest quest : player.quests().all()) {
            if (quest.finished() || quest.validated(objectiveId)) {
                continue;
            }

            final QuestStep step = step(quest.stepId());

            if (step != null && contains(step.objectives(), objectiveId)) {
                return quest;
            }
        }

        return null;
    }

    /**
     * Validate an objective of the current step of a quest
     * When all the objectives of the step are validated, the rewards are given, and the next step starts
     *
     * @return false if the objective cannot be validated
     */
    public boolean validate(GamePlayer player, int objectiveId) {
        final GameQuest quest = pending(player, objectiveId);

        if (quest == null) {
            return false;
        }

        quest.validate(objectiveId);

        final QuestStep step = step(quest.stepId());

        if (step != null && completed(quest, step)) {
            reward(player, step);

            if (quest.next()) {
                player.send(new Information(MESSAGE_FINISHED, quest.id()));
            } else {
                player.send(new Information(MESSAGE_UPDATED, quest.id()));
            }
        } else {
            player.send(new Information(MESSAGE_UPDATED, quest.id()));
        }

        playerQuestRepository.add(quest.entity());

        return true;
    }

    private boolean completed(GameQuest quest, QuestStep step) {
        for (int objective : step.objectives()) {
            if (!quest.validated(objective)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Give the rewards of a completed step
     */
    private void reward(GamePlayer player, QuestStep step) {
        if (step.experience() > 0) {
            player.properties().experience().add(step.experience());
        }

        final long kamas = step.kamas();

        if (kamas > 0) {
            player.inventory().addKamas(kamas);
        }

        for (Map.Entry<Integer, @Positive Integer> item : step.items().entrySet()) {
            player.inventory().add(itemService.create(item.getKey()), item.getValue());
        }

        learnEmotes(player, step);
        learnJobs(player, step);

        for (int spellId : step.spells()) {
            learnSpell(player, spellId);
        }
    }

    private void learnEmotes(GamePlayer player, QuestStep step) {
        for (int emoteId : step.emotes()) {
            final Emote emote = Emote.byId(emoteId);

            if (emote != null && !player.emotes().has(emote)) {
                player.emotes().learn(emote);
            }
        }
    }

    private void learnJobs(GamePlayer player, QuestStep step) {
        for (int jobId : step.jobs()) {
            final Job job = Job.byId(jobId);

            if (job != null && !player.jobs().has(job)) {
                try {
                    jobService.learn(player, job);
                } catch (JobException e) {
                    // The job cannot be learned (too many jobs...) : ignore the reward
                }
            }
        }
    }

    private void learnSpell(GamePlayer player, int spellId) {
        final SpellLevels spell;

        try {
            spell = spellService.get(spellId);
        } catch (EntityNotFoundException e) {
            return;
        }

        final SpellBook spells = player.properties().spells();

        if (spells.canLearn(spell)) {
            spells.learn(spell);
        }
    }

    private void load(GamePlayer player) {
        for (PlayerQuest entity : playerQuestRepository.byPlayer(player.id())) {
            final Quest quest = quest(entity.questId());

            if (quest != null) {
                player.quests().add(new GameQuest(quest, entity));
            }
        }
    }

    private static boolean contains(int[] values, int value) {
        for (int current : values) {
            if (current == value) {
                return true;
            }
        }

        return false;
    }

    private synchronized Map<Integer, Quest> quests() {
        if (quests == null) {
            quests = index(questRepository.all(), Quest::id);
        }

        return quests;
    }

    private synchronized Map<Integer, QuestStep> steps() {
        if (steps == null) {
            steps = index(stepRepository.all(), QuestStep::id);
        }

        return steps;
    }

    private synchronized Map<Integer, QuestObjective> objectives() {
        if (objectives == null) {
            objectives = index(objectiveRepository.all(), QuestObjective::id);
        }

        return objectives;
    }

    private static <T> Map<Integer, T> index(Iterable<T> entities, Function<T, Integer> id) {
        final Map<Integer, T> indexed = new HashMap<>();

        for (T entity : entities) {
            indexed.put(id.apply(entity), entity);
        }

        return indexed;
    }
}
