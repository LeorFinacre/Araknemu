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

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerQuest;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerQuestRepository;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.ResponseActionRepository;
import fr.quatrevieux.araknemu.data.world.repository.quest.QuestObjectiveRepository;
import fr.quatrevieux.araknemu.data.world.repository.quest.QuestRepository;
import fr.quatrevieux.araknemu.data.world.repository.quest.QuestStepRepository;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.condition.PlayerCondition;
import fr.quatrevieux.araknemu.game.condition.PlayerConditions;
import fr.quatrevieux.araknemu.game.exploration.event.ExplorationPlayerCreated;
import fr.quatrevieux.araknemu.game.fight.fighter.event.PlayerFighterCreated;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.quest.event.QuestStateChanged;
import fr.quatrevieux.araknemu.game.quest.listener.CaptureKralamoureSoul;
import fr.quatrevieux.araknemu.game.quest.listener.RefreshNpcQuestMarkers;
import fr.quatrevieux.araknemu.game.quest.listener.ValidateFightObjectives;
import fr.quatrevieux.araknemu.game.quest.listener.ValidateMapObjectives;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Function;

/**
 * Handle the quests : start, objectives validation, steps rewards
 *
 * The objectives of a step can have a condition (like the player race) : an objective is applicable only if the
 * player satisfies its condition, and only the applicable objectives must be validated to complete the step.
 * The "go back to see" objectives can be validated only when all the other objectives of the step are validated.
 */
public final class QuestService implements EventsSubscriber {
    /**
     * Information messages (Im) : the client displays the quest name from its id
     */
    private static final int MESSAGE_STARTED = 54;
    private static final int MESSAGE_UPDATED = 55;
    private static final int MESSAGE_FINISHED = 56;

    /**
     * The npc dialog action which validates an objective
     */
    private static final String DIALOG_VALIDATION_ACTION = "QUEST_OBJ";

    private final QuestRepository questRepository;
    private final QuestStepRepository stepRepository;
    private final QuestObjectiveRepository objectiveRepository;
    private final PlayerQuestRepository playerQuestRepository;
    private final ResponseActionRepository responseActionRepository;
    private final ConditionParser conditionParser;
    private final QuestRewards rewards;
    private final QuestSouls souls;
    private final NpcQuestMarkers markers = new NpcQuestMarkers();

    private @MonotonicNonNull Map<Integer, Quest> quests;
    private @MonotonicNonNull Map<Integer, QuestStep> steps;
    private @MonotonicNonNull Map<Integer, QuestObjective> objectives;
    private @MonotonicNonNull Map<Integer, PlayerCondition> conditions;
    private @MonotonicNonNull Set<Integer> dialogObjectives;

    public QuestService(QuestRepository questRepository, QuestStepRepository stepRepository, QuestObjectiveRepository objectiveRepository, PlayerQuestRepository playerQuestRepository, ResponseActionRepository responseActionRepository, ConditionParser conditionParser, QuestRewards rewards, QuestSouls souls) {
        this.questRepository = questRepository;
        this.stepRepository = stepRepository;
        this.objectiveRepository = objectiveRepository;
        this.playerQuestRepository = playerQuestRepository;
        this.responseActionRepository = responseActionRepository;
        this.conditionParser = conditionParser;
        this.rewards = rewards;
        this.souls = souls;
    }

