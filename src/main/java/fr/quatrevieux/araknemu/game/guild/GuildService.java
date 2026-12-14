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

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.data.living.repository.guild.GuildMemberRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.GuildRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerRepository;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.guild.event.GuildDeleted;
import fr.quatrevieux.araknemu.game.guild.event.GuildJoined;
import fr.quatrevieux.araknemu.game.guild.event.GuildLeft;
import fr.quatrevieux.araknemu.game.listener.guild.DetachGuildMember;
import fr.quatrevieux.araknemu.game.listener.guild.RefreshSpriteOnGuildJoined;
import fr.quatrevieux.araknemu.game.listener.guild.RefreshSpriteOnGuildLeft;
import fr.quatrevieux.araknemu.game.listener.guild.SendGuildLeft;
import fr.quatrevieux.araknemu.game.listener.guild.SendGuildStats;
import fr.quatrevieux.araknemu.game.listener.guild.SendGuildStatsOnGameJoined;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Service for handle guilds
 * All guilds of the server are loaded on startup
 */
public final class GuildService implements PreloadableService, EventsSubscriber {
    /**
     * Tax collector spells available for all guilds
     */
    public static final int[] TAX_COLLECTOR_SPELLS = {451, 452, 453, 454, 455, 456, 457, 458, 459, 460, 461, 462};

    /**
     * Guild experience is the player experience multiplied by this factor
     */
    public static final int EXPERIENCE_FACTOR = 10;

    private final GuildRepository guildRepository;
    private final GuildMemberRepository memberRepository;
    private final PlayerRepository playerRepository;
    private final PlayerExperienceService experienceService;
    private final GameConfiguration configuration;
    private final Dispatcher dispatcher;

    private final Map<Integer, GameGuild> guilds = new ConcurrentHashMap<>();
    private final Map<Integer, GameGuild> guildsByPlayer = new ConcurrentHashMap<>();

    public GuildService(GuildRepository guildRepository, GuildMemberRepository memberRepository, PlayerRepository playerRepository, PlayerExperienceService experienceService, GameConfiguration configuration, Dispatcher dispatcher) {
        this.guildRepository = guildRepository;
        this.memberRepository = memberRepository;
        this.playerRepository = playerRepository;
        this.experienceService = experienceService;
        this.configuration = configuration;
        this.dispatcher = dispatcher;
    }

    @Override
    public void init(Logger logger) {
        logger.info("Loading guilds...");

        guilds.clear();
        guildsByPlayer.clear();

        for (Guild entity : guildRepository.byServer(configuration.id())) {
            final GameGuild guild = new GameGuild(entity, this);

            for (GuildMember memberEntity : memberRepository.byGuild(entity.id())) {
                try {
                    final Player player = playerRepository.get(new Player(memberEntity.playerId()));

                    guild.register(new GameGuildMember(guild, memberEntity, player.name(), player.race(), player.gender(), player.level(), player.alignment(), player.offlineSince()));
                    guildsByPlayer.put(memberEntity.playerId(), guild);
                } catch (EntityNotFoundException e) {
                    logger.warn("Character {} of guild {} is not found : remove the membership", memberEntity.playerId(), entity.name());
                    memberRepository.delete(memberEntity);
                }
            }

            if (guild.members().isEmpty()) {
                logger.warn("The guild {} has no members : delete it", entity.name());
                guildRepository.delete(entity);
                continue;
            }

            guilds.put(guild.id(), guild);
        }

        logger.info("{} guilds loaded", guilds.size());
    }

