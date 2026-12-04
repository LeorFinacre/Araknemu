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

package fr.quatrevieux.araknemu.game.guild.taxcollector;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.JoinFightError;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.fight.team.TaxCollectorAttackersTeam;
import fr.quatrevieux.araknemu.game.fight.ai.factory.AiNameResolver;
import fr.quatrevieux.araknemu.game.fight.exception.JoinFightException;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.taxcollector.TaxCollectorFighter;
import fr.quatrevieux.araknemu.game.fight.state.ActiveState;
import fr.quatrevieux.araknemu.game.fight.state.PlacementState;
import fr.quatrevieux.araknemu.game.fight.team.TaxCollectorTeam;
import fr.quatrevieux.araknemu.game.fight.type.TaxCollectorType;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorAttackFinished;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorAttacked;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorDefenderJoined;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorDefenderLeft;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaxCollectorAttackServiceTest extends TaxCollectorAttackTestCase {
    private List<Object> events;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        events = new ArrayList<>();
        final ListenerAggregate dispatcher = container.get(ListenerAggregate.class);

        dispatcher.add(new RecordEvent<TaxCollectorAttacked>(TaxCollectorAttacked.class) {});
        dispatcher.add(new RecordEvent<TaxCollectorAttackFinished>(TaxCollectorAttackFinished.class) {});
        dispatcher.add(new RecordEvent<TaxCollectorDefenderJoined>(TaxCollectorDefenderJoined.class) {});
        dispatcher.add(new RecordEvent<TaxCollectorDefenderLeft>(TaxCollectorDefenderLeft.class) {});
    }

    private <E> E lastEvent(Class<E> type) {
        for (int i = events.size() - 1; i >= 0; --i) {
            if (type.isInstance(events.get(i))) {
                return type.cast(events.get(i));
            }
        }

        throw new AssertionError("Event " + type.getSimpleName() + " not dispatched");
    }

    @Test
    void attack() {
        final ExplorationMap map = attacker.map();
        final TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);
        final Fight fight = attack.fight();

        assertSame(taxCollector, attack.taxCollector());
        assertSame(attack, taxCollector.attack());
        assertNull(taxCollector.map());
        assertFalse(map.creatures().contains(taxCollector));
        assertSame(taxCollector, service.byMap(10340));

        assertInstanceOf(TaxCollectorType.class, fight.type());
        assertInstanceOf(PlacementState.class, fight.state());
        assertEquals(2, fight.teams().size());
        assertTrue(attacker.player().isFighting());
        assertEquals(Collections.singletonList(attacker.player().fighter()), new ArrayList<>(attack.attackers()));
        assertEquals(7, attack.maxDefenders());

        final TaxCollectorTeam team = taxCollectorTeam(fight);

        assertSame(attack, team.attack());
        assertSame(taxCollector, team.taxCollector().taxCollector());
        assertTrue(fight.fighters().all().contains(team.taxCollector()));
        assertInstanceOf(TaxCollectorAttackersTeam.class, attacker.player().fighter().team());

        assertSame(attack, lastEvent(TaxCollectorAttacked.class).attack());

        assertThrows(IllegalStateException.class, () -> attackService.attack(attacker, taxCollector));
    }

    @Test
    void attackOwnTaxCollector() throws Exception {
        owner.leave();
        owner.changeMap(mapService.load(10340), 200);

        assertGuildError(GuildException.Reason.CANNOT_ATTACK_OWN_TAX_COLLECTOR, () -> attackService.attack(owner, taxCollector));
        assertNull(taxCollector.attack());
    }

    @Test
    void attackHarvestedTaxCollector() {
        service.startHarvest(guild.member(owner.id()), taxCollector);

        assertGuildError(GuildException.Reason.TAX_COLLECTOR_BUSY, () -> attackService.attack(attacker, taxCollector));
        assertNull(taxCollector.attack());
        assertFalse(attacker.player().isFighting());
    }

    @Test
    void attackNotOnSameMap() {
        attacker.leave();
        attacker.changeMap(mapService.load(10300), 279);

        assertThrows(IllegalStateException.class, () -> attackService.attack(attacker, taxCollector));
        assertNull(taxCollector.attack());
    }

    @Test
    void attackedTaxCollectorDoesNotCollectAndCannotBeRemoved() {
        attackService.attack(attacker, taxCollector);

        service.collect(taxCollector, 100, 100, Collections.emptyMap());
        assertEquals(0, taxCollector.experience());
        assertEquals(0, taxCollector.kamas());

        assertGuildError(GuildException.Reason.TAX_COLLECTOR_BUSY, () -> service.remove(guild.member(owner.id()), taxCollector));
        assertGuildError(GuildException.Reason.TAX_COLLECTOR_BUSY, () -> service.checkHarvest(guild.member(owner.id()), taxCollector));
    }

    @Test
    void defend() {
        assertGuildError(GuildException.Reason.TAX_COLLECTOR_NOT_ATTACKED, () -> attackService.defend(owner.player(), taxCollector));

        final TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);

        attackService.defend(owner.player(), taxCollector);

        assertTrue(attack.isDefender(owner.player()));
        assertEquals(Collections.singletonList(owner.player()), attack.defenders());
        assertSame(attack, attackService.defendedBy(owner.player()));
        assertSame(owner.player(), lastEvent(TaxCollectorDefenderJoined.class).player());

        events.clear();
        attackService.defend(owner.player(), taxCollector);
        assertTrue(events.isEmpty());
    }

    @Test
    void defendNotGuildMember() throws Exception {
        final ExplorationPlayer other = makeExplorationPlayer(makeSimpleGamePlayer(10));

        attackService.attack(attacker, taxCollector);

        assertGuildError(GuildException.Reason.NOT_A_MEMBER, () -> attackService.defend(other.player(), taxCollector));
        assertNull(attackService.defendedBy(other.player()));
    }

    @Test
    void leaveDefense() {
        final TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);

        attackService.leaveDefense(owner.player(), taxCollector);
        assertTrue(events.stream().noneMatch(TaxCollectorDefenderLeft.class::isInstance));

        attackService.defend(owner.player(), taxCollector);
        attackService.leaveDefense(owner.player(), taxCollector);

        assertFalse(attack.isDefender(owner.player()));
        assertNull(attackService.defendedBy(owner.player()));
        assertSame(owner.player(), lastEvent(TaxCollectorDefenderLeft.class).player());
    }

    @Test
    void cancelledFightShouldReplaceTaxCollector() {
        final TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);

        attack.fight().state(PlacementState.class).leave(attacker.player().fighter());

        assertFalse(attack.fight().alive());
        assertNull(taxCollector.attack());
        assertSame(mapService.load(10340), taxCollector.map());
        assertTrue(mapService.load(10340).creatures().contains(taxCollector));
        assertTrue(lastEvent(TaxCollectorAttackFinished.class).survived());
    }

    @Test
    void defendersAreTeleportedAndJoinTheFight() throws InterruptedException {
        final TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);
        final Fight fight = attack.fight();

        attackService.defend(owner.player(), taxCollector);

        waitUntil(attack::started);
        waitUntil(() -> owner.player().position().map() == 10340);
        assertEquals(Duration.ZERO, attack.remainingTime());
        assertGuildError(GuildException.Reason.TAX_COLLECTOR_NOT_ATTACKED, () -> attack.addDefender(owner.player()));

        waitUntilActive(fight);

        assertTrue(owner.player().isFighting());
        assertInstanceOf(TaxCollectorTeam.class, owner.player().fighter().team());
        assertEquals(3, fight.fighters().all().size());
    }

    @Test
    void defendersHavePlacementTimeAfterJoin() throws InterruptedException {
        setConfigValue("guild.taxCollector.defendersPlacement", "5s");

        final TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);
        final Fight fight = attack.fight();

        attackService.defend(owner.player(), taxCollector);

        waitUntil(() -> owner.player().isFighting());

        assertInstanceOf(PlacementState.class, fight.state());
        assertInstanceOf(TaxCollectorTeam.class, owner.player().fighter().team());
        assertTrue(fight.state(PlacementState.class).remainingTime() > 2000);
    }

    @Test
    void survivedTaxCollector() throws InterruptedException {
        final TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);
        final Fight fight = attack.fight();

        waitUntilActive(fight);

        attacker.player().fighter().life().kill(attacker.player().fighter());

        waitUntil(() -> taxCollector.attack() == null);

        assertSame(taxCollector, service.get(taxCollector.taxCollectorId()));
        assertSame(mapService.load(10340), taxCollector.map());
        assertNull(attack.loot());
        assertTrue(lastEvent(TaxCollectorAttackFinished.class).survived());
    }

    @Test
    void defeatedTaxCollectorShouldGiveItsLootToAttackers() throws Exception {
        final Item item = container.get(ItemService.class).create(284);
        service.collect(taxCollector, 1000, 500, Collections.singletonMap(item, 3));

        final long kamas = attacker.inventory().kamas();
        final TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);
        final Fight fight = attack.fight();
        final TaxCollectorTeam team = taxCollectorTeam(fight);

        waitUntilActive(fight);

        team.taxCollector().life().kill(attacker.player().fighter());

        waitUntil(() -> attack.loot() != null);

        assertNull(service.get(taxCollector.taxCollectorId()));
        assertNull(service.byMap(10340));
        assertFalse(lastEvent(TaxCollectorAttackFinished.class).survived());
        assertEquals(500, attack.loot().kamas());
        assertEquals(1000, attack.loot().experience());
        assertEquals(3, attack.loot().items().get(item));
        assertTrue(service.remainingRestTime(guild, mapService.load(10340)).toMillis() > 0);

        waitUntil(() -> !fight.alive());

        assertEquals(kamas + 500, attacker.player().inventory().kamas());

        int quantity = 0;

        for (InventoryEntry entry : attacker.player().inventory()) {
            if (entry.templateId() == 284) {
                quantity += entry.quantity();
            }
        }

        assertEquals(3, quantity);
        assertEquals(new Position(10340, 200), attacker.player().position());
    }

    @Test
    void taxCollectorFightTeamAndFighter() {
        final Fight fight = attackService.attack(attacker, taxCollector).fight();
        final TaxCollectorTeam team = taxCollectorTeam(fight);
        final TaxCollectorFighter fighter = team.taxCollector();

        assertEquals(taxCollector.id(), team.id());
        assertEquals(123, team.cell());
        assertEquals(3, team.type());
        assertEquals(Alignment.NONE, team.alignment());
        assertSame(fighter, team.leader());
        assertEquals(Collections.singletonList(fighter), new ArrayList<>(team.fighters()));
        assertTrue(team.alive());

        assertEquals(1, fighter.level());
        assertEquals(100, fighter.life().max());
        assertEquals(100, fighter.life().current());
        assertEquals(6, fighter.characteristics().get(Characteristic.ACTION_POINT));
        assertEquals(5, fighter.characteristics().get(Characteristic.MOVEMENT_POINT));
        assertEquals(1, fighter.characteristics().get(Characteristic.FIXED_DAMAGE));
        assertEquals(1, fighter.characteristics().get(Characteristic.RESISTANCE_PERCENT_EARTH));
        assertEquals(1, fighter.characteristics().get(Characteristic.RESISTANCE_ACTION_POINT));
        assertEquals(0, fighter.characteristics().initiative());
        assertEquals(0, fighter.characteristics().discernment());
        assertFalse(fighter.spells().iterator().hasNext());
        assertFalse(fighter.ready());
        assertFalse(fighter.invoked());
        assertFalse(fighter.closeCombat().isPresent());
        assertEquals("AGGRESSIVE", new AiNameResolver().apply(fighter));

        assertEquals(Sprite.Type.COLLECTOR, fighter.sprite().type());
        assertEquals(taxCollector.firstName() + "," + taxCollector.lastName(), fighter.sprite().name());
        assertEquals(
            fighter.cell().id() + ";1;0;" + fighter.id() + ";" + taxCollector.firstName() + "," + taxCollector.lastName() + ";-6;6000^100;1;100;6;5;1;1;1;1;1;1;1;" + team.number(),
            fighter.sprite().toString()
        );

        assertThrows(UnsupportedOperationException.class, () -> team.kick(fighter));
        assertThrows(JoinFightException.class, () -> team.join(new PlayerFighter(owner.player())));
    }

    @Test
    void guildMemberCannotJoinAttackers() throws Exception {
        final Fight fight = attackService.attack(attacker, taxCollector).fight();
        final FightTeam attackers = attacker.player().fighter().team();

        assertInstanceOf(TaxCollectorAttackersTeam.class, attackers);

        final JoinFightException error = assertThrows(JoinFightException.class, () -> fight.state(PlacementState.class).joinTeam(new PlayerFighter(owner.player()), attackers));
        assertEquals(JoinFightError.CANT_DO_BECAUSE_GUILD, error.error());
        assertEquals(1, attackers.fighters().size());

        final GamePlayer other = makeSimpleGamePlayer(10);
        fight.state(PlacementState.class).joinTeam(new PlayerFighter(other), attackers);
        assertEquals(2, attackers.fighters().size());
    }

    @Test
    void highLevelTaxCollectorFighter() {
        guild.addExperience(guildService.experienceForLevel(80));

        final TaxCollectorFighter fighter = taxCollectorTeam(attackService.attack(attacker, taxCollector).fight()).taxCollector();

        assertEquals(80, fighter.level());
        assertEquals(8000, fighter.life().max());
        assertEquals(80, fighter.characteristics().get(Characteristic.FIXED_DAMAGE));
        assertEquals(50, fighter.characteristics().get(Characteristic.RESISTANCE_PERCENT_NEUTRAL));
        assertEquals(50, fighter.characteristics().get(Characteristic.RESISTANCE_PERCENT_AIR));
        assertEquals(80, fighter.characteristics().get(Characteristic.RESISTANCE_MOVEMENT_POINT));
    }

    @Test
    void tooManyDefenders() throws Exception {
        setConfigValue("guild.taxCollector.maxDefenders", "1");

        final GamePlayer other = makeSimpleGamePlayer(10);
        guild.join(other);

        final TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);

        assertEquals(1, attack.maxDefenders());
        attackService.defend(owner.player(), taxCollector);
        assertGuildError(GuildException.Reason.TOO_MANY_DEFENDERS, () -> attackService.defend(other, taxCollector));
        assertFalse(attack.isDefender(other));
    }

    @Test
    void remainingTime() {
        setConfigValue("guild.taxCollector.attackPreparation", "45s");

        final TaxCollectorAttack attack = attackService.attack(attacker, taxCollector);

        assertEquals(Duration.ofSeconds(45), attack.preparation());
        assertTrue(attack.remainingTime().getSeconds() >= 44);
        assertFalse(attack.started());
        assertNull(attack.loot());
    }

    private class RecordEvent<E> implements Listener<E> {
        private final Class<E> type;

        RecordEvent(Class<E> type) {
            this.type = type;
        }

        @Override
        public void on(E event) {
            events.add(event);
        }

        @Override
        public Class<E> event() {
            return type;
        }
    }
}
