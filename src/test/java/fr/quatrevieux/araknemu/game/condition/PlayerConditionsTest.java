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

package fr.quatrevieux.araknemu.game.condition;

import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerConditionsTest extends GameBaseCase {
    private ConditionParser parser;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();

        parser = container.get(ConditionParser.class);
        player = gamePlayer(true);
    }

    @Test
    void level() {
        int level = player.properties().experience().level();

        assertTrue(parser.parse("PL=" + level).check(player));
        assertTrue(parser.parse("PL>" + (level - 1)).check(player));
        assertFalse(parser.parse("PL>" + level).check(player));
    }

    @Test
    void race() {
        int race = player.race().race().ordinal();

        assertTrue(parser.parse("PG=" + race).check(player));
        assertFalse(parser.parse("PG!" + race).check(player));
    }

    @Test
    void kamas() {
        long kamas = player.inventory().kamas();

        assertTrue(parser.parse("PK=" + kamas).check(player));
        assertFalse(parser.parse("PK>" + kamas).check(player));
    }

    @Test
    void item() {
        assertFalse(parser.parse("PO=284").check(player));
        assertTrue(parser.parse("PO!284").check(player));

        player.inventory().add(container.get(ItemService.class).create(284), 3);

        assertTrue(parser.parse("PO=284").check(player));
        assertFalse(parser.parse("PO!284").check(player));
        assertTrue(parser.parse("PO=284,3").check(player));
        assertFalse(parser.parse("PO=284,4").check(player));
        assertEquals(3, PlayerConditions.quantity(player, 284));
    }

    @Test
    void job() {
        assertFalse(parser.parse("PJ=2").check(player));

        container.get(JobService.class).learn(player, Job.LUMBERJACK);

        assertTrue(parser.parse("PJ=2").check(player));
        assertFalse(parser.parse("PJ!2").check(player));

        // Invalid job : ignored
        assertTrue(parser.parse("PJ=404").check(player));
    }
}
