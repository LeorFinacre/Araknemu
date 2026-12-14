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

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.world.util.Sender;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A guild loaded in the game
 */
public final class GameGuild implements Sender {
    /**
     * The maximum guild level
     */
    public static final int MAX_LEVEL = 200;

    /**
     * Number of boost points earned on each level up
     */
    public static final int BOOST_POINTS_PER_LEVEL = 5;

    /**
     * Number of boost points required to upgrade a tax collector spell
     */
    public static final int SPELL_BOOST_COST = 5;

    /**
     * The maximum level of a tax collector spell
     */
    public static final int SPELL_MAX_LEVEL = 5;

    /**
     * The maximum percent of experience a member can give to the guild
     */
    public static final int MAX_EXPERIENCE_PERCENT = 90;

    private final Guild entity;
    private final GuildService service;
    private final Map<Integer, GameGuildMember> members = new ConcurrentHashMap<>();

    public GameGuild(Guild entity, GuildService service) {
        this.entity = entity;
        this.service = service;
    }

    public int id() {
        return entity.id();
    }

    public String name() {
        return entity.name();
    }

    public GuildEmblem emblem() {
        return entity.emblem();
    }

    /**
     * The creation date of the guild
     */
    public Instant creationDate() {
        return entity.creationDate();
    }

    public @Positive int level() {
        return entity.level();
    }

    public @NonNegative long experience() {
        return entity.experience();
    }

    /**
     * The minimal experience of the current level
     */
    public @NonNegative long currentLevelExperience() {
        return service.experienceForLevel(entity.level());
    }

    /**
     * The experience required to reach the next level
     * If the guild has reached the maximum level, the current level experience is returned
     */
    public @NonNegative long nextLevelExperience() {
        return service.experienceForLevel(Math.min(entity.level() + 1, MAX_LEVEL));
    }

    /**
     * Remaining points to spend on tax collector boosts
     */
    public @NonNegative int boostPoints() {
        return entity.boostPoints();
    }

    /**
     * Get the current value of a tax collector characteristic
     *
     * @param boost The characteristic to get
     */
    public @NonNegative int characteristic(GuildBoost boost) {
        return boost.get(entity);
    }

    /**
     * Get the tax collector spells, with their level
     * A level 0 means that the spell is not learned yet
     */
    public Map<Integer, Integer> spells() {
        return Collections.unmodifiableMap(entity.spells());
    }

    /**
     * Get all guild members
     */
    /**
     * Check if the guild has enough members to be valid
     * A valid guild can hire tax collectors, and access to boosts, mount parks and houses
     *
     * @see fr.quatrevieux.araknemu.game.GameConfiguration.GuildConfiguration#validMembers()
     */
    public boolean valid() {
        return members.size() >= service.validMembers();
    }

    public Collection<GameGuildMember> members() {
        return Collections.unmodifiableCollection(members.values());
    }

    /**
     * Get a member by its character id
     *
     * @param playerId The character id
     *
     * @return The member, or null if the character is not member of the guild
     */
    public @Nullable GameGuildMember member(int playerId) {
        return members.get(playerId);
    }

    /**
     * Get a member by its character name (case insensitive)
     *
     * @param name The character name
     *
     * @return The member, or null if there is no member with this name
     */
    public @Nullable GameGuildMember member(String name) {
        for (GameGuildMember member : members.values()) {
            if (member.name().equalsIgnoreCase(name)) {
                return member;
            }
        }

        return null;
    }

    /**
     * Send a packet to all online members
     */
    @Override
    public void send(Object packet) {
        members.values().forEach(member -> member.send(packet));
    }

    /**
     * Add experience to the guild
     * The level and boost points are updated if a new level is reached
     *
     * @param experience Experience to add
     */
    public synchronized void addExperience(@NonNegative long experience) {
        entity.setExperience(entity.experience() + experience);

        while (entity.level() < MAX_LEVEL && entity.experience() >= service.experienceForLevel(entity.level() + 1)) {
            entity.setLevel(entity.level() + 1);
            entity.setBoostPoints(entity.boostPoints() + BOOST_POINTS_PER_LEVEL);
        }

        service.save(this);
    }

