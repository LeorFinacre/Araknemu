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

import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.game.player.alignment.event.AlignmentUpdated;
import fr.quatrevieux.araknemu.game.player.alignment.event.HonorChanged;
import fr.quatrevieux.araknemu.game.player.alignment.event.SideChanged;
import fr.quatrevieux.araknemu.game.player.alignment.event.SpecializationChanged;
import fr.quatrevieux.araknemu.game.player.alignment.order.AlignmentFeat;
import fr.quatrevieux.araknemu.game.player.alignment.order.AlignmentOrders;
import fr.quatrevieux.araknemu.game.player.alignment.order.Specialization;
import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.common.value.qual.IntRange;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Alignment of a player : side, honor, dishonor, grade and PvP mode (wings)
 */
public final class PlayerAlignment {
    /**
     * Maximum honor points
     */
    public static final int MAX_HONOR = 18000;

    /**
     * Maximum dishonor points
     */
    public static final int MAX_DISHONOR = 500;

    /**
     * Minimum number of days between two alignment changes with the Amakna administration
     */
    public static final int CHANGE_DELAY_DAYS = 14;

    /**
     * Kamas to pay to become neutral at the grade 1
     */
    public static final long NEUTRAL_BASE_COST = 500;

    /**
     * The "Néophyte" specializations of each alignment (A.s in the alignment lang file)
     */
    public static final int BONTARIAN_NEOPHYTE = 1;
    public static final int BRAKMARIAN_NEOPHYTE = 18;
    public static final int MERCENARY_NEOPHYTE = 34;

    /**
     * Percent of the honor lost when the PvP mode is disabled
     */
    public static final int DISABLE_PVP_HONOR_LOSS = 5;

    /**
     * Minimal honor points of each grade, from the lang file pvp (PP.hp)
     */
    private static final @NonNegative int[] GRADES = {0, 500, 1500, 3000, 5000, 7500, 10000, 12500, 15000, 17500};

    private final Dispatcher dispatcher;
    private final Player entity;

    /**
     * Date of the activation of the PvP mode, kept in memory : the PvP mode of a player loaded with the wings starts on the login
     */
    private volatile @Nullable Instant pvpEnabledDate;

    public PlayerAlignment(Dispatcher dispatcher, Player entity) {
        this.dispatcher = dispatcher;
        this.entity = entity;
        this.pvpEnabledDate = entity.pvpEnabled() ? Instant.now() : null;
    }

    /**
     * The alignment side
     */
    public Alignment side() {
        return entity.alignment();
    }

    /**
     * Check if the player is aligned (Bontarian, Brakmarian or Mercenary)
     */
    public boolean aligned() {
        return entity.alignment().id() > 0;
    }

    public @NonNegative int honor() {
        return entity.honor();
    }

    public @NonNegative int dishonor() {
        return entity.dishonor();
    }

    /**
     * Check if the dishonor points of the player forbid the given action
     *
     * @param sanction The sanction to check
     *
     * @return true if the action is forbidden
     */
    public boolean sanctioned(DishonorSanction sanction) {
        return sanction.appliesTo(entity.dishonor());
    }

    /**
     * Get the grade of the player, from 1 to 10, given by its honor points
     * A not aligned player has the grade 0
     */
    public @IntRange(from = 0, to = 10) int grade() {
        return aligned() ? grade(entity.honor()) : 0;
    }

    /**
     * Is the PvP mode (wings) enabled ?
     */
    public boolean pvpEnabled() {
        return entity.pvpEnabled();
    }

    /**
     * Get the duration since the activation of the PvP mode
     * Used by the conquest, which requires the wings since some minutes to place a prism
     *
     * @return The duration, or zero if the PvP mode is not enabled
     */
    public Duration pvpEnabledDuration() {
        final Instant date = pvpEnabledDate;

        return entity.pvpEnabled() && date != null ? Duration.between(date, Instant.now()) : Duration.ZERO;
    }

    /**
     * Change the alignment side
     * The honor and dishonor points, the alignment level and the order are reset, and the PvP mode is disabled
     */
    public void change(Alignment side) {
        entity.setAlignment(side);
        entity.setHonor(0);
        entity.setDishonor(0);
        entity.setPvpEnabled(false);
        entity.setAlignmentLevel(0);
        entity.setAlignmentOrder(0);
        entity.setAlignmentChangedAt(Instant.now());

        dispatcher.dispatch(new SideChanged(side));
        dispatcher.dispatch(new AlignmentUpdated(true));
    }

