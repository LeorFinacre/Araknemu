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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.MapTriggerService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.ClickableCellAction;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.InteractiveObjectCellAction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ActivateObjectTest extends GameBaseCase {
    private MapTriggerService triggers;
    private ActivateObject skill;
    private InteractiveObject object;
    private ExplorationMap map;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        triggers = mock(MapTriggerService.class);
        skill = new ActivateObject(triggers);

        map = mock(ExplorationMap.class);
        object = mock(InteractiveObject.class);
        final ExplorationMapCell cell = mock(ExplorationMapCell.class);

        when(cell.id()).thenReturn(269);
        when(object.cell()).thenReturn(cell);
        when(object.map()).thenReturn(map);

        player = explorationPlayer();
    }

    @Test
    void values() {
        assertEquals(179, skill.id());
        assertTrue(skill.instant());
    }

    @Test
    void performTheActionsOfTheObjectCell() {
        final InteractiveObjectCellAction lever = action(InteractiveObjectCellAction.class, 269);
        final InteractiveObjectCellAction otherCell = action(InteractiveObjectCellAction.class, 270);
        final ClickableCellAction clickable = action(ClickableCellAction.class, 269);
        final CellAction trigger = action(CellAction.class, 269);

        when(triggers.forMap(map)).thenReturn(Arrays.asList(otherCell, clickable, trigger, lever));

        assertTrue(skill.start(player, object));

        verify(lever).perform(player);
        verify(otherCell, never()).perform(player);
        verify(clickable, never()).perform(player);
        verify(trigger, never()).perform(player);
    }

    @Test
    void withoutAction() {
        when(triggers.forMap(map)).thenReturn(Collections.emptyList());

        assertFalse(skill.start(player, object));
    }

    @Test
    void busyPlayer() {
        final InteractiveObjectCellAction lever = action(InteractiveObjectCellAction.class, 269);

        when(triggers.forMap(map)).thenReturn(Collections.singletonList(lever));
        final Interaction interaction = mock(Interaction.class);
        when(interaction.start()).thenReturn(interaction);
        player.interactions().start(interaction);

        assertFalse(skill.start(player, object));
        verify(lever, never()).perform(player);
    }

    private <T extends CellAction> T action(Class<T> type, int cell) {
        final T action = mock(type);

        when(action.cell()).thenReturn(cell);

        return action;
    }
}
