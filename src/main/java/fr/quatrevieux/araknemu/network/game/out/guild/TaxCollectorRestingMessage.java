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

package fr.quatrevieux.araknemu.network.game.out.guild;

import fr.quatrevieux.araknemu.network.game.out.chat.ServerMessage;

/**
 * Messages sent when a guild tries to hire a tax collector during its rest delay
 * The 1.29 client has no lang message for this case, so a server message is used
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Aks.as#L619
 */
public final class TaxCollectorRestingMessage {
    private TaxCollectorRestingMessage() {
        // Messages factory
    }

    /**
     * The tax collector cannot be hired now
     */
    public static ServerMessage cannotHireNow() {
        return new ServerMessage("Impossible de poser le percepteur maintenant, il doit se reposer.");
    }

    /**
     * The remaining rest time
     *
     * @param minutes Remaining time, in minutes
     */
    public static ServerMessage remainingTime(long minutes) {
        return new ServerMessage("Vous ne pouvez pas poser de percepteur ici avant " + minutes + " minutes.");
    }
}
