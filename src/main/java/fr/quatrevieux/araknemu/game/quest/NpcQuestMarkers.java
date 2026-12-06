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

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;
import fr.quatrevieux.araknemu.game.exploration.npc.NpcSprite;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.NpcQuestion;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.Response;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.dialog.NextQuestion;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.quest.StartQuest;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Display a marker ("!") over the npcs which offer a quest to the player
 *
 * A npc offers a quest when its dialog, from the question displayed to the player, leads to a response
 * which starts a quest, and this response is available to the player (the quest is not already started)
 */
public final class NpcQuestMarkers {
    /**
     * The npc extra clip of a simple quest offered to the player
     */
    public static final int QUEST_MARKER = 4;

    /**
     * Maximum number of questions to explore for a npc
     */
    private static final int MAX_QUESTIONS = 50;

    /**
     * Check if the npc offers a quest to the player
     */
    public boolean offersQuest(GameNpc npc, ExplorationPlayer player) {
        final NpcQuestion first = npc.question(player).orElse(null);

        if (first == null) {
            return false;
        }

        final Deque<NpcQuestion> questions = new ArrayDeque<>();
        final Set<Integer> visited = new HashSet<>();

        questions.add(first);

        while (!questions.isEmpty() && visited.size() < MAX_QUESTIONS) {
            final NpcQuestion question = questions.remove();

            if (!visited.add(question.id())) {
                continue;
            }

            for (Response response : question.responses(player)) {
                if (startsQuest(response, player, questions)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Check if the response starts a quest, and add its next question to the questions to check
     */
    private boolean startsQuest(Response response, ExplorationPlayer player, Deque<NpcQuestion> questions) {
        for (Action action : response.actions()) {
            if (action instanceof StartQuest && ((StartQuest) action).startable(player)) {
                return true;
            }

            if (action instanceof NextQuestion) {
                final NpcQuestion next = ((NextQuestion) action).next(player);

                if (next != null) {
                    questions.add(next);
                }
            }
        }

        return false;
    }

    /**
     * Get the sprite of the npc for the player : with the quest marker if the npc offers a quest
     */
    public Sprite sprite(GameNpc npc, ExplorationPlayer player) {
        return new NpcSprite(npc, extraClip(npc, player));
    }

    /**
     * Get the extra clip to display over the npc for the player
     *
     * The quest marker of the npc template is ignored : it is displayed only if the npc offers a quest to the player
     *
     * @return The quest marker if the npc offers a quest, else the extra clip of the npc template (-1 for none)
     */
    public int extraClip(GameNpc npc, ExplorationPlayer player) {
        if (offersQuest(npc, player)) {
            return QUEST_MARKER;
        }

        return npc.extraClip() == QUEST_MARKER ? -1 : npc.extraClip();
    }

    /**
     * Get the sprites of the map, with the quest markers of the npcs
     *
     * @param map The map
     * @param player The player who will receive the sprites
     */
    public Collection<Sprite> sprites(ExplorationMap map, ExplorationPlayer player) {
        final Map<Integer, Sprite> npcs = new HashMap<>();

        for (GameNpc npc : npcs(map)) {
            npcs.put(npc.id(), sprite(npc, player));
        }

        final List<Sprite> sprites = new ArrayList<>();

        for (Sprite sprite : map.sprites()) {
            final @Nullable Sprite npcSprite = npcs.get(sprite.id());

            sprites.add(npcSprite != null ? npcSprite : sprite);
        }

        return sprites;
    }

    /**
     * Get the npcs of the map
     */
    public List<GameNpc> npcs(ExplorationMap map) {
        final List<GameNpc> npcs = new ArrayList<>();

        for (ExplorationCreature creature : map.creatures()) {
            if (creature instanceof GameNpc) {
                npcs.add((GameNpc) creature);
            }
        }

        return npcs;
    }
}
