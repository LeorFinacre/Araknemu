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

package fr.quatrevieux.araknemu.game.player.alignment;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.out.account.Stats;
import fr.quatrevieux.araknemu.network.game.out.alignment.SetSpecialization;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerAlignmentTest extends GameBaseCase {
    private GamePlayer player;
    private PlayerAlignment alignment;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = gamePlayer(true);
        alignment = player.properties().alignment();
        requestStack.clear();
    }

    @Test
    void defaults() {
        assertEquals(Alignment.NEUTRAL, alignment.side());
        assertFalse(alignment.aligned());
        assertEquals(0, alignment.honor());
        assertEquals(0, alignment.dishonor());
        assertEquals(0, alignment.grade());
        assertFalse(alignment.pvpEnabled());
    }

    @Test
    void specialization() {
        assertEquals(0, alignment.specialization());

        alignment.change(Alignment.BONTARIAN);
        assertEquals(1, alignment.specialization());
        requestStack.assertContains(SetSpecialization.class);

        alignment.change(Alignment.BRAKMARIAN);
        assertEquals(18, alignment.specialization());

        alignment.change(Alignment.MERCENARY);
        assertEquals(34, alignment.specialization());

        requestStack.clear();
        alignment.change(Alignment.NEUTRAL);
        assertEquals(0, alignment.specialization());
        requestStack.assertAll(new SetSpecialization(0), new Stats(player.properties()));
    }

    @Test
    void change() {
        alignment.change(Alignment.BRAKMARIAN);
        alignment.addHonor(500);
        alignment.enablePvp();
        requestStack.clear();

        alignment.change(Alignment.BONTARIAN);

        assertEquals(Alignment.BONTARIAN, alignment.side());
        assertTrue(alignment.aligned());
        assertEquals(0, alignment.honor());
        assertEquals(1, alignment.grade());
        assertFalse(alignment.pvpEnabled());
        requestStack.assertLast(new Stats(player.properties()));
    }

    @Test
    void mercenaryIsAligned() {
        alignment.change(Alignment.MERCENARY);

        assertTrue(alignment.aligned());
        assertEquals(1, alignment.grade());
    }

    @Test
    void grades() {
        alignment.change(Alignment.BRAKMARIAN);

        int[][] expected = {{0, 1}, {499, 1}, {500, 2}, {1500, 3}, {3000, 4}, {5000, 5}, {7500, 6}, {10000, 7}, {12500, 8}, {15000, 9}, {17499, 9}, {17500, 10}, {18000, 10}};

        for (int[] row : expected) {
            alignment.removeHonor(PlayerAlignment.MAX_HONOR);
            alignment.addHonor(row[0]);
            assertEquals(row[1], alignment.grade(), "Honor " + row[0]);
        }
    }

    @Test
    void addHonor() {
        alignment.change(Alignment.BONTARIAN);
        requestStack.clear();

        alignment.addHonor(600);

        assertEquals(600, alignment.honor());
        assertEquals(2, alignment.grade());
        requestStack.assertAll(
            new Information(80, 600),
            new Information(82, 2),
            new Stats(player.properties())
        );
    }

    @Test
    void addHonorIsLimited() {
        alignment.change(Alignment.BONTARIAN);
        alignment.addHonor(20000);

        assertEquals(PlayerAlignment.MAX_HONOR, alignment.honor());
    }

    @Test
    void removeHonor() {
        alignment.change(Alignment.BONTARIAN);
        alignment.addHonor(600);
        requestStack.clear();

        alignment.removeHonor(1000);

        assertEquals(0, alignment.honor());
        assertEquals(1, alignment.grade());
        requestStack.assertAll(
            new Information(81, 600),
            new Information(83, 1),
            new Stats(player.properties())
        );
    }

    @Test
    void honorOfNotAlignedPlayerIsNotChanged() {
        alignment.addHonor(100);

        assertEquals(0, alignment.honor());
        requestStack.assertEmpty();
    }

    @Test
    void dishonor() {
        alignment.change(Alignment.BONTARIAN);

        alignment.addDishonor(1000);
        assertEquals(PlayerAlignment.MAX_DISHONOR, alignment.dishonor());

        alignment.removeDishonor(200);
        assertEquals(300, alignment.dishonor());

        alignment.removeDishonor(1000);
        assertEquals(0, alignment.dishonor());
    }

    @Test
    void sanctioned() {
        alignment.change(Alignment.BONTARIAN);

        assertFalse(alignment.sanctioned(DishonorSanction.BANK));

        alignment.addDishonor(2);
        assertTrue(alignment.sanctioned(DishonorSanction.BANK));
        assertTrue(alignment.sanctioned(DishonorSanction.ZAAPI));
        assertFalse(alignment.sanctioned(DishonorSanction.ZAAP));
    }

    @Test
    void enablePvp() {
        assertFalse(alignment.enablePvp());

        alignment.change(Alignment.BONTARIAN);

        assertTrue(alignment.enablePvp());
        assertTrue(alignment.pvpEnabled());
        assertFalse(alignment.enablePvp());
    }

    @Test
    void pvpEnabledDuration() throws Exception {
        assertEquals(Duration.ZERO, alignment.pvpEnabledDuration());

        alignment.change(Alignment.BONTARIAN);
        assertEquals(Duration.ZERO, alignment.pvpEnabledDuration());

        alignment.enablePvp();
        assertTrue(alignment.pvpEnabledDuration().compareTo(Duration.ofSeconds(1)) < 0);

        Field field = PlayerAlignment.class.getDeclaredField("pvpEnabledDate");
        field.setAccessible(true);
        field.set(alignment, Instant.now().minus(Duration.ofMinutes(6)));

        assertTrue(alignment.pvpEnabledDuration().compareTo(Duration.ofMinutes(5)) > 0);

        alignment.disablePvp();
        assertEquals(Duration.ZERO, alignment.pvpEnabledDuration());

        // Changing the side disables the PvP mode
        alignment.enablePvp();
        field.set(alignment, Instant.now().minus(Duration.ofMinutes(6)));
        alignment.change(Alignment.BRAKMARIAN);
        assertEquals(Duration.ZERO, alignment.pvpEnabledDuration());
    }

    @Test
    void disablePvp() {
        alignment.change(Alignment.BONTARIAN);
        alignment.addHonor(1000);

        assertFalse(alignment.disablePvp());

        alignment.enablePvp();
        assertEquals(50, alignment.disablePvpCost());

        assertTrue(alignment.disablePvp());
        assertFalse(alignment.pvpEnabled());
        assertEquals(950, alignment.honor());
    }

    @Test
    void disablePvpMercenaryShouldNotLoseHonor() {
        alignment.change(Alignment.MERCENARY);
        alignment.addHonor(1000);
        alignment.enablePvp();

        assertEquals(0, alignment.disablePvpCost());
        assertTrue(alignment.disablePvp());
        assertEquals(1000, alignment.honor());
    }

    @Test
    void disguised() {
        assertFalse(alignment.disguised());

        alignment.change(Alignment.BONTARIAN);
        alignment.enablePvp();
        assertFalse(alignment.disguised());

        alignment.change(Alignment.MERCENARY);
        assertFalse(alignment.disguised());

        alignment.enablePvp();
        assertTrue(alignment.disguised());
    }

    @Test
    void gradeHonorBounds() {
        assertEquals(0, alignment.gradeMinHonor());
        assertEquals(0, alignment.gradeMaxHonor());

        alignment.change(Alignment.BONTARIAN);
        assertEquals(0, alignment.gradeMinHonor());
        assertEquals(500, alignment.gradeMaxHonor());

        alignment.addHonor(1600);
        assertEquals(1500, alignment.gradeMinHonor());
        assertEquals(3000, alignment.gradeMaxHonor());

        alignment.addHonor(PlayerAlignment.MAX_HONOR);
        assertEquals(17500, alignment.gradeMinHonor());
        assertEquals(18000, alignment.gradeMaxHonor());
    }
}
