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

package fr.quatrevieux.araknemu.network.game.out.party;

/**
 * Error on party invitation
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Party.as#L64
 */
public final class PartyInvitationError {
    private final String error;

    private PartyInvitationError(String error) {
        this.error = error;
    }

    @Override
    public String toString() {
        return "PIE" + error;
    }

    /**
     * The invited player is already in a party
     */
    public static PartyInvitationError alreadyInParty() {
        return new PartyInvitationError("a");
    }

    /**
     * The party is full
     */
    public static PartyInvitationError full() {
        return new PartyInvitationError("f");
    }

    /**
     * The invited player is not found, or not connected
     *
     * @param name The requested player name
     */
    public static PartyInvitationError notFound(String name) {
        return new PartyInvitationError("n" + name);
    }
}
