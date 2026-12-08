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

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.value.Colors;
import fr.arakne.utils.value.constant.Gender;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Npc;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.NpcTemplate;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Question;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.data.world.entity.quest.Quest;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestStep;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.DialogService;
import fr.quatrevieux.araknemu.game.quest.event.QuestStateChanged;
import fr.quatrevieux.araknemu.game.quest.listener.RefreshNpcQuestMarkers;
import fr.quatrevieux.araknemu.network.game.out.game.SpriteExtraClip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NpcQuestMarkersTest extends GameBaseCase {
    private QuestService service;
    private NpcQuestMarkers markers;
    private ExplorationPlayer exploration;
    private NpcTemplate template;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(ResponseAction.class);
        dataSet.pushQuestStep(new QuestStep(10, new int[] {100}, 0, 0, new LinkedHashMap<>(), new int[0], new int[0], new int[0]));
        dataSet.pushQuestObjective(new QuestObjective(100, QuestObjective.TALK, new String[] {"472"}));
        dataSet.pushQuest(new Quest(3, new int[] {10}));

        // Direct start
        dataSet.pushQuestion(new Question(9100, new int[] {9200}, new String[] {}, ""));
        dataSet.pushResponseAction(new ResponseAction(9200, "START_QUEST", "3"));

        // Start after a question
        dataSet.pushQuestion(new Question(9101, new int[] {9201}, new String[] {}, ""));
        dataSet.pushResponseAction(new ResponseAction(9201, "NEXT", "9102"));
        dataSet.pushQuestion(new Question(9102, new int[] {9202}, new String[] {}, ""));
        dataSet.pushResponseAction(new ResponseAction(9202, "START_QUEST", "3"));

        // No quest, with a loop
        dataSet.pushQuestion(new Question(9103, new int[] {9203}, new String[] {}, ""));
        dataSet.pushResponseAction(new ResponseAction(9203, "NEXT", "9103"));

        template = new NpcTemplate(878, 40, 100, 100, Gender.MALE, new Colors(8158389, 13677665, 3683117), "0,20f9,2a5,1d5e,1b9e", -1, 9092, null);
        service = container.get(QuestService.class);
        markers = service.markers();
        exploration = explorationPlayer();
    }

    @Test
    void offersQuest() throws Exception {
        assertTrue(markers.offersQuest(npc(9100), exploration));
        assertTrue(markers.offersQuest(npc(9101), exploration));
        assertFalse(markers.offersQuest(npc(9103), exploration));

        service.start(gamePlayer(), 3);

        assertFalse(markers.offersQuest(npc(9100), exploration));
        assertFalse(markers.offersQuest(npc(9101), exploration));
    }

    @Test
    void sprite() throws Exception {
        GameNpc npc = npc(9100);

        assertTrue(markers.sprite(npc, exploration).toString().endsWith(";4;9092"));
        assertEquals(npc.sprite().toString().replace(";;9092", ";4;9092"), markers.sprite(npc, exploration).toString());

        service.start(gamePlayer(), 3);

        assertEquals(npc.sprite().toString(), markers.sprite(npc, exploration).toString());
    }

    @Test
    void refreshOnQuestStarted() throws Exception {
        ExplorationMap map = exploration.map();
        GameNpc npc = npc(9100);
        map.add(npc);
        requestStack.clear();

        new RefreshNpcQuestMarkers(exploration, markers).on(new QuestStateChanged(null));

        requestStack.assertOne(SpriteExtraClip.add(4, Collections.singletonList(npc.id())));
        assertTrue(markers.sprites(map, exploration).stream().anyMatch(sprite -> sprite.toString().contains(";4;9092")));

        service.start(gamePlayer(), 3);
        assertFalse(markers.sprites(map, exploration).stream().anyMatch(sprite -> sprite.toString().contains(";4;9092")));
        requestStack.assertOne(SpriteExtraClip.remove(Collections.singletonList(npc.id())));
    }

    @Test
    void templateQuestMarkerIgnoredWhenNoQuestOffered() throws Exception {
        template = new NpcTemplate(878, 40, 100, 100, Gender.MALE, new Colors(8158389, 13677665, 3683117), "0,20f9,2a5,1d5e,1b9e", 4, 9092, null);
        GameNpc npc = npc(9100);

        assertEquals(4, markers.extraClip(npc, exploration));
        assertEquals(-1, markers.extraClip(npc(9103), exploration));

        service.start(gamePlayer(), 3);

        assertEquals(-1, markers.extraClip(npc, exploration));
        assertTrue(markers.sprite(npc, exploration).toString().endsWith(";;9092"));
    }

    private GameNpc npc(int question) {
        Npc entity = new Npc(9000 + question, 878, new Position(10340, 82), Direction.SOUTH_EAST, new int[] {question});

        return new GameNpc(entity, template, container.get(DialogService.class).forNpc(entity), Collections.emptyList());
    }
}