    /**
     * Experience given by a member to the guild (e.g. on fight end)
     * The member given experience is updated
     *
     * @param member The member who gives the experience
     * @param experience Experience to give
     *
     * @throws GuildException When the member is not in the guild
     */
    public synchronized void giveExperience(GameGuildMember member, @NonNegative long experience) {
        checkMember(member);

        member.entity().setGivenExperience(member.givenExperience() + experience);
        service.save(member);

        addExperience(experience);
    }

    /**
     * Boost a tax collector characteristic
     *
     * @param member The member who performs the boost
     * @param boost The characteristic to boost
     *
     * @throws GuildException When the boost cannot be performed
     */
    public synchronized void boost(GameGuildMember member, GuildBoost boost) {
        checkMember(member);
        checkRight(member, GuildRight.MANAGE_BOOST);

        final int current = boost.get(entity);

        if (current >= boost.max()) {
            throw new GuildException(GuildException.Reason.BOOST_LIMIT_REACHED);
        }

        spendBoostPoints(boost.cost());
        boost.set(entity, Math.min(current + boost.gain(), boost.max()));
        service.save(this);
    }

    /**
     * Upgrade a tax collector spell of one level
     *
     * @param member The member who performs the boost
     * @param spellId The spell to upgrade
     *
     * @throws GuildException When the boost cannot be performed
     */
    public synchronized void boostSpell(GameGuildMember member, int spellId) {
        checkMember(member);
        checkRight(member, GuildRight.MANAGE_BOOST);

        final Integer level = entity.spells().get(spellId);

        if (level == null) {
            throw new GuildException(GuildException.Reason.INVALID_SPELL);
        }

        if (level >= SPELL_MAX_LEVEL) {
            throw new GuildException(GuildException.Reason.BOOST_LIMIT_REACHED);
        }

        spendBoostPoints(SPELL_BOOST_COST);
        entity.spells().put(spellId, level + 1);
        service.save(this);
    }

    /**
     * Check if one boost of the tax collector characteristic can be forgotten by the member
     * The characteristic cannot be lower than its initial value
     *
     * @param member The member who performs the action
     * @param boost The characteristic to check
     */
    public boolean canForget(GameGuildMember member, GuildBoost boost) {
        return members.get(member.id()) == member
            && member.can(GuildRight.MANAGE_BOOST)
            && boost.get(entity) - boost.gain() >= boost.initial()
        ;
    }

    /**
     * Check if one level of the tax collector spell can be forgotten by the member
     *
     * @param member The member who performs the action
     * @param spellId The spell to check
     */
    public boolean canForgetSpell(GameGuildMember member, int spellId) {
        final Integer level = entity.spells().get(spellId);

        return members.get(member.id()) == member
            && member.can(GuildRight.MANAGE_BOOST)
            && level != null
            && level > 0
        ;
    }

    /**
     * Forget one boost of a tax collector characteristic, and give back its boost points
     *
     * @param member The member who performs the action
     * @param boost The characteristic to decrease
     *
     * @throws GuildException When the boost cannot be forgotten
     */
    public synchronized void forget(GameGuildMember member, GuildBoost boost) {
        checkMember(member);
        checkRight(member, GuildRight.MANAGE_BOOST);

        final int value = boost.get(entity) - boost.gain();

        if (value < boost.initial()) {
            throw new GuildException(GuildException.Reason.INVALID_VALUE);
        }

        boost.set(entity, value);
        entity.setBoostPoints(entity.boostPoints() + boost.cost());
        service.save(this);
    }

    /**
     * Forget one level of a tax collector spell, and give back its boost points
     *
     * @param member The member who performs the action
     * @param spellId The spell to downgrade
     *
     * @throws GuildException When the spell cannot be forgotten
     */
    public synchronized void forgetSpell(GameGuildMember member, int spellId) {
        checkMember(member);
        checkRight(member, GuildRight.MANAGE_BOOST);

        final Integer level = entity.spells().get(spellId);

        if (level == null) {
            throw new GuildException(GuildException.Reason.INVALID_SPELL);
        }

        if (level <= 0) {
            throw new GuildException(GuildException.Reason.INVALID_VALUE);
        }

        entity.spells().put(spellId, level - 1);
        entity.setBoostPoints(entity.boostPoints() + SPELL_BOOST_COST);
        service.save(this);
    }

