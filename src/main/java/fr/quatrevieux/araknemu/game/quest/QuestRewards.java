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
import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.JobException;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.spell.SpellBook;
import fr.quatrevieux.araknemu.game.spell.SpellLevels;
import fr.quatrevieux.araknemu.game.spell.SpellService;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import org.checkerframework.checker.index.qual.Positive;

import java.util.Map;

/**
 * Give the rewards of a completed quest step : experience, kamas, items, emotes, jobs and spells
 */
public final class QuestRewards {
    private final ItemService itemService;
    private final SpellService spellService;
    private final JobService jobService;
    private final double xpRate;

    /**
     * @param xpRate The multiplier of the experience given by the quest steps
     */
    public QuestRewards(ItemService itemService, SpellService spellService, JobService jobService, double xpRate) {
        this.itemService = itemService;
        this.spellService = spellService;
        this.jobService = jobService;
        this.xpRate = xpRate;
    }

    /**
     * Give the rewards of the step to the player
     */
    public void give(GamePlayer player, QuestStep step) {
        final long experience = Math.max(Math.round(step.experience() * xpRate), 0);

        if (experience > 0) {
            player.properties().experience().add(experience);
            player.send(ItemInformation.experienceEarned(experience));
        }

        final long kamas = step.kamas();

        if (kamas > 0) {
            player.inventory().addKamas(kamas);
            player.send(Information.kamasEarned(kamas));
        }

        for (Map.Entry<Integer, @Positive Integer> item : step.items().entrySet()) {
            player.inventory().add(itemService.create(item.getKey()), item.getValue());
            player.send(ItemInformation.obtained(item.getValue(), item.getKey()));
        }

        learnEmotes(player, step);
        learnJobs(player, step);

        for (int spellId : step.spells()) {
            learnSpell(player, spellId);
        }
    }

    /**
     * Give the rewards of the finished quest to the player : the alignment levels of the alignment quests
     * The levels are not given to a player without alignment, and are limited to the maximal alignment level
     */
    public void finish(GamePlayer player, Quest quest) {
        final int alignmentLevel = quest.alignmentLevel();

        if (alignmentLevel > 0) {
            player.properties().alignment().addLevel(alignmentLevel);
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
}