    /**
     * Number of full days since the last alignment change
     *
     * @return The number of days, or {@link Long#MAX_VALUE} if the alignment never changed
     */
    public long daysSinceLastChange() {
        final Instant changedAt = entity.alignmentChangedAt();

        if (changedAt == null) {
            return Long.MAX_VALUE;
        }

        return Duration.between(changedAt, Instant.now()).toDays();
    }

    /**
     * Kamas to pay to become neutral, depending on the grade : 500 kamas at the grade 1, doubled at each grade up to 256000 kamas
     */
    public @NonNegative long neutralCost() {
        final int grade = grade();

        return grade == 0 ? 0 : NEUTRAL_BASE_COST << (grade - 1);
    }

    /**
     * Mercenaries take the appearance of the "Disciple Mercenaire" when their PvP mode is enabled
     */
    public boolean disguised() {
        return side() == Alignment.MERCENARY && entity.pvpEnabled();
    }

    /**
     * Get the alignment level, from 0 to {@link AlignmentOrders#MAX_LEVEL}
     * The level gives the specialization of the player in its order
     */
    public @NonNegative int level() {
        return entity.alignmentLevel();
    }

    /**
     * Get the order of the player : the joined one, or the default order of its alignment
     *
     * @return The order id (key of A.o in the alignment lang file), or 0 if the player is not aligned
     */
    public int order() {
        if (!aligned()) {
            return 0;
        }

        final int joined = entity.alignmentOrder();

        return joined > 0 ? joined : AlignmentOrders.defaultOrder(side());
    }

    /**
     * Check if the player has joined an order (i.e. it is not in the default order of its alignment)
     */
    public boolean hasJoinedOrder() {
        return aligned() && entity.alignmentOrder() > 0;
    }

    /**
     * Get the specialization of the player, displayed on the alignment panel
     * It is the specialization of the order with the highest required level reached by the player
     * If the player has joined an order without reaching its first specialization, the specialization of the default order is used ("Néophyte")
     *
     * @return The specialization id, as defined in the alignment lang file (A.s), or 0 if the player is not aligned
     */
    public int specialization() {
        final Specialization specialization = currentSpecialization();

        return specialization == null ? 0 : specialization.id();
    }

    /**
     * Get the feats ("dons") given by the current specialization
     */
    public List<AlignmentFeat> feats() {
        final Specialization specialization = currentSpecialization();

        return specialization == null ? Collections.emptyList() : specialization.feats();
    }

    /**
     * Get a feat of the player
     *
     * @param featId The feat id (key of A.f in the alignment lang file)
     */
    public Optional<AlignmentFeat> feat(int featId) {
        final Specialization specialization = currentSpecialization();

        return specialization == null ? Optional.empty() : specialization.feat(featId);
    }

    /**
     * Add alignment levels, up to {@link AlignmentOrders#MAX_LEVEL}
     * Does nothing if the player is not aligned
     *
     * @return false if the player is not aligned, or already at the maximal level
     */
    public boolean addLevel(@NonNegative int levels) {
        return setLevel(Math.min(entity.alignmentLevel() + levels, AlignmentOrders.MAX_LEVEL));
    }

    /**
     * Define the alignment level, between 0 and {@link AlignmentOrders#MAX_LEVEL}
     * Does nothing if the player is not aligned
     *
     * @return false if the player is not aligned, or if the level is not changed
     */
    public boolean setLevel(@NonNegative int level) {
        final int newLevel = Math.min(level, AlignmentOrders.MAX_LEVEL);

        if (!aligned() || newLevel == entity.alignmentLevel()) {
            return false;
        }

        final int oldSpecialization = specialization();

        entity.setAlignmentLevel(Asserter.castNonNegative(newLevel));
        specializationUpdated(oldSpecialization);

        return true;
    }

    /**
     * Join an order of the alignment of the player
     *
     * @param order The order id (key of A.o in the alignment lang file)
     *
     * @return false if the order cannot be joined : order of another alignment, default order, or order already joined
     */
    public boolean joinOrder(int order) {
        if (!aligned() || !AlignmentOrders.canJoin(side(), order) || entity.alignmentOrder() == order) {
            return false;
        }

        final int oldSpecialization = specialization();

        entity.setAlignmentOrder(order);
        specializationUpdated(oldSpecialization);

        return true;
    }

    /**
     * Leave the joined order : the player goes back to the default order of its alignment
     *
     * @return false if the player has not joined an order
     */
    public boolean leaveOrder() {
        if (!hasJoinedOrder()) {
            return false;
        }

        final int oldSpecialization = specialization();

        entity.setAlignmentOrder(0);
        specializationUpdated(oldSpecialization);

        return true;
    }

