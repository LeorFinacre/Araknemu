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

package fr.quatrevieux.araknemu.game.admin.player;

import fr.quatrevieux.araknemu.common.account.Permission;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.admin.AbstractCommand;
import fr.quatrevieux.araknemu.game.admin.AdminPerformer;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.quest.GameQuest;
import fr.quatrevieux.araknemu.game.quest.QuestException;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import org.kohsuke.args4j.Argument;

import java.util.stream.Collectors;

/**
 * Display and manage the quests of the player
 */
public final class Quests extends AbstractCommand<Quests.Arguments> {
    private final GamePlayer player;
    private final QuestService service;

    public Quests(GamePlayer player, QuestService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Display and manage the quests of the player")
                    .line("Actions:")
                    .line("  list : display the quests of the player, with the objectives of the current step (default action)")
                    .line("  start [quest id] : start a quest")
                    .line("  validate [objective id] : validate an objective of the current step of a quest")
                    .line("  step [quest id] : validate all the objectives of the current step of a quest")
                    .line("  forget [quest id] : remove a quest, to be able to start it again")
                    .example("quest", "Display the quests of the current player")
                    .example("quest start 3", "Start the quest 3")
                    .example("@John quest validate 32", "Validate the objective 32 of a quest of John")
            )
            .requires(Permission.MANAGE_PLAYER)
            .arguments(Arguments::new)
        ;
    }

    @Override
    public String name() {
        return "quest";
    }

    @Override
    public void execute(AdminPerformer performer, Arguments arguments) {
        switch (arguments.action) {
            case "list":
                list(performer);
                return;

            case "start":
                try {
                    service.start(player, arguments.id);
                    performer.success("The quest {} is started", arguments.id);
                } catch (QuestException e) {
                    performer.error(String.valueOf(e.getMessage()));
                }
                return;

            case "validate":
                if (service.validate(player, arguments.id)) {
                    performer.success("The objective {} is validated", arguments.id);
                } else {
                    performer.error("The objective {} is not part of the current step of a quest, or is already validated", arguments.id);
                }
                return;

            case "step":
                validateStep(performer, arguments.id);
                return;

            case "forget":
                if (service.forget(player, arguments.id)) {
                    performer.success("The quest {} is removed", arguments.id);
                } else {
                    performer.error("The quest {} is not started", arguments.id);
                }
                return;

            default:
                performer.error("Invalid action {}", arguments.action);
        }
    }

    private void list(AdminPerformer performer) {
        if (player.quests().all().isEmpty()) {
            performer.info("The player has no quest");
            return;
        }

        for (GameQuest quest : player.quests().all()) {
            if (quest.finished()) {
                performer.info("Quest {} : finished", quest.id());
                continue;
            }

            final QuestStep step = service.step(quest.stepId());
            final String objectives = step == null ? "" : service.objectives(player, step).stream()
                .map(objective -> objective.id() + (quest.validated(objective.id()) ? " (validated)" : ""))
                .collect(Collectors.joining(", "))
            ;

            performer.info("Quest {} : step {}, objectives {}", quest.id(), quest.stepId(), objectives);
        }
    }

    private void validateStep(AdminPerformer performer, int questId) {
        final GameQuest quest = player.quests().get(questId);
        final QuestStep step = quest == null || quest.finished() ? null : service.step(quest.stepId());

        if (step == null) {
            performer.error("The quest {} is not in progress", questId);
            return;
        }

        for (QuestObjective objective : service.objectives(player, step)) {
            service.validate(player, objective.id());
        }

        performer.success("The step {} of the quest {} is completed", step.id(), questId);
    }

    public static final class Arguments {
        @Argument(index = 0, metaVar = "ACTION", usage = "The action : list, start, validate, step or forget")
        private String action = "list";

        @Argument(index = 1, metaVar = "ID", usage = "The quest id, or the objective id for the validate action")
        private int id = 0;
    }
}
