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
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.alignment.order.AlignmentFeat;
import fr.quatrevieux.araknemu.game.player.alignment.order.AlignmentOrders;
import fr.quatrevieux.araknemu.network.game.out.account.Stats;
import fr.quatrevieux.araknemu.network.game.out.alignment.ChangeSpecialization;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlignmentOrderTest extends GameBaseCase {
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
    void notAligned() {
        assertEquals(0, alignment.level());
        assertEquals(0, alignment.order());
        assertFalse(alignment.hasJoinedOrder());
        assertTrue(alignment.feats().isEmpty());
        assertFalse(alignment.addLevel(20));
        assertFalse(alignment.joinOrder(2));
        assertEquals(0, alignment.level());
    }

    @Test
    void defaultOrder() {
        alignment.change(Alignment.BONTARIAN);
        assertEquals(AlignmentOrders.BONTARIAN_RECRUITS, alignment.order());
        assertEquals(1, alignment.specialization());

        alignment.change(Alignment.BRAKMARIAN);
        assertEquals(AlignmentOrders.BRAKMARIAN_RECRUITS, alignment.order());

        alignment.change(Alignment.MERCENARY);
        assertEquals(AlignmentOrders.MERCENARY_CLAN, alignment.order());
    }

    @Test
    void levelWithoutOrderKeepsTheNeophyteSpecialization() {
        alignment.change(Alignment.BONTARIAN);
        requestStack.clear();

        assertTrue(alignment.addLevel(60));

        assertEquals(60, alignment.level());
        assertEquals(1, alignment.specialization());
        assertTrue(alignment.feats().isEmpty());
        requestStack.assertAll(new Stats(player.properties()));
    }

    @Test
    void joinOrderAndLevelUp() {
        alignment.change(Alignment.BONTARIAN);

        assertTrue(alignment.joinOrder(2));
        assertEquals(2, alignment.order());
        assertTrue(alignment.hasJoinedOrder());
        assertEquals(1, alignment.specialization()); // level 0 : Néophyte

        requestStack.clear();
        assertTrue(alignment.addLevel(25));

        assertEquals(2, alignment.specialization()); // Disciple de Menalt
        assertEquals(1, alignment.feat(AlignmentFeat.GUARD).get().level());
        assertEquals(200, alignment.feat(AlignmentFeat.WEAKENING).get().value());
        requestStack.assertAll(new ChangeSpecialization(2), new Stats(player.properties()));

        alignment.addLevel(500);
        assertEquals(100, alignment.level());
        assertEquals(6, alignment.specialization()); // Héros Légendaire
        assertEquals(5, alignment.feat(AlignmentFeat.GUARD).get().level());
        assertFalse(alignment.addLevel(1));
    }

    @Test
    void joinOrderNotAllowed() {
        alignment.change(Alignment.BONTARIAN);

        assertFalse(alignment.joinOrder(AlignmentOrders.BONTARIAN_RECRUITS));
        assertFalse(alignment.joinOrder(6)); // Brakmarian order
        assertFalse(alignment.joinOrder(404));
        assertTrue(alignment.joinOrder(3));
        assertFalse(alignment.joinOrder(3));
    }

    @Test
    void leaveOrder() {
        alignment.change(Alignment.BRAKMARIAN);
        alignment.setLevel(40);
        alignment.joinOrder(7);
        assertEquals(25, alignment.specialization()); // Apprenti Sombre

        assertTrue(alignment.leaveOrder());
        assertEquals(18, alignment.specialization());
        assertFalse(alignment.leaveOrder());
    }

    @Test
    void changeSideResetsLevelAndOrder() {
        alignment.change(Alignment.BONTARIAN);
        alignment.setLevel(40);
        alignment.joinOrder(4);

        alignment.change(Alignment.BRAKMARIAN);

        assertEquals(0, alignment.level());
        assertEquals(AlignmentOrders.BRAKMARIAN_RECRUITS, alignment.order());
        assertFalse(alignment.hasJoinedOrder());
    }

    @Test
    void mercenaryFeatsGiveCharacteristics() {
        alignment.change(Alignment.MERCENARY);
        final int baseInitiative = player.properties().characteristics().initiative();
        final int vitality = player.properties().characteristics().get(Characteristic.VITALITY);

        alignment.setLevel(60); // Grand Mercenaire

        assertEquals(38, alignment.specialization());
        assertEquals(3, player.properties().characteristics().feats().get(Characteristic.RESISTANCE_PERCENT_EARTH));
        assertEquals(3, player.properties().characteristics().feats().get(Characteristic.RESISTANCE_PERCENT_FIRE));
        assertEquals(3, player.properties().characteristics().feats().get(Characteristic.RESISTANCE_PERCENT_WATER));
        assertEquals(3, player.properties().characteristics().feats().get(Characteristic.RESISTANCE_PERCENT_AIR));
        assertEquals(50, player.properties().characteristics().feats().get(Characteristic.VITALITY));
        assertEquals(vitality + 50, player.properties().characteristics().get(Characteristic.VITALITY));
        assertTrue(player.properties().characteristics().initiative() > baseInitiative);

        alignment.change(Alignment.NEUTRAL);
        assertEquals(0, player.properties().characteristics().feats().get(Characteristic.VITALITY));
    }

    @Test
    void featConditions() {
        final ConditionParser parser = container.get(ConditionParser.class);

        alignment.change(Alignment.BONTARIAN);
        alignment.joinOrder(3); // Esprit Salvateur : Connaissance des potions

        assertFalse(parser.parse("Pg=23").check(player));
        assertTrue(parser.parse("Pg!23").check(player));
        assertTrue(parser.parse("Pa<20").check(player));

        alignment.setLevel(60); // Adepte des Ecrits : feat 23 level 3

        assertTrue(parser.parse("Pg=23").check(player));
        assertTrue(parser.parse("Pg>23").check(player));
        assertFalse(parser.parse("Pg!23").check(player));
        assertTrue(parser.parse("Pg>23,2").check(player));
        assertFalse(parser.parse("Pg>23,3").check(player));
        assertTrue(parser.parse("Pg=23,3").check(player));
        assertFalse(parser.parse("Pg=23,5").check(player));
        assertFalse(parser.parse("Pg=10").check(player));
        assertTrue(parser.parse("Pa>59").check(player));
        assertFalse(parser.parse("Pa>60").check(player));
    }

    @Test
    void persistence() throws Exception {
        alignment.change(Alignment.MERCENARY);
        alignment.setLevel(80);

        player.save();

        final Player saved = dataSet.refresh(new Player(player.id()));

        assertEquals(80, saved.alignmentLevel());
        assertEquals(0, saved.alignmentOrder());

        alignment.change(Alignment.BONTARIAN);
        alignment.joinOrder(2);
        player.save();

        assertEquals(2, dataSet.refresh(new Player(player.id())).alignmentOrder());
    }
}
