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

import fr.arakne.utils.value.constant.Race;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.repository.guild.GuildMemberRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.GuildRepository;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.guild.event.GuildJoined;
import fr.quatrevieux.araknemu.game.handler.event.Disconnected;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuildServiceTest extends GameBaseCase {
    private GuildService service;
    private int serverId;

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
        serverId = container.get(GameConfiguration.class).id();
        service = container.get(GuildService.class);
        service.init(container.get(Logger.class));
    }

    private Guild pushGuild(int serverId, String name) throws Exception {
        return dataSet.push(new Guild(-1, serverId, name, new GuildEmblem(1, 2, 3, 4), 3, 12000, 10, 1000, 100, 100, 1, new HashMap<>()));
    }

    @Test
    void name() {
        assertEquals("guild", service.name());
    }

    @Test
    void initShouldLoadGuildsAndMembers() throws Exception {
        fr.quatrevieux.araknemu.data.living.entity.player.Player offline = dataSet.createPlayer(5);
        offline.setOfflineSince(java.time.Instant.now().minus(java.time.Duration.ofHours(30)));
        dataSet.pushPlayer(offline);

        Guild guild = pushGuild(serverId, "My guild");
        Guild otherServer = pushGuild(serverId + 1, "Other");
        Guild empty = pushGuild(serverId, "Empty");

        dataSet.push(new GuildMember(5, guild.id(), 1, 1, 10, 1500));
        dataSet.push(new GuildMember(404, guild.id(), 0, 0, 0, 0));
        dataSet.push(new GuildMember(405, empty.id(), 1, 1, 0, 0));

        service.init(container.get(Logger.class));

        assertEquals(1, service.all().size());
        assertNull(service.get(otherServer.id()));
        assertNull(service.get(empty.id()));

        GameGuild loaded = service.get(guild.id());

        assertEquals("My guild", loaded.name());
        assertEquals(3, loaded.level());
        assertEquals(12000, loaded.experience());
        assertEquals(10, loaded.boostPoints());
        assertEquals(new GuildEmblem(1, 2, 3, 4), loaded.emblem());
        assertEquals(1, loaded.members().size());

        GameGuildMember member = loaded.member(5);

        assertEquals("PLAYER_5", member.name());
        assertEquals(30, member.hoursSinceLastConnection());
        assertEquals(1, member.level());
        assertEquals(10 * Race.CRA.ordinal(), member.gfxId());
        assertEquals(1, member.rank());
        assertTrue(member.isBoss());
        assertEquals(10, member.experiencePercent());
        assertEquals(1500, member.givenExperience());
        assertFalse(member.isOnline());

        assertFalse(container.get(GuildMemberRepository.class).has(new GuildMember(404)));
        assertFalse(container.get(GuildRepository.class).has(empty));
        assertTrue(container.get(GuildRepository.class).has(otherServer));
    }

    @Test
    void create() throws Exception {
        GamePlayer player = gamePlayer();
        AtomicReference<GuildJoined> joined = new AtomicReference<>();
        player.dispatcher().add(GuildJoined.class, joined::set);

        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));

        assertEquals("My Guild", guild.name());
        assertEquals(new GuildEmblem(1, 2, 3, 4), guild.emblem());
        assertEquals(1, guild.level());
        assertEquals(0, guild.experience());
        assertEquals(0, guild.boostPoints());
        assertEquals(1000, guild.characteristic(GuildBoost.PODS));
        assertEquals(100, guild.characteristic(GuildBoost.PROSPECTING));
        assertEquals(100, guild.characteristic(GuildBoost.WISDOM));
        assertEquals(1, guild.characteristic(GuildBoost.TAX_COLLECTORS));
        assertEquals(12, guild.spells().size());
        assertTrue(guild.spells().values().stream().allMatch(level -> level == 0));

        GameGuildMember member = guild.member(player.id());

        assertTrue(member.isBoss());
        assertEquals(GameGuildMember.RANK_BOSS, member.rank());
        assertEquals("Bob", member.name());
        assertEquals(50, member.level());
        assertSame(player, member.player());

        assertSame(guild, service.get(guild.id()));
        assertSame(guild, service.byPlayer(player));
        assertSame(member, service.member(player));
        assertSame(guild, service.byName("my guild"));
        assertSame(guild, joined.get().guild());
        assertSame(member, joined.get().member());

        assertEquals("My Guild", container.get(GuildRepository.class).get(new Guild(guild.id())).name());
        assertEquals(guild.id(), container.get(GuildMemberRepository.class).get(new GuildMember(player.id())).guildId());
    }

    @Test
    void createAlreadyInGuild() throws Exception {
        GamePlayer player = gamePlayer();
        service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));

        assertGuildError(GuildException.Reason.ALREADY_IN_GUILD, () -> service.create(player, "Other", new GuildEmblem(4, 3, 2, 1)));
    }

    @Test
    void createInvalidName() throws Exception {
        GamePlayer player = gamePlayer();

        assertGuildError(GuildException.Reason.INVALID_NAME, () -> service.create(player, "Ab", new GuildEmblem(1, 2, 3, 4)));
        assertGuildError(GuildException.Reason.INVALID_NAME, () -> service.create(player, "lowercase", new GuildEmblem(1, 2, 3, 4)));
        assertGuildError(GuildException.Reason.INVALID_NAME, () -> service.create(player, "Invalid1", new GuildEmblem(1, 2, 3, 4)));
        assertGuildError(GuildException.Reason.INVALID_NAME, () -> service.create(player, "Toooooooooooooooooooooooooolong", new GuildEmblem(1, 2, 3, 4)));
        assertNull(service.byPlayer(player));
    }

    @Test
    void createNameAlreadyUsed() throws Exception {
        service.create(makeSimpleGamePlayer(5), "My Guild", new GuildEmblem(1, 2, 3, 4));

        assertGuildError(GuildException.Reason.NAME_ALREADY_USED, () -> service.create(gamePlayer(), "My guild", new GuildEmblem(4, 3, 2, 1)));
    }

    @Test
    void createEmblemAlreadyUsed() throws Exception {
        service.create(makeSimpleGamePlayer(5), "My Guild", new GuildEmblem(1, 2, 3, 4));

        assertGuildError(GuildException.Reason.EMBLEM_ALREADY_USED, () -> service.create(gamePlayer(), "Other", new GuildEmblem(1, 2, 3, 4)));
    }

    @Test
    void isValidName() {
        assertTrue(service.isValidName("Abc"));
        assertTrue(service.isValidName("My Guild"));
        assertTrue(service.isValidName("Les-Bons Copains"));
        assertFalse(service.isValidName("Ab"));
        assertFalse(service.isValidName("abc"));
        assertFalse(service.isValidName("ABC"));
        assertFalse(service.isValidName("My  Guild"));
        assertFalse(service.isValidName("-Guild"));
        assertFalse(service.isValidName("Guild-"));
    }

    @Test
    void notFound() throws Exception {
        assertNull(service.get(404));
        assertNull(service.byName("not found"));
        assertNull(service.byPlayer(gamePlayer()));
        assertNull(service.member(gamePlayer()));
    }

    @Test
    void attachAndDetachMemberOnLoginAndLogout() throws Exception {
        GamePlayer player = makeSimpleGamePlayer(5);
        Guild guild = pushGuild(serverId, "My guild");
        dataSet.push(new GuildMember(5, guild.id(), 1, 1, 0, 0));

        service.init(container.get(Logger.class));

        GameGuildMember member = service.get(guild.id()).member(5);
        assertFalse(member.isOnline());

        container.get(ListenerAggregate.class).dispatch(new PlayerLoaded(player));

        assertTrue(member.isOnline());
        assertSame(player, member.player());

        player.dispatch(new Disconnected());

        assertFalse(member.isOnline());
        assertTrue(player.dispatcher().has(fr.quatrevieux.araknemu.game.listener.guild.DetachGuildMember.class));
    }

    @Test
    void playerLoadedWithoutGuild() throws Exception {
        GamePlayer player = makeSimpleGamePlayer(5);

        container.get(ListenerAggregate.class).dispatch(new PlayerLoaded(player));
        player.dispatch(new Disconnected());

        assertNull(service.member(player));
    }

    static void assertGuildError(GuildException.Reason reason, Executable executable) {
        assertEquals(reason, assertThrows(GuildException.class, executable).reason());
    }
}
