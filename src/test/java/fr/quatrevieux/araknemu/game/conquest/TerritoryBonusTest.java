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

package fr.quatrevieux.araknemu.game.conquest;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackTestCase;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The subarea 449 (maps 10340 and 10342) is owned by Brakmar. The bontarian attacker is counted there, with the PvP mode enabled.
 */
class TerritoryBonusTest extends PrismAttackTestCase {
    private TerritoryBonus bonus;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        bonus = container.get(TerritoryBonus.class);
    }

    @Test
    void withoutPvp() {
        assertEquals(0, bonus.percent(defender.player()));
        assertEquals(1.0, bonus.rate(defender.player()));
    }

    @Test
    void notAligned() {
        defender.player().properties().alignment().change(Alignment.NEUTRAL);
        defender.player().properties().alignment().enablePvp();

        assertEquals(0, bonus.percent(defender.player()));
    }

    @Test
    void enemyTerritory() {
        assertEquals(0, bonus.percent(attacker.player()));
        assertEquals(1.0, bonus.rate(attacker.player()));
    }

    @Test
    void ownTerritory() {
        defender.player().properties().alignment().enablePvp();

        // One player of each alignment counted into the subarea : world balance of 50%, so +4%
        assertEquals(4, bonus.percent(defender.player()));
        assertEquals(1.04, bonus.rate(defender.player()), 0.0001);
    }

    @Test
    void bonusOfTheWorldBalance() {
        defender.player().properties().alignment().enablePvp();
        attacker.player().properties().alignment().change(Alignment.BRAKMARIAN);
        attacker.player().properties().alignment().enablePvp();

        // Only brakmarians counted : world balance of 100%, so +2%
        assertEquals(2, bonus.percent(defender.player()));
    }

    @Test
    void multipliedByTheGrade() {
        final PlayerAlignment alignment = defender.player().properties().alignment();

        alignment.enablePvp();
        alignment.addHonor(3000);

        assertEquals(2, ConquestService.rankMultiplier(alignment.grade()));
        assertEquals(8, bonus.percent(defender.player()));
    }

    @Test
    void duringAFightTheSubAreaOfThePositionIsUsed() throws Exception {
        final GamePlayer player = makeSimpleGamePlayer(10);

        player.properties().alignment().change(Alignment.BRAKMARIAN);
        player.properties().alignment().enablePvp();
        player.setPosition(new Position(10342, 150));
        assertEquals(25, bonus.percent(player));

        player.setPosition(new Position(10300, 150));
        assertEquals(0, bonus.percent(player));
    }

    @Test
    void fighterRate() {
        defender.player().properties().alignment().enablePvp();

        final PlayerFighter playerFighter = mock(PlayerFighter.class);
        when(playerFighter.player()).thenReturn(defender.player());

        assertEquals(1.04, bonus.fighterRate(playerFighter), 0.0001);
        assertEquals(1.0, bonus.fighterRate(mock(Fighter.class)));
    }
}