    private @Nullable Specialization currentSpecialization() {
        if (!aligned()) {
            return null;
        }

        final Specialization specialization = AlignmentOrders.specialization(order(), entity.alignmentLevel());

        if (specialization != null) {
            return specialization;
        }

        return AlignmentOrders.specialization(AlignmentOrders.defaultOrder(side()), entity.alignmentLevel());
    }

    private void specializationUpdated(int oldSpecialization) {
        final int newSpecialization = specialization();

        if (newSpecialization != oldSpecialization) {
            dispatcher.dispatch(new SpecializationChanged(newSpecialization));
        }

        dispatcher.dispatch(new AlignmentUpdated(false));
    }

    /**
     * Add honor points, up to {@link PlayerAlignment#MAX_HONOR}
     * Does nothing if the player is not aligned
     */
    public void addHonor(@NonNegative int points) {
        changeHonor(Math.min(entity.honor() + points, MAX_HONOR));
    }

    /**
     * Remove honor points
     * Does nothing if the player is not aligned
     */
    public void removeHonor(@NonNegative int points) {
        changeHonor(Math.max(entity.honor() - points, 0));
    }

    /**
     * Add dishonor points, up to {@link PlayerAlignment#MAX_DISHONOR}
     */
    public void addDishonor(@NonNegative int points) {
        changeDishonor(Math.min(entity.dishonor() + points, MAX_DISHONOR));
    }

    /**
     * Remove dishonor points
     */
    public void removeDishonor(@NonNegative int points) {
        changeDishonor(Math.max(entity.dishonor() - points, 0));
    }

    /**
     * The honor points lost when the PvP mode is disabled
     * Mercenaries do not lose honor points
     */
    public @NonNegative int disablePvpCost() {
        if (side() == Alignment.MERCENARY) {
            return 0;
        }

        return entity.honor() * DISABLE_PVP_HONOR_LOSS / 100;
    }

    /**
     * Enable the PvP mode : the wings are displayed
     *
     * @return false if the player is not aligned, or if the PvP mode is already enabled
     */
    public boolean enablePvp() {
        if (!aligned() || entity.pvpEnabled()) {
            return false;
        }

        entity.setPvpEnabled(true);
        pvpEnabledDate = Instant.now();
        dispatcher.dispatch(new AlignmentUpdated(true));

        return true;
    }

    /**
     * Disable the PvP mode, and lose {@link PlayerAlignment#disablePvpCost()} honor points
     *
     * @return false if the PvP mode is not enabled
     */
    public boolean disablePvp() {
        if (!entity.pvpEnabled()) {
            return false;
        }

        final int cost = disablePvpCost();

        entity.setPvpEnabled(false);
        pvpEnabledDate = null;

        if (cost > 0) {
            removeHonor(cost);
        }

        dispatcher.dispatch(new AlignmentUpdated(true));

        return true;
    }

    private void changeHonor(int newHonor) {
        if (!aligned() || newHonor == entity.honor()) {
            return;
        }

        final int oldHonor = entity.honor();
        final int oldGrade = grade();

        entity.setHonor(Asserter.castNonNegative(newHonor));

        final int newGrade = grade();

        dispatcher.dispatch(new HonorChanged(newHonor - oldHonor, oldGrade, newGrade));
        dispatcher.dispatch(new AlignmentUpdated(entity.pvpEnabled() && oldGrade != newGrade));
    }

    private void changeDishonor(int newDishonor) {
        if (newDishonor == entity.dishonor()) {
            return;
        }

        final boolean hadDishonor = entity.dishonor() > 0;

        entity.setDishonor(Asserter.castNonNegative(newDishonor));
        dispatcher.dispatch(new AlignmentUpdated(entity.pvpEnabled() && hadDishonor != (newDishonor > 0)));
    }

    /**
     * Get the honor points required by the current grade
     * Return 0 if the player is not aligned
     */
    @SuppressWarnings("array.access.unsafe.high") // The grade is lower or equal to the number of grades
    public @NonNegative int gradeMinHonor() {
        final int grade = grade();

        return grade == 0 ? 0 : GRADES[grade - 1];
    }

    /**
     * Get the honor points required by the next grade, or the maximum honor for the last grade
     * Return 0 if the player is not aligned
     */
    public @NonNegative int gradeMaxHonor() {
        final int grade = grade();

        if (grade == 0) {
            return 0;
        }

        return grade < GRADES.length ? GRADES[grade] : MAX_HONOR;
    }

    /**
     * Get the grade for the given honor points
     */
    @SuppressWarnings("return") // The grade is always between 1 and 10
    private static @IntRange(from = 1, to = 10) int grade(int honor) {
        int grade = 1;

        while (grade < GRADES.length && honor >= GRADES[grade]) {
            ++grade;
        }

        return grade;
    }
}