    /**
     * Add the player to the guild as a new recruit
     *
     * @param player The player to recruit
     *
     * @return The created member
     *
     * @throws GuildException When the player is already in a guild
     */
    public GameGuildMember join(GamePlayer player) {
        return service.addMember(this, player, GameGuildMember.RANK_NEW, 0);
    }

    /**
     * Kick a member from the guild
     * If the kicker is the target, the member will leave the guild
     *
     * @param kicker The member who performs the action
     * @param target The member to kick
     *
     * @throws GuildException When the kick is not allowed
     */
    public synchronized void kick(GameGuildMember kicker, GameGuildMember target) {
        checkMember(kicker);
        checkMember(target);

        if (kicker == target) {
            leave(kicker);
            return;
        }

        checkRight(kicker, GuildRight.BAN);

        if (target.isBoss()) {
            throw new GuildException(GuildException.Reason.BOSS_CANNOT_BE_KICKED);
        }

        service.removeMember(this, target, kicker.name());
    }

    /**
     * The member leaves the guild
     * If there is no more members, the guild is deleted
     *
     * @param member The leaving member
     *
     * @throws GuildException When the guild leader leaves while other members remain
     */
    public synchronized void leave(GameGuildMember member) {
        checkMember(member);

        if (member.isBoss() && members.size() > 1) {
            throw new GuildException(GuildException.Reason.BOSS_CANNOT_LEAVE);
        }

        service.removeMember(this, member, member.name());

        if (members.isEmpty()) {
            service.delete(this);
        }
    }

    /**
     * Change the profile of a member (rank, rights and experience percent)
     * Changes not allowed for the changer are silently ignored
     *
     * If the leader gives the boss rank to another member, the leadership is transferred,
     * and the old leader becomes second in command with all other rights
     *
     * @param changer The member who performs the change
     * @param target The member to change
     * @param rank The new rank
     * @param experiencePercent The new experience percent
     * @param rights The new rights
     *
     * @throws GuildException When a member is not in the guild, or a value is invalid
     */
    public synchronized void changeMember(GameGuildMember changer, GameGuildMember target, int rank, int experiencePercent, int rights) {
        checkMember(changer);
        checkMember(target);

        if (rank < 0 || experiencePercent < 0 || experiencePercent > MAX_EXPERIENCE_PERCENT || rights < 0) {
            throw new GuildException(GuildException.Reason.INVALID_VALUE);
        }

        rights &= GuildRight.ALL;

        if (changer.can(GuildRight.MANAGE_XP_CONTRIBUTION)) {
            target.entity().setExperiencePercent(experiencePercent);
        }

        if (changer.isBoss() && changer != target && rank == GameGuildMember.RANK_BOSS) {
            transferLeadership(changer, target);
        } else {
            target.changeRankAndRights(changer, rank, rights);
        }

        service.save(target);
    }

    /**
     * Register a loaded member
     */
    void register(GameGuildMember member) {
        members.put(member.id(), member);
    }

    /**
     * Remove a member from the members list
     */
    void unregister(GameGuildMember member) {
        members.remove(member.id());
    }

    Guild entity() {
        return entity;
    }

    private void transferLeadership(GameGuildMember oldBoss, GameGuildMember newBoss) {
        oldBoss.entity().setRank(GameGuildMember.RANK_SECOND_IN_COMMAND);
        oldBoss.entity().setRights(GuildRight.ALL & ~GuildRight.BOSS.value());

        newBoss.entity().setRank(GameGuildMember.RANK_BOSS);
        newBoss.entity().setRights(GuildRight.BOSS.value());

        service.save(oldBoss);
    }

    private void spendBoostPoints(@Positive int cost) {
        final int remaining = entity.boostPoints() - cost;

        if (remaining < 0) {
            throw new GuildException(GuildException.Reason.NOT_ENOUGH_BOOST_POINTS);
        }

        entity.setBoostPoints(remaining);
    }

    private void checkMember(GameGuildMember member) {
        if (members.get(member.id()) != member) {
            throw new GuildException(GuildException.Reason.NOT_A_MEMBER);
        }
    }

    private void checkRight(GameGuildMember member, GuildRight right) {
        if (!member.can(right)) {
            throw new GuildException(GuildException.Reason.NOT_ENOUGH_RIGHTS);
        }
    }
}
