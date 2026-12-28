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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.network.game.out.info;

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.util.Escape;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.LocalDateTime;

/**
 * Information messages
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Infos.as#L96
 */
public final class Information extends AbstractInformationMessage {
    public Information(Entry... entries) {
        super(Type.INFO, entries);
    }

    public Information(int id) {
        this(new Entry(id));
    }

    public Information(int id, Object... arguments) {
        this(new Entry(id, arguments));
    }

    /**
     * A job has been learned
     *
     * @param jobId The learned job
     */
    public static Information jobLearned(int jobId) {
        return new Information(2, jobId);
    }

    /**
     * Experience gained in a job
     *
     * @param experience The gained experience
     * @param jobId The job
     */
    public static Information jobExperienceGained(long experience, int jobId) {
        return new Information(17, experience, jobId);
    }

    /**
     * Neutral success of a smithmagic rune : the rune is applied, but the item loses other characteristics
     */
    public static Information smithmagicNeutralSuccess() {
        return new Information(194);
    }

    /**
     * Failure of a smithmagic rune : the rune is not applied, and the item loses characteristics
     */
    public static Information smithmagicFailure() {
        return new Information(117);
    }

    /**
     * The inventory is full : the harvested resources are lost
     */
    public static Information harvestLost() {
        return new Information(144);
    }

    /**
     * Message for global channel flood
     *
     * @param remainingSeconds Remaining time in seconds before send another message
     */
    public static Information chatFlood(int remainingSeconds) {
        return new Information(115, remainingSeconds);
    }

    /**
     * An item cannot be posted to the channel
     */
    public static Information cannotPostItemOnChannel() {
        return new Information(114);
    }

    /**
     * Add life points message
     *
     * @param value The recovered life points
     */
    public static Information heal(int value) {
        return new Information(1, value);
    }

    /**
     * Message for spell learned
     *
     * @param spellId The learned spell id
     */
    public static Information spellLearn(int spellId) {
        return new Information(3, spellId);
    }

    /**
     * Send message for characteristic boost
     *
     * @param characteristic The boosted characteristic
     * @param value The boost value
     */
    public static @Nullable Information characteristicBoosted(Characteristic characteristic, int value) {
        switch (characteristic) {
            case WISDOM:
                return new Information(9, value);
            case STRENGTH:
                return new Information(10, value);
            case LUCK:
                return new Information(11, value);
            case AGILITY:
                return new Information(12, value);
            case VITALITY:
                return new Information(13, value);
            case INTELLIGENCE:
                return new Information(14, value);
        }

        return null;
    }

    /**
     * The position of the player is saved
     */
    public static Information positionSaved() {
        return new Information(6);
    }

    /**
     * A new zaap has been memorized by the player
     */
    public static Information newZaap() {
        return new Information(24);
    }

    /**
     * Kamas have been earned
     *
     * @param kamas The earned kamas
     */
    public static Information kamasEarned(long kamas) {
        return new Information(45, kamas);
    }

    /**
     * An item has been obtained
     *
     * @param quantity The obtained quantity
     * @param itemTemplateId The item template id
     */
    public static Information itemObtained(int quantity, int itemTemplateId) {
        return new Information(21, quantity, itemTemplateId);
    }

    /**
     * Kamas have been lost
     *
     * @param kamas The lost kamas
     */
    public static Information kamasLost(long kamas) {
        return new Information(46, kamas);
    }

    /**
     * Dishonor points have been won
     *
     * @param points The won dishonor points
     */
    public static Information dishonorWon(int points) {
        return new Information(75, points);
    }

    /**
     * Dishonor points given for a dishonorable fight (aggression of a neutral player, or of a player without PvP mode)
     * "Vous êtes sanctionné par %1 point(s) de déshonneur pour ce combat déshonorant"
     *
     * @param points The won dishonor points
     */
    public static Information dishonorableFight(int points) {
        return new Information(84, points);
    }

    /**
     * Dishonor points redeemed by a won alignment fight
     * "Vous rachetez votre déshonneur de %1 point(s) avec cet acte de bravoure"
     *
     * @param points The removed dishonor points
     */
    public static Information dishonorRedeemed(int points) {
        return new Information(85, points);
    }

