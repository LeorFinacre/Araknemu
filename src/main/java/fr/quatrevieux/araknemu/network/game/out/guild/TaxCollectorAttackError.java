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

import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.network.game.out.chat.ServerMessage;

/**
 * Error messages sent when a tax collector cannot be attacked or defended
 * The 1.29 client has no lang message for these cases, so a server message is used
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Infos.as#L96
 */
public final class TaxCollectorAttackError {
    private TaxCollectorAttackError() {
        // Messages factory
    }

    /**
     * Get the message related to the error
     *
     * @param reason The error reason
     */
    public static ServerMessage fromReason(GuildException.Reason reason) {
        switch (reason) {
            case CANNOT_ATTACK_OWN_TAX_COLLECTOR:
                return new ServerMessage("Vous ne pouvez pas attaquer un percepteur de votre guilde.");

            case TAX_COLLECTOR_NOT_ATTACKED:
                return new ServerMessage("Ce percepteur ne peut plus être défendu.");

            case TOO_MANY_DEFENDERS:
                return new ServerMessage("Il y a déjà trop de défenseurs pour ce percepteur.");

            case NOT_A_MEMBER:
                return new ServerMessage("Ce percepteur n'appartient pas à votre guilde.");

            default:
                return new ServerMessage("Ce percepteur est déjà occupé.");
        }
    }
}
