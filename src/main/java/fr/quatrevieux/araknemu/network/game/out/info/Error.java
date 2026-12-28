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

import fr.arakne.utils.value.Interval;

import java.util.HashMap;
import java.util.Map;

/**
 * Error message
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Infos.as#L96
 */
public final class Error extends AbstractInformationMessage {
    private static final Map<Integer, Error> simpleErrorsByCode = new HashMap<>();

    public Error(Entry... entries) {
        super(Type.ERROR, entries);
    }

    public Error(int id) {
        this(new Entry(id));
    }

    public Error(int id, Object... arguments) {
        this(new Entry(id, arguments));
    }

    /**
     * Get the welcome message
     */
    public static Error welcome() {
        return forCode(89);
    }

    /**
     * Cannot do the action on this server
     */
    public static Error cantDoOnServer() {
        return forCode(226);
    }

    /**
     * Cannot do the action on the current state
     */
    public static Error cantDoOnCurrentState() {
        return forCode(116);
    }

    /**
     * Cannot learn the spell
     *
     * @param spellId The spell
     */
    public static Error cantLearnSpell(int spellId) {
        return new Error(7, spellId);
    }

    /**
     * Cannot cast the spell : not in the spell list
     */
    public static Error cantCastNotFound() {
        return forCode(169);
    }

    /**
     * Cannot cast the spell : not enough action points
     *
     * @param available The available action points
     * @param required The required action points for cast the spell
     */
    public static Error cantCastNotEnoughActionPoints(int available, int required) {
        return new Error(170, available, required);
    }

    /**
     * Cannot cast the spell : The target cell is invalid
     */
    public static Error cantCastInvalidCell() {
        return forCode(193);
    }

    /**
     * Cannot cast the spell : The target cell is not available
     */
    public static Error cantCastCellNotAvailable() {
        return forCode(172);
    }

    /**
     * Cannot cast the spell : The target cell is not in line
     */
    public static Error cantCastLineLaunch() {
        return forCode(173);
    }

    /**
     * Cannot cast the spell : The sight is blocked
     */
    public static Error cantCastSightBlocked() {
        return forCode(174);
    }

    /**
     * Cannot cast the spell : The cast is in invalid state
     */
    public static Error cantCastBadState() {
        return forCode(116);
    }

    /**
     * Cannot cast the spell : the cell is out of range
     *
     * @param range The spell range
     * @param distance The cell distance
     */
    public static Error cantCastBadRange(Interval range, int distance) {
        return new Error(171, range.min(), range.max(), distance);
    }

    /**
     * Cannot cast the spell
     */
    public static Error cantCast() {
        return forCode(175);
    }

    /**
     * Cannot perform the action during fight
     */
    public static Error cantDoDuringFight() {
        return forCode(91);
    }

    /**
     * Cannot move : the player is overweight
     */
    public static Error cantMoveOverweight() {
        return forCode(12);
    }

    /**
     * A shutdown is scheduled
     *
     * @param delay The delay string. The value is not translated.
     */
    public static Error shutdownScheduled(String delay) {
        return new Error(15, delay);
    }

    /**
     * A game server save is in progress
     */
    public static Error saveInProgress() {
        return forCode(164);
    }

    /**
     * The current game server save is terminated
     */
    public static Error saveTerminated() {
        return forCode(165);
    }

    /**
     * The player cannot join the fight as spectator
     */
    public static Error cantJoinFightAsSpectator() {
        return forCode(57);
    }

    /**
     * Cannot cast the invocation spell : maximum summoned created number is reached
     *
     * @param max Actual maximum summoned creatures
     *
     * @see fr.quatrevieux.araknemu.data.constant.Characteristic#MAX_SUMMONED_CREATURES Characteristic value to pass as parameter
     */
    public static Error cantCastMaxSummonedCreaturesReached(int max) {
        return new Error(203, max);
    }

    /**
     * Create and cache a simple Error with a code
     *
     * @param code The error code
     *
     * @return The Error instance
     */
    /**
     * Not enough kamas for hiring a tax collector
     */
    public static Error cantHireTaxCollectorNotEnoughKamas() {
        return forCode(82);
    }

    /**
     * A tax collector is already placed on the current map
     */
    public static Error taxCollectorAlreadyOnMap() {
        return new Error(168, 1);
    }

    /**
     * A tax collector cannot be placed on the current map
     */
    public static Error cantPlaceTaxCollectorOnMap() {
        return forCode(13);
    }

    /**
     * Cannot start the merchant mode with an empty store
     */
    public static Error merchantStoreEmpty() {
        return forCode(23);
    }

