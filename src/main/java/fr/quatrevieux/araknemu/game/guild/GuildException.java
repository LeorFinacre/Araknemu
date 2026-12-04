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

/**
 * Error raised when a guild action cannot be performed
 */
public final class GuildException extends RuntimeException {
    private final Reason reason;

    public GuildException(Reason reason) {
        super("Guild action failed: " + reason);
        this.reason = reason;
    }

    /**
     * The error reason
     */
    public Reason reason() {
        return reason;
    }

    public static enum Reason {
        ALREADY_IN_GUILD,
        INVALID_NAME,
        NAME_ALREADY_USED,
        EMBLEM_ALREADY_USED,
        NOT_A_MEMBER,
        NOT_ENOUGH_RIGHTS,
        BOSS_CANNOT_BE_KICKED,
        BOSS_CANNOT_LEAVE,
        NOT_ENOUGH_BOOST_POINTS,
        BOOST_LIMIT_REACHED,
        INVALID_SPELL,
        INVALID_VALUE,
        NOT_ENOUGH_MEMBERS,
        NOT_ENOUGH_KAMAS,
        TAX_COLLECTOR_LIMIT_REACHED,
        TAX_COLLECTOR_ALREADY_ON_MAP,
        TAX_COLLECTOR_NOT_ALLOWED_ON_MAP,
        TAX_COLLECTOR_BUSY,
        CANNOT_ATTACK_OWN_TAX_COLLECTOR,
        TAX_COLLECTOR_NOT_ATTACKED,
        TOO_MANY_DEFENDERS,
    }
}