    @Override
    public String name() {
        return "guild";
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new InitializeGuildMember(),
        };
    }

    /**
     * Get all loaded guilds
     */
    public Collection<GameGuild> all() {
        return Collections.unmodifiableCollection(guilds.values());
    }

    /**
     * Get a guild by its id
     *
     * @param id The guild id
     *
     * @return The guild, or null if not found
     */
    public @Nullable GameGuild get(int id) {
        return guilds.get(id);
    }

    /**
     * Get a guild by its name (case insensitive)
     *
     * @param name The guild name
     *
     * @return The guild, or null if not found
     */
    public @Nullable GameGuild byName(String name) {
        for (GameGuild guild : guilds.values()) {
            if (guild.name().equalsIgnoreCase(name)) {
                return guild;
            }
        }

        return null;
    }

    /**
     * Get the guild of the given player
     *
     * @param player The player
     *
     * @return The guild, or null if the player has no guild
     */
    public @Nullable GameGuild byPlayer(GamePlayer player) {
        return guildsByPlayer.get(player.id());
    }

    /**
     * Get the guild membership of the given player
     *
     * @param player The player
     *
     * @return The member, or null if the player has no guild
     */
    public @Nullable GameGuildMember member(GamePlayer player) {
        final GameGuild guild = guildsByPlayer.get(player.id());

        return guild != null ? guild.member(player.id()) : null;
    }

    /**
     * Create a new guild
     * The player will be the leader of the guild
     *
     * @param player The guild creator
     * @param name The guild name
     * @param emblem The guild emblem
     *
     * @return The created guild
     *
     * @throws GuildException When the guild cannot be created
     */
    public synchronized GameGuild create(GamePlayer player, String name, GuildEmblem emblem) {
        if (guildsByPlayer.containsKey(player.id())) {
            throw new GuildException(GuildException.Reason.ALREADY_IN_GUILD);
        }

        if (!isValidName(name)) {
            throw new GuildException(GuildException.Reason.INVALID_NAME);
        }

        if (byName(name) != null) {
            throw new GuildException(GuildException.Reason.NAME_ALREADY_USED);
        }

        for (GameGuild other : guilds.values()) {
            if (other.emblem().equals(emblem)) {
                throw new GuildException(GuildException.Reason.EMBLEM_ALREADY_USED);
            }
        }

        final Map<Integer, Integer> spells = new LinkedHashMap<>();

        for (int spellId : TAX_COLLECTOR_SPELLS) {
            spells.put(spellId, 0);
        }

        final Guild entity = guildRepository.add(new Guild(
            -1,
            configuration.id(),
            name,
            emblem,
            1,
            0,
            0,
            GuildBoost.PODS.initial(),
            GuildBoost.PROSPECTING.initial(),
            GuildBoost.WISDOM.initial(),
            GuildBoost.TAX_COLLECTORS.initial(),
            spells
        ));

        final GameGuild guild = new GameGuild(entity, this);

        guilds.put(guild.id(), guild);
        addMember(guild, player, GameGuildMember.RANK_BOSS, GuildRight.BOSS.value());

        return guild;
    }

    /**
     * Check if the guild name is valid
     *
     * @param name The name to check
     */
    public boolean isValidName(String name) {
        final GameConfiguration.GuildConfiguration guildConfiguration = configuration.guild();

        return name.length() >= guildConfiguration.nameMinLength()
            && name.length() <= guildConfiguration.nameMaxLength()
            && Pattern.matches(guildConfiguration.nameRegex(), name)
        ;
    }

    /**
     * Mark the member as offline
     *
     * @param member The member to detach
     */
    public void detach(GameGuildMember member) {
        member.detach();
    }

    /**
     * Get the minimal experience of the given guild level
     */
    @SuppressWarnings("return") // Experience is always positive
    public @NonNegative long experienceForLevel(int level) {
        return experienceService.byLevel(level).experience() * EXPERIENCE_FACTOR;
    }

    /**
     * Add the player as member of the guild
     */
    synchronized GameGuildMember addMember(GameGuild guild, GamePlayer player, int rank, int rights) {
        if (guildsByPlayer.containsKey(player.id())) {
            throw new GuildException(GuildException.Reason.ALREADY_IN_GUILD);
        }

        if (rank < 0) {
            throw new GuildException(GuildException.Reason.INVALID_VALUE);
        }

        final GuildMember entity = memberRepository.add(new GuildMember(player.id(), guild.id(), rank, rights, 0, 0));
        final GameGuildMember member = new GameGuildMember(
            guild,
            entity,
            player.name(),
            player.spriteInfo().race(),
            player.spriteInfo().gender(),
            player.properties().experience().level(),
            player.properties().alignment().side()
        );

        member.attach(player);
        guild.register(member);
        guildsByPlayer.put(player.id(), guild);

        player.dispatch(new GuildJoined(guild, member));

        return member;
    }

    /**
     * Remove a member from the guild
     */
    synchronized void removeMember(GameGuild guild, GameGuildMember member, String kickedBy) {
        final GamePlayer player = member.player();

        guild.unregister(member);
        guildsByPlayer.remove(member.id());
        memberRepository.delete(member.entity());
        member.detach();

        if (player != null) {
            player.dispatch(new GuildLeft(guild, member, kickedBy));
        }
    }

    /**
     * Delete an empty guild
     */
    synchronized void delete(GameGuild guild) {
        guilds.remove(guild.id());
        guildRepository.delete(guild.entity());
        dispatcher.dispatch(new GuildDeleted(guild));
    }

    /**
     * Get the minimal number of members for a valid guild
     */
    @Positive int validMembers() {
        return configuration.guild().validMembers();
    }

    /**
     * Save the guild entity
     */
    void save(GameGuild guild) {
        guildRepository.save(guild.entity());
    }

    /**
     * Save the guild member entity
     */
    void save(GameGuildMember member) {
        memberRepository.save(member.entity());
    }

    /**
     * Attach the guild member to the loaded player, and register guild listeners
     */
    private final class InitializeGuildMember implements Listener<PlayerLoaded> {
        @Override
        public void on(PlayerLoaded event) {
            final GamePlayer player = event.player();
            final GameGuildMember member = member(player);

            if (member != null) {
                member.attach(player);
            }

            player.dispatcher().add(new DetachGuildMember(GuildService.this, player));
            player.dispatcher().add(new SendGuildStats(player));
            player.dispatcher().add(new SendGuildStatsOnGameJoined(player));
            player.dispatcher().add(new SendGuildLeft(player));
            player.dispatcher().add(new RefreshSpriteOnGuildJoined(player));
            player.dispatcher().add(new RefreshSpriteOnGuildLeft(player));
        }

        @Override
        public Class<PlayerLoaded> event() {
            return PlayerLoaded.class;
        }
    }
}
