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

package fr.quatrevieux.araknemu.game.guild;

import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.repository.guild.GuildMemberRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.GuildRepository;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.guild.event.GuildDeleted;
import fr.quatrevieux.araknemu.game.guild.event.GuildJoined;
import fr.quatrevieux.araknemu.game.guild.event.GuildLeft;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static fr.quatrevieux.araknemu.game.guild.GuildServiceTest.assertGuildError;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameGuildTest extends GameBaseCase {
    private GuildService service;
    private GameGuild guild;
    private GamePlayer bossPlayer;
    private GameGuildMember boss;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushExperience();
        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
        ;

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        service = container.get(GuildService.class);
        service.init(container.get(Logger.class));

        bossPlayer = gamePlayer();
        guild = service.create(bossPlayer, "My Guild", new GuildEmblem(1, 2, 3, 4));
        boss = guild.member(bossPlayer.id());
    }

    private Guild reload() {
        return container.get(GuildRepository.class).get(new Guild(guild.id()));
    }

    private GameGuildMember recruit(int id, GuildRight... rights) throws Exception {
        GameGuildMember member = guild.join(makeSimpleGamePlayer(id));
        int value = 0;

        for (GuildRight right : rights) {
            value |= right.value();
        }

        member.entity().setRights(value);

        return member;
    }

    @Test
    void experienceBounds() {
        assertEquals(0, guild.currentLevelExperience());
        assertEquals(1100, guild.nextLevelExperience());
    }

    @Test
    void addExperienceWithoutLevelUp() {
        guild.addExperience(1000);

        assertEquals(1000, guild.experience());
        assertEquals(1, guild.level());
        assertEquals(0, guild.boostPoints());
        assertEquals(1000, reload().experience());
    }

    @Test
    void addExperienceWithLevelUp() {
        guild.addExperience(15000);

        assertEquals(15000, guild.experience());
        assertEquals(4, guild.level());
        assertEquals(15, guild.boostPoints());
        assertEquals(15000, guild.currentLevelExperience());
        assertEquals(28000, guild.nextLevelExperience());

        Guild entity = reload();

        assertEquals(4, entity.level());
        assertEquals(15, entity.boostPoints());
    }

    @Test
    void addExperienceUntilMaxLevel() {
        guild.addExperience(100_000_000_000L);

        assertEquals(GameGuild.MAX_LEVEL, guild.level());
        assertEquals(199 * GameGuild.BOOST_POINTS_PER_LEVEL, guild.boostPoints());
        assertEquals(74072320000L, guild.currentLevelExperience());
        assertEquals(74072320000L, guild.nextLevelExperience());
    }

    @Test
    void boostCharacteristic() {
        guild.addExperience(15000);

        guild.boost(boss, GuildBoost.PODS);
        assertEquals(1020, guild.characteristic(GuildBoost.PODS));
        assertEquals(14, guild.boostPoints());

        guild.boost(boss, GuildBoost.TAX_COLLECTORS);
        assertEquals(2, guild.characteristic(GuildBoost.TAX_COLLECTORS));
        assertEquals(4, guild.boostPoints());

        Guild entity = reload();

        assertEquals(1020, entity.taxCollectorPods());
        assertEquals(2, entity.maxTaxCollectors());
        assertEquals(4, entity.boostPoints());
    }

    @Test
    void boostCharacteristicErrors() throws Exception {
        assertGuildError(GuildException.Reason.NOT_ENOUGH_BOOST_POINTS, () -> guild.boost(boss, GuildBoost.WISDOM));

        guild.addExperience(15000);
        guild.entity().setTaxCollectorWisdom(400);

        assertGuildError(GuildException.Reason.BOOST_LIMIT_REACHED, () -> guild.boost(boss, GuildBoost.WISDOM));

        GameGuildMember member = recruit(5);
        assertGuildError(GuildException.Reason.NOT_ENOUGH_RIGHTS, () -> guild.boost(member, GuildBoost.PODS));

        assertEquals(15, guild.boostPoints());
    }

    @Test
    void boostWithRight() throws Exception {
        guild.addExperience(15000);
        GameGuildMember member = recruit(5, GuildRight.MANAGE_BOOST);

        guild.boost(member, GuildBoost.PROSPECTING);

        assertEquals(101, guild.characteristic(GuildBoost.PROSPECTING));
    }

    @Test
    void boostSpell() {
        guild.addExperience(15000);

        guild.boostSpell(boss, 462);

        assertEquals(1, guild.spells().get(462));
        assertEquals(10, guild.boostPoints());
        assertEquals(1, reload().spells().get(462));
    }

    @Test
    void boostSpellErrors() {
        assertGuildError(GuildException.Reason.INVALID_SPELL, () -> guild.boostSpell(boss, 404));
        assertGuildError(GuildException.Reason.NOT_ENOUGH_BOOST_POINTS, () -> guild.boostSpell(boss, 462));

        guild.addExperience(15000);
        guild.entity().spells().put(462, 5);

        assertGuildError(GuildException.Reason.BOOST_LIMIT_REACHED, () -> guild.boostSpell(boss, 462));
    }

    @Test
    void forgetCharacteristic() {
        guild.addExperience(15000);
        guild.boost(boss, GuildBoost.PODS);
        guild.boost(boss, GuildBoost.TAX_COLLECTORS);
        assertEquals(4, guild.boostPoints());

        assertTrue(guild.canForget(boss, GuildBoost.PODS));
        guild.forget(boss, GuildBoost.PODS);
        assertEquals(1000, guild.characteristic(GuildBoost.PODS));
        assertEquals(5, guild.boostPoints());

        guild.forget(boss, GuildBoost.TAX_COLLECTORS);
        assertEquals(1, guild.characteristic(GuildBoost.TAX_COLLECTORS));
        assertEquals(15, guild.boostPoints());

        Guild entity = reload();

        assertEquals(1000, entity.taxCollectorPods());
        assertEquals(1, entity.maxTaxCollectors());
        assertEquals(15, entity.boostPoints());
    }

    @Test
    void forgetCharacteristicErrors() throws Exception {
        for (GuildBoost boost : GuildBoost.values()) {
            assertFalse(guild.canForget(boss, boost));
            assertGuildError(GuildException.Reason.INVALID_VALUE, () -> guild.forget(boss, boost));
        }

        guild.entity().setTaxCollectorWisdom(150);

        GameGuildMember member = recruit(5);
        assertFalse(guild.canForget(member, GuildBoost.WISDOM));
        assertGuildError(GuildException.Reason.NOT_ENOUGH_RIGHTS, () -> guild.forget(member, GuildBoost.WISDOM));

        GameGuildMember other = recruit(6, GuildRight.MANAGE_BOOST);
        assertTrue(guild.canForget(other, GuildBoost.WISDOM));
        guild.forget(other, GuildBoost.WISDOM);
        assertEquals(149, guild.characteristic(GuildBoost.WISDOM));
        assertEquals(1, guild.boostPoints());
    }

    @Test
    void forgetSpell() {
        guild.addExperience(15000);
        guild.boostSpell(boss, 462);
        guild.boostSpell(boss, 462);
        assertEquals(5, guild.boostPoints());

        assertTrue(guild.canForgetSpell(boss, 462));
        guild.forgetSpell(boss, 462);

        assertEquals(1, guild.spells().get(462));
        assertEquals(10, guild.boostPoints());
        assertEquals(1, reload().spells().get(462));
        assertEquals(10, reload().boostPoints());
    }

    @Test
    void forgetSpellErrors() throws Exception {
        assertFalse(guild.canForgetSpell(boss, 404));
        assertGuildError(GuildException.Reason.INVALID_SPELL, () -> guild.forgetSpell(boss, 404));

        assertFalse(guild.canForgetSpell(boss, 462));
        assertGuildError(GuildException.Reason.INVALID_VALUE, () -> guild.forgetSpell(boss, 462));

        guild.entity().spells().put(462, 2);

        GameGuildMember member = recruit(5);
        assertFalse(guild.canForgetSpell(member, 462));
        assertGuildError(GuildException.Reason.NOT_ENOUGH_RIGHTS, () -> guild.forgetSpell(member, 462));

        assertEquals(2, guild.spells().get(462));
        assertEquals(0, guild.boostPoints());
    }

    @Test
    void join() throws Exception {
        GamePlayer player = makeSimpleGamePlayer(5);
        AtomicReference<GuildJoined> joined = new AtomicReference<>();
        player.dispatcher().add(GuildJoined.class, joined::set);

        GameGuildMember member = guild.join(player);

        assertEquals(GameGuildMember.RANK_NEW, member.rank());
        assertEquals(0, member.rights());
        assertFalse(member.isBoss());
        assertSame(player, member.player());
        assertSame(member, guild.member(5));
        assertSame(member, guild.member("player_5"));
        assertSame(guild, service.byPlayer(player));
        assertSame(member, joined.get().member());
        assertEquals(2, guild.members().size());
        assertTrue(container.get(GuildMemberRepository.class).has(new GuildMember(5)));
    }

    @Test
    void joinAlreadyInGuild() throws Exception {
        GamePlayer player = makeSimpleGamePlayer(5);
        service.create(player, "Other", new GuildEmblem(4, 3, 2, 1));

        assertGuildError(GuildException.Reason.ALREADY_IN_GUILD, () -> guild.join(player));
        assertGuildError(GuildException.Reason.ALREADY_IN_GUILD, () -> guild.join(bossPlayer));
    }

    @Test
    void kick() throws Exception {
        GameGuildMember member = recruit(5);
        GamePlayer player = member.player();
        AtomicReference<GuildLeft> left = new AtomicReference<>();
        player.dispatcher().add(GuildLeft.class, left::set);

        guild.kick(boss, member);

        assertNull(guild.member(5));
        assertNull(service.byPlayer(player));
        assertFalse(member.isOnline());
        assertFalse(container.get(GuildMemberRepository.class).has(new GuildMember(5)));
        assertSame(member, left.get().member());
        assertEquals("Bob", left.get().kickedBy());
        assertFalse(left.get().isVoluntary());
    }

    @Test
    void kickErrors() throws Exception {
        GameGuildMember member = recruit(5);
        GameGuildMember banner = recruit(6, GuildRight.BAN);

        assertGuildError(GuildException.Reason.NOT_ENOUGH_RIGHTS, () -> guild.kick(member, banner));
        assertGuildError(GuildException.Reason.BOSS_CANNOT_BE_KICKED, () -> guild.kick(banner, boss));

        GameGuild other = service.create(makeSimpleGamePlayer(7), "Other", new GuildEmblem(4, 3, 2, 1));

        assertGuildError(GuildException.Reason.NOT_A_MEMBER, () -> guild.kick(boss, other.member(7)));

        guild.kick(banner, member);
        assertNull(guild.member(5));
    }

    @Test
    void kickSelfShouldLeave() throws Exception {
        GameGuildMember member = recruit(5);
        AtomicReference<GuildLeft> left = new AtomicReference<>();
        member.player().dispatcher().add(GuildLeft.class, left::set);

        guild.kick(member, member);

        assertNull(guild.member(5));
        assertTrue(left.get().isVoluntary());
    }

    @Test
    void lastMemberLeaveShouldDispatchGuildDeleted() {
        AtomicReference<GuildDeleted> deleted = new AtomicReference<>();
        container.get(ListenerAggregate.class).add(GuildDeleted.class, deleted::set);

        guild.leave(boss);

        assertSame(guild, deleted.get().guild());
    }

    @Test
    void valid() throws Exception {
        assertFalse(guild.valid());

        setConfigValue("guild.validMembers", "2");
        assertFalse(guild.valid());

        recruit(5);
        assertTrue(guild.valid());
    }

    @Test
    void bossCannotLeaveWithOtherMembers() throws Exception {
        recruit(5);

        assertGuildError(GuildException.Reason.BOSS_CANNOT_LEAVE, () -> guild.leave(boss));
        assertSame(boss, guild.member(bossPlayer.id()));
    }

    @Test
    void lastMemberLeaveShouldDeleteGuild() {
        AtomicReference<GuildLeft> left = new AtomicReference<>();
        bossPlayer.dispatcher().add(GuildLeft.class, left::set);

        guild.leave(boss);

        assertNull(service.get(guild.id()));
        assertNull(service.byPlayer(bossPlayer));
        assertFalse(container.get(GuildRepository.class).has(new Guild(guild.id())));
        assertTrue(left.get().isVoluntary());
    }

    @Test
    void changeMemberByBoss() throws Exception {
        GameGuildMember member = recruit(5);

        guild.changeMember(boss, member, 3, 10, GuildRight.INVITE.value() | GuildRight.BAN.value() | GuildRight.BOSS.value() | 1024);

        assertEquals(3, member.rank());
        assertEquals(10, member.experiencePercent());
        assertEquals(GuildRight.INVITE.value() | GuildRight.BAN.value(), member.rights());
        assertFalse(member.isBoss());

        GuildMember entity = container.get(GuildMemberRepository.class).get(new GuildMember(5));

        assertEquals(3, entity.rank());
        assertEquals(10, entity.experiencePercent());
        assertEquals(GuildRight.INVITE.value() | GuildRight.BAN.value(), entity.rights());
    }

    @Test
    void bossChangeItselfShouldOnlyChangeExperiencePercent() {
        guild.changeMember(boss, boss, 5, 20, 0);

        assertTrue(boss.isBoss());
        assertEquals(GameGuildMember.RANK_BOSS, boss.rank());
        assertEquals(20, boss.experiencePercent());
    }

    @Test
    void transferLeadership() throws Exception {
        GameGuildMember member = recruit(5);

        guild.changeMember(boss, member, GameGuildMember.RANK_BOSS, 0, 0);

        assertTrue(member.isBoss());
        assertEquals(GameGuildMember.RANK_BOSS, member.rank());
        assertFalse(boss.isBoss());
        assertEquals(GameGuildMember.RANK_SECOND_IN_COMMAND, boss.rank());
        assertEquals(GuildRight.ALL & ~GuildRight.BOSS.value(), boss.rights());

        assertTrue(GuildRight.BOSS.in(container.get(GuildMemberRepository.class).get(new GuildMember(5)).rights()));
        assertFalse(GuildRight.BOSS.in(container.get(GuildMemberRepository.class).get(new GuildMember(bossPlayer.id())).rights()));
    }

    @Test
    void changeMemberWithoutRightsShouldBeIgnored() throws Exception {
        GameGuildMember changer = recruit(5);
        GameGuildMember member = recruit(6);

        guild.changeMember(changer, member, 3, 10, GuildRight.INVITE.value());
        guild.changeMember(changer, changer, 3, 10, GuildRight.INVITE.value());

        assertEquals(0, member.rank());
        assertEquals(0, member.experiencePercent());
        assertEquals(0, member.rights());
        assertEquals(0, changer.rank());
        assertEquals(0, changer.experiencePercent());
        assertEquals(0, changer.rights());
    }

    @Test
    void changeMemberWithPartialRights() throws Exception {
        GameGuildMember changer = recruit(5, GuildRight.MANAGE_RANKS);
        GameGuildMember member = recruit(6);

        guild.changeMember(changer, member, 3, 10, GuildRight.INVITE.value());

        assertEquals(3, member.rank());
        assertEquals(0, member.experiencePercent());
        assertEquals(0, member.rights());

        changer.entity().setRights(GuildRight.MANAGE_RIGHTS.value() | GuildRight.MANAGE_XP_CONTRIBUTION.value());
        guild.changeMember(changer, member, GameGuildMember.RANK_BOSS, 10, GuildRight.INVITE.value());

        assertEquals(3, member.rank());
        assertEquals(10, member.experiencePercent());
        assertEquals(GuildRight.INVITE.value(), member.rights());

        guild.changeMember(changer, member, 3, 10, GuildRight.BOSS.value());
        assertEquals(GuildRight.INVITE.value(), member.rights());
    }

    @Test
    void memberCannotChangeBossRankOrRights() throws Exception {
        GameGuildMember changer = recruit(5, GuildRight.MANAGE_RANKS, GuildRight.MANAGE_RIGHTS);

        guild.changeMember(changer, boss, 3, 0, 0);

        assertTrue(boss.isBoss());
        assertEquals(GameGuildMember.RANK_BOSS, boss.rank());
    }

    @Test
    void changeMemberInvalidValues() throws Exception {
        GameGuildMember member = recruit(5);

        assertGuildError(GuildException.Reason.INVALID_VALUE, () -> guild.changeMember(boss, member, -1, 0, 0));
        assertGuildError(GuildException.Reason.INVALID_VALUE, () -> guild.changeMember(boss, member, 0, -1, 0));
        assertGuildError(GuildException.Reason.INVALID_VALUE, () -> guild.changeMember(boss, member, 0, 91, 0));
        assertGuildError(GuildException.Reason.INVALID_VALUE, () -> guild.changeMember(boss, member, 0, 0, -1));
    }

    @Test
    void send() {
        guild.send("hello");

        requestStack.assertLast("hello");
    }

    @Test
    void giveExperience() throws Exception {
        guild.giveExperience(boss, 15000);
        guild.giveExperience(boss, 1000);

        assertEquals(16000, guild.experience());
        assertEquals(4, guild.level());
        assertEquals(16000, boss.givenExperience());
        assertEquals(16000, container.get(GuildMemberRepository.class).byGuild(guild.id()).iterator().next().givenExperience());
    }

    @Test
    void giveExperienceNotAMember() throws Exception {
        GameGuild other = service.create(makeSimpleGamePlayer(5), "Other", new GuildEmblem(5, 6, 7, 8));

        assertThrows(GuildException.class, () -> other.giveExperience(boss, 1000));
        assertEquals(0, other.experience());
        assertEquals(0, boss.givenExperience());
    }
}