    /**
     * The maximum number of merchants on the map is reached
     *
     * @param max The maximum number of merchants
     */
    public static Error tooManyMerchantsOnMap(int max) {
        return new Error(25, max);
    }

    /**
     * Not enough kamas to pay the merchant mode tax
     */
    public static Error cantPayMerchantTax() {
        return forCode(76);
    }

    /**
     * The emote to learn is already known by the player
     */
    public static Error emoteAlreadyKnown() {
        return forCode(58);
    }

    /**
     * The pet cannot follow its master on a mount : it is hidden while the player rides
     */
    public static Error petCannotFollowOnMount() {
        return forCode(88);
    }

    /**
     * Not enough kamas to perform the action
     */
    public static Error notEnoughKamas() {
        return forCode(82);
    }

    /**
     * The player must be a guild member to perform this action
     */
    public static Error notInGuild() {
        return forCode(135);
    }

    /**
     * Incarnam is no longer accessible : the player level is too high
     */
    public static Error incarnamNotAccessible() {
        return forCode(127);
    }

    /**
     * The ethereal weapon of the player has no more durability, and has been destroyed
     */
    public static Error etherealWeaponBroken() {
        return forCode(60);
    }

    /**
     * A living item cannot be equipped directly : it must be associated to an equipped item of its type
     */
    public static Error livingItemNeedsHost() {
        return forCode(161);
    }

    /**
     * A living item cannot be associated to an item which is not exchangeable
     */
    public static Error livingItemHostNotExchangeable() {
        return forCode(162);
    }

    /**
     * The living item refuses to eat for the moment (it is fat)
     */
    public static Error livingItemNotHungry() {
        return forCode(163);
    }

    /**
     * Some conditions are not satisfied
     */
    public static Error conditionsNotSatisfied() {
        return forCode(1);
    }

    /**
     * The dishonor points of the player forbid this action
     */
    public static Error dishonored() {
        return forCode(83);
    }

    /**
     * A prism cannot be placed on this map (no aggression possible)
     */
    public static Error cantPlacePrismOnMap() {
        return forCode(146);
    }

    /**
     * A prism cannot be placed into this subarea (not conquerable, or not next to an allied territory)
     */
    public static Error cantPlacePrismInSubArea() {
        return forCode(147);
    }

    /**
     * The PvP mode must be enabled since 5 minutes to place a prism
     */
    public static Error prismRequiresWings() {
        return forCode(148);
    }

    /**
     * The subarea has already a prism
     */
    public static Error prismAlreadyInSubArea() {
        return forCode(149);
    }

    /**
     * The alignment does not own enough conquest villages to capture another subarea
     */
    public static Error notEnoughBaseTerritories() {
        return forCode(152);
    }

    /**
     * The balance of the subarea is not favourable to place a prism : too many enemies
     */
    public static Error prismTooManyEnemies() {
        return forCode(153);
    }

    /**
     * The prism cannot be attacked during its first hour
     */
    public static Error prismProtected() {
        return forCode(154);
    }

    /**
     * A reservist can only take the place of a lower grade defender
     */
    public static Error prismDefenderHigherGrade() {
        return forCode(156);
    }

    /**
     * The prism cannot be attacked : no territory of the attacker alignment next to its subarea
     */
    public static Error prismTooFar() {
        return forCode(157);
    }

    /**
     * The balance of the subarea is not favourable to attack the prism : too many enemies
     */
    public static Error prismAttackTooManyEnemies() {
        return forCode(160);
    }

    /**
     * The prism cannot be used as destination (removed, attacked, or the player has dishonour points)
     */
    public static Error prismCantAccess() {
        return forCode(143);
    }

    /**
     * The player needs to enable the PvP mode to travel between the prisms
     */
    public static Error prismTravelRequiresWings() {
        return forCode(144);
    }

    /**
     * The transporter is linked to the prism of a conquest village which is not owned by the alignment of the player
     */
    public static Error prismTransporter() {
        return forCode(221);
    }

    /**
     * A fighter has been disconnected, and will leave the fight if he does not come back in time
     *
     * @param name The fighter name
     * @param turns Number of turns before leaving the fight
     */
    public static Error fighterDisconnected(String name, int turns) {
        return new Error(182, name, turns);
    }

    /**
     * A disconnected fighter has come back into the fight
     *
     * @param name The fighter name
     */
    public static Error fighterReconnected(String name) {
        return new Error(184, name);
    }

    private static Error forCode(int code) {
        return simpleErrorsByCode.computeIfAbsent(code, Error::new);
    }
}