    /**
     * Energy points have been lost (after a lost fight)
     *
     * @param energy The lost energy points
     */
    public static Information energyLost(int energy) {
        return new Information(34, energy);
    }

    /**
     * Energy points have been recovered (using an item)
     *
     * @param energy The recovered energy points
     */
    public static Information energyRecovered(int energy) {
        return new Information(7, energy);
    }

    /**
     * Energy points have been recovered while resting (i.e. while offline)
     *
     * @param energy The recovered energy points
     */
    public static Information energyRecoveredByResting(int energy) {
        return new Information(92, energy);
    }

    /**
     * The ghost has been resurrected
     */
    public static Information resurrected() {
        return new Information(33);
    }

    /**
     * The bank tax has been payed
     *
     * @param cost The kamas given by the player
     */
    public static Information bankTaxPayed(long cost) {
        return new Information(20, cost);
    }

    /**
     * Show the last login date and IP address
     *
     * @param localDateTime Last login date in local time
     * @param ipAddress Last login IP address
     */
    public static Information lastLogin(LocalDateTime localDateTime, String ipAddress) {
        return new Information(
            152,
            localDateTime.getYear(), localDateTime.getMonthValue(), localDateTime.getDayOfMonth(),
            localDateTime.getHour(), localDateTime.getMinute(),
            ipAddress
        );
    }

    /**
     * Show the current IP address
     *
     * @param ipAddress IP address to show
     */
    public static Information currentIpAddress(String ipAddress) {
        return new Information(153, ipAddress);
    }

    /**
     * Inform fighter that a spectator has joined the fight
     *
     * @param spectatorName The spectator name
     */
    public static Information spectatorHasJoinFight(String spectatorName) {
        return new Information(36, spectatorName);
    }

    /**
     * Remaining turns before a disconnected fighter leaves the fight
     *
     * @param name The disconnected fighter name
     * @param turns The remaining turns
     */
    public static Information disconnectedFighterRemainingTurns(String name, int turns) {
        return new Information(162, name, turns);
    }

    /**
     * The fight team request help
     */
    public static Information helpRequested() {
        return new Information(103);
    }

    /**
     * The help requested has been stopped
     */
    public static Information helpRequestStopped() {
        return new Information(104);
    }

    /**
     * The fight team has been locked
     */
    public static Information joinTeamLocked() {
        return new Information(95);
    }

    /**
     * Only the members of the party of the leader can join the fight team
     */
    public static Information joinTeamPartyOnly() {
        return new Information(93);
    }

    /**
     * The members of all the parties can join the fight team
     */
    public static Information joinTeamAllParties() {
        return new Information(94);
    }

    /**
     * The fight team has released join of new fighters
     */
    public static Information joinTeamReleased() {
        return new Information(96);
    }

    /**
     * Spectators has been blocked on the fight
     */
    public static Information spectatorsBlocked() {
        return new Information(40);
    }

    /**
     * Spectators has been allowed on the fight
     */
    public static Information spectatorsAllowed() {
        return new Information(39);
    }

    /**
     * The two-handed weapon has been unequipped to equip a shield
     */
    public static Information twoHandedWeaponUnequippedForShield() {
        return new Information(78);
    }

    /**
     * The shield has been unequipped to equip a two-handed weapon
     */
    public static Information shieldUnequippedForTwoHandedWeapon() {
        return new Information(79);
    }

    /**
     * Levels of a spell have been forgotten
     *
     * @param level The spell level before forgetting
     * @param points The given back spell points
     */
    public static Information spellForgotten(int level, int points) {
        return new Information(154, level, points);
    }

    /**
     * A friend has joined the game
     * The character name is displayed as a link which opens the player menu
     *
     * @param pseudo The friend account pseudo
     * @param name The friend character name
     */
    public static Information friendConnected(String pseudo, String name) {
        final String safeName = Escape.html(name);

        return new Information(
            143,
            Escape.html(pseudo) + " (<b><a href='asfunction:onHref,ShowPlayerPopupMenu," + safeName + "'>" + safeName + "</a></b>)"
        );
    }
}