    @Override
    public Listener[] listeners() {
        final QuestService service = this;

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
            new Listener<ExplorationPlayerCreated>() {
                @Override
                public void on(ExplorationPlayerCreated event) {
                    event.player().dispatcher().add(new ValidateMapObjectives(event.player().player(), service));
                    event.player().dispatcher().add(new RefreshNpcQuestMarkers(event.player(), markers));
                }

                @Override
                public Class<ExplorationPlayerCreated> event() {
                    return ExplorationPlayerCreated.class;
                }
            },
            new Listener<PlayerFighterCreated>() {
                @Override
                public void on(PlayerFighterCreated event) {
                    event.fighter().dispatcher().add(new ValidateFightObjectives(event.fighter(), service));
                    event.fighter().dispatcher().add(new CaptureKralamoureSoul(event.fighter(), souls));
                }

                @Override
                public Class<PlayerFighterCreated> event() {
                    return PlayerFighterCreated.class;
                }
            },
        };
    }

    /**
     * Get the npc quest markers
     */
    public NpcQuestMarkers markers() {
        return markers;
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
     * Get the objectives of the step applicable to the player (i.e. the player satisfies their condition)
     */
    public List<QuestObjective> objectives(GamePlayer player, QuestStep step) {
        final List<QuestObjective> applicable = new ArrayList<>();

        for (int objectiveId : step.objectives()) {
            final QuestObjective objective = objective(objectiveId);

            if (objective != null && condition(objective).check(player)) {
                applicable.add(objective);
            }
        }

        return applicable;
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

        // A finished repeatable quest is started again, from its first step
        if (!player.quests().canStart(questId)) {
            throw new QuestException("The quest " + questId + " is already started");
        }

        final GameQuest started = new GameQuest(quest, new PlayerQuest(player.id(), questId, firstStep.getAsInt()));

        player.quests().add(started);
        playerQuestRepository.add(started.entity());
        player.send(new Information(MESSAGE_STARTED, questId));
        player.dispatch(new QuestStateChanged(started));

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
     * Get the ongoing quest of the player whose current step contains the objective, not yet validated and applicable
     *
     * @return The quest, or null if the objective cannot be validated
     */
    public @Nullable GameQuest pending(GamePlayer player, int objectiveId) {
        for (GameQuest quest : player.quests().all()) {
            if (quest.finished() || quest.validated(objectiveId)) {
                continue;
            }

            final QuestStep step = step(quest.stepId());

            if (step == null) {
                continue;
            }

            final List<QuestObjective> applicable = objectives(player, step);

            for (QuestObjective objective : applicable) {
                if (objective.id() == objectiveId && available(quest, step, objective, applicable)) {
                    return quest;
                }
            }
        }

        return null;
    }

    /**
     * Get all the objectives of the player which can be validated
     */
    public List<QuestObjective> pendingObjectives(GamePlayer player) {
        final List<QuestObjective> pending = new ArrayList<>();

        for (GameQuest quest : player.quests().all()) {
            final QuestStep step = quest.finished() ? null : step(quest.stepId());

            if (step == null) {
                continue;
            }

            final List<QuestObjective> applicable = objectives(player, step);

            for (QuestObjective objective : applicable) {
                if (!quest.validated(objective.id()) && available(quest, step, objective, applicable)) {
                    pending.add(objective);
                }
            }
        }

        return pending;
    }

    /**
     * Check if the objective can be completed : it's pending, and the player has the required items (for the "show" and "bring" objectives), or the required souls (for the "bring soul" objectives)
     */
    public boolean canComplete(GamePlayer player, int objectiveId) {
        if (pending(player, objectiveId) == null) {
            return false;
        }

        final QuestObjective objective = objective(objectiveId);

        if (objective == null) {
            return true;
        }

        if (objective.type() == QuestObjective.BRING_SOUL) {
            return souls.count(player, monsterId(objective)) >= quantity(objective);
        }

        return !requiresItems(objective) || PlayerConditions.quantity(player, itemId(objective)) >= quantity(objective);
    }

    /**
     * Complete an objective : the items of a "bring" objective, or the souls of a "bring soul" objective, are removed, and the objective is validated
     *
     * @return false if the objective cannot be completed
     *
     * @see QuestService#canComplete(GamePlayer, int)
     */
    public boolean complete(GamePlayer player, int objectiveId) {
        if (!canComplete(player, objectiveId)) {
            return false;
        }

        final QuestObjective objective = objective(objectiveId);

        if (objective != null && objective.type() == QuestObjective.BRING_ITEM) {
            removeItems(player, itemId(objective), quantity(objective));
        } else if (objective != null && objective.type() == QuestObjective.BRING_SOUL) {
            souls.take(player, monsterId(objective), quantity(objective));
        }

        return validate(player, objectiveId);
    }

    /**
     * Validate an objective of the current step of a quest, without checking the items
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

        if (step != null && completed(player, quest, step)) {
            rewards.give(player, step);

            if (quest.next()) {
                rewards.finish(player, quest.quest());
                player.send(new Information(MESSAGE_FINISHED, quest.id()));
            } else {
                player.send(new Information(MESSAGE_UPDATED, quest.id()));
            }

            playerQuestRepository.add(quest.entity());
            player.dispatch(new QuestStateChanged(quest));

            return true;
        }

        player.send(new Information(MESSAGE_UPDATED, quest.id()));
        playerQuestRepository.add(quest.entity());

        return true;
    }

    /**
     * The player talks to a npc : complete the npc objectives (go to see, go back to see, show items and bring items)
     * The objectives validated by a dialog response are ignored
     *
     * @param player The player
     * @param npcTemplateId The npc template id
     */
    public void talkTo(GamePlayer player, int npcTemplateId) {
        final Set<Integer> validatedObjectives = new HashSet<>();
        boolean validated;

        // Validating an objective can make another one available (like a "go back to see" objective)
        do {
            validated = false;

            for (QuestObjective objective : pendingObjectives(player)) {
                if (isNpcObjective(objective) && intParameter(objective, 0, -1) == npcTemplateId && !validatedByDialog(objective.id())) {
                    if (complete(player, objective.id())) {
                        validated = true;
                        validatedObjectives.add(objective.id());
                    }
                }
            }
        } while (validated);

        player.quests().setValidatedOnTalk(validatedObjectives);
    }

    /**
     * Get an integer parameter of an objective
     *
     * @param objective The objective
     * @param index The parameter index
     * @param defaultValue Value to use when the parameter is missing or is not an integer
     */
    public static int intParameter(QuestObjective objective, @NonNegative int index, int defaultValue) {
        final String[] parameters = objective.parameters();

        if (index >= parameters.length) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(parameters[index].trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Check if the objective is validated by a npc dialog response, instead of when talking to the npc
     */
    private synchronized boolean validatedByDialog(int objectiveId) {
        if (dialogObjectives == null) {
            final Set<Integer> ids = new HashSet<>();

            for (List<ResponseAction> actions : responseActionRepository.all().values()) {
                for (ResponseAction action : actions) {
                    if (DIALOG_VALIDATION_ACTION.equals(action.action())) {
                        // Several objectives can be validated by the same action, separated by a comma. Invalid ids are ignored
                        Arrays.stream(StringUtils.split(action.arguments(), ","))
                            .map(String::trim)
                            .filter(StringUtils::isNumeric)
                            .forEach(id -> ids.add(Integer.parseInt(id)))
                        ;
                    }
                }
            }

            dialogObjectives = ids;
        }

        return dialogObjectives.contains(objectiveId);
    }

    /**
     * Check if the objective can be validated, regarding the other objectives :
     * - a "go back to see" objective is available only when all the other objectives are validated
     * - for a sequential step, only the first objective not yet validated is available
     */
    private static boolean available(GameQuest quest, QuestStep step, QuestObjective objective, List<QuestObjective> applicable) {
        if (step.sequential()) {
            return applicable.stream()
                .filter(other -> !quest.validated(other.id()))
                .findFirst()
                .map(first -> first.id() == objective.id())
                .orElse(false)
            ;
        }

        if (objective.type() != QuestObjective.TALK_AGAIN) {
            return true;
        }

        return applicable.stream().allMatch(other -> other.id() == objective.id() || quest.validated(other.id()));
    }

    private boolean completed(GamePlayer player, GameQuest quest, QuestStep step) {
        return objectives(player, step).stream().allMatch(objective -> quest.validated(objective.id()));
    }

    private void load(GamePlayer player) {
        for (PlayerQuest entity : playerQuestRepository.byPlayer(player.id())) {
            final Quest quest = quest(entity.questId());

            if (quest != null) {
                player.quests().add(new GameQuest(quest, entity));
            }
        }
    }

    private synchronized PlayerCondition condition(QuestObjective objective) {
        if (conditions == null) {
            conditions = new HashMap<>();
        }

        return conditions.computeIfAbsent(objective.id(), id -> conditionParser.parse(objective.condition()));
    }

    private static boolean isNpcObjective(QuestObjective objective) {
        switch (objective.type()) {
            case QuestObjective.TALK:
            case QuestObjective.SHOW_ITEM:
            case QuestObjective.BRING_ITEM:
            case QuestObjective.TALK_AGAIN:
            case QuestObjective.BRING_SOUL:
                return true;

            default:
                return false;
        }
    }

    private static boolean requiresItems(QuestObjective objective) {
        return objective.type() == QuestObjective.SHOW_ITEM || objective.type() == QuestObjective.BRING_ITEM;
    }

    /**
     * The item template of a show or bring objective (second parameter)
     */
    private static int itemId(QuestObjective objective) {
        return intParameter(objective, 1, 0);
    }

    /**
     * The monster template of a bring soul objective (second parameter)
     */
    private static int monsterId(QuestObjective objective) {
        return intParameter(objective, 1, 0);
    }

    /**
     * The quantity of a show or bring objective (third parameter, 1 by default)
     */
    private static int quantity(QuestObjective objective) {
        return Math.max(intParameter(objective, 2, 1), 1);
    }

    private static void removeItems(GamePlayer player, int itemId, int quantity) {
        final List<InventoryEntry> entries = new ArrayList<>();

        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == itemId) {
                entries.add(entry);
            }
        }

        int remaining = quantity;

        for (InventoryEntry entry : entries) {
            final int toRemove = Math.min(entry.quantity(), remaining);

            if (toRemove <= 0) {
                continue;
            }

            entry.remove(toRemove);
            remaining -= toRemove;

            if (remaining <= 0) {
                break;
            }
        }

        final int removed = quantity - remaining;

        if (removed > 0) {
            player.send(ItemInformation.lost(removed, itemId));
        }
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
