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

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.spell.SpellService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;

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
    void receivedSince() {
        assertFalse(parser.parse("PT>2052,24").check(player));
        assertFalse(parser.parse("PT<2052,24").check(player));

        LocalDateTime received = LocalDateTime.now().minusHours(25);

        player.inventory().add(container.get(ItemService.class).create(new ItemTemplate(
            2052, 24, "Permission", 1,
            Arrays.asList(new ItemTemplateEffectEntry(Effect.RECEIVED_DATE, received.getYear(), (received.getMonthValue() - 1) * 100 + received.getDayOfMonth(), received.getHour() * 100 + received.getMinute(), "")),
            0, "", 0, "", 0
        )), 1);

        assertTrue(parser.parse("PT>2052,24").check(player));
        assertFalse(parser.parse("PT<2052,24").check(player));
        assertTrue(parser.parse("PT<2052,26").check(player));
        assertEquals(25 * 60, PlayerConditions.receivedAge(player, 2052, received.withSecond(0).withNano(0).plusHours(25)).getAsLong());
        assertFalse(PlayerConditions.receivedAge(player, 1925, LocalDateTime.now()).isPresent());
    }

    @Test
    void hour() {
        final Clock clock = Clock.fixed(LocalDateTime.of(2026, 12, 19, 21, 30).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        final ConditionParser parser = PlayerConditions.register(new ConditionParser(container.get(org.apache.logging.log4j.Logger.class)), clock);

        assertTrue(parser.parse("Th=21").check(player));
        assertFalse(parser.parse("Th=22").check(player));
        assertTrue(parser.parse("Th>20&Th<22").check(player));
        assertFalse(parser.parse("Th>21").check(player));
        assertTrue(parser.parse("Th!23").check(player));
    }

    @Test
    void friends() throws Exception {
        assertFalse(parser.parse("Fr>0").check(player));
        assertTrue(parser.parse("Fr=0").check(player));

        player.contacts().add(ContactType.ENEMY, 123, "Enemy");
        assertFalse(parser.parse("Fr>0").check(player));

        player.contacts().add(ContactType.FRIEND, 456, "Friend");
        assertTrue(parser.parse("Fr>0").check(player));
        assertTrue(parser.parse("Fr=1").check(player));
        assertFalse(parser.parse("Fr>1").check(player));
    }

    @Test
    void ghost() {
        assertTrue(parser.parse("Pf=0").check(player));
        assertFalse(parser.parse("Pf=1").check(player));
        assertTrue(parser.parse("Pf!1").check(player));

        player.properties().energy().remove(10000);
        player.properties().energy().freeSoul();

        assertTrue(parser.parse("Pf=1").check(player));
        assertFalse(parser.parse("Pf=0").check(player));
    }

    @Test
    void equipped() throws Exception {
        assertFalse(parser.parse("Pe=39").check(player));
        assertTrue(parser.parse("Pe!39").check(player));

        player.inventory().add(container.get(ItemService.class).create(39));

        assertFalse(parser.parse("Pe=39").check(player));

        player.inventory().add(container.get(ItemService.class).create(39), 1, 0);

        assertTrue(parser.parse("Pe=39").check(player));
        assertFalse(parser.parse("Pe!39").check(player));
    }

    @Test
    void freePods() {
        int free = player.properties().characteristics().pods() - player.inventory().weight();

        assertTrue(parser.parse("PW=" + free).check(player));
        assertFalse(parser.parse("PW>" + free).check(player));

        player.inventory().add(container.get(ItemService.class).create(284), 3);

        int weight = player.inventory().weight();

        assertTrue(weight > 0);
        assertTrue(parser.parse("PW<" + free).check(player));
        assertTrue(parser.parse("PW=" + (player.properties().characteristics().pods() - weight)).check(player));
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

    @Test
    void jobLevel() {
        assertFalse(parser.parse("PJ=2,1").check(player));
        assertTrue(parser.parse("PJ!2,1").check(player));

        container.get(JobService.class).learn(player, Job.LUMBERJACK);

        assertTrue(parser.parse("PJ=2,1").check(player));
        assertFalse(parser.parse("PJ=2,10").check(player));
        assertTrue(parser.parse("PJ!2,10").check(player));

        container.get(JobService.class).addExperience(player, player.jobs().get(Job.LUMBERJACK), fr.quatrevieux.araknemu.game.job.JobExperience.min(10));

        assertTrue(parser.parse("PJ=2,10").check(player));
        assertFalse(parser.parse("PJ=2,11").check(player));
    }

    @Test
    void huntingWeapon() throws Exception {
        dataSet.pushItemTemplate(new ItemTemplate(1934, 6, "Couteau de Chasse", 20, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_NEUTRAL, 4, 6, 0, "1d3+3"),
            new ItemTemplateEffectEntry(Effect.HUNTER_WEAPON, 1, 0, 0, "0d0+1")
        ), 20, "", 0, "4;1;1;50;30;5;0", 200));

        assertFalse(parser.parse("Ph=1").check(player));
        assertTrue(parser.parse("Ph=0").check(player));

        // Not a hunting weapon
        player.inventory().add(container.get(ItemService.class).create(40), 1, 1);
        assertFalse(parser.parse("Ph=1").check(player));
        assertFalse(PlayerConditions.huntingWeapon(player));

        player.inventory().bySlot(1).get().move(-1, 1);

        // Hunting weapon in the inventory, but not equipped
        player.inventory().add(container.get(ItemService.class).create(1934));
        assertFalse(parser.parse("Ph=1").check(player));

        player.inventory().add(container.get(ItemService.class).create(1934), 1, 1);
        assertTrue(parser.parse("Ph=1").check(player));
        assertFalse(parser.parse("Ph!1").check(player));
        assertTrue(PlayerConditions.huntingWeapon(player));
    }

    @Test
    void spell() throws Exception {
        dataSet.pushSpells();

        assertFalse(parser.parse("SP=202").check(player));
        assertTrue(parser.parse("SP!202").check(player));

        player.properties().spells().learn(container.get(SpellService.class).get(202));

        assertTrue(parser.parse("SP=202").check(player));
        assertFalse(parser.parse("SP!202").check(player));
    }

    @Test
    void alignment() {
        assertTrue(parser.parse("Ps=0").check(player));
        assertFalse(parser.parse("Ps=1").check(player));
        assertTrue(parser.parse("PP=0").check(player));

        player.properties().alignment().change(Alignment.BONTARIAN);
        player.properties().alignment().addHonor(1500);

        assertTrue(parser.parse("Ps=1").check(player));
        assertTrue(parser.parse("Ps!2").check(player));
        assertFalse(parser.parse("Ps=0").check(player));
        assertTrue(parser.parse("PP=3").check(player));
        assertTrue(parser.parse("PP>2").check(player));
        assertFalse(parser.parse("PP>3").check(player));
    }

    @Test
    void dishonorGenderAndAlignmentChange() {
        assertTrue(parser.parse("PD=0").check(player));
        assertTrue(parser.parse("PS=" + player.spriteInfo().gender().ordinal()).check(player));
        assertFalse(parser.parse("PS!" + player.spriteInfo().gender().ordinal()).check(player));
        assertFalse(parser.parse("PZ<14").check(player));

        player.properties().alignment().change(Alignment.BRAKMARIAN);
        player.properties().alignment().addDishonor(3);

        assertTrue(parser.parse("PD>0").check(player));
        assertTrue(parser.parse("PZ<14").check(player));
        assertTrue(parser.parse("Ps=2&PD>0|Ps=1&PD>0").check(player));
    }
}
