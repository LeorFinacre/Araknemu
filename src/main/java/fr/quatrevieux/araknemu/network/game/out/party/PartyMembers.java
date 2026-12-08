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

import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerData;
import fr.quatrevieux.araknemu.game.player.sprite.SpriteInfo;

import java.util.Collection;
import java.util.Collections;
import java.util.StringJoiner;

/**
 * Add or remove members of the party panel
 *
 * Member format: [id];[name];[gfx id];[color1];[color2];[color3];[accessories];[life],[max life];[level];[initiative];[prospection];[alignment]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Party.as#L170
 */
public final class PartyMembers {
    private final String data;

    private PartyMembers(String data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "PM" + data;
    }

    /**
     * Add the given members to the party panel
     */
    public static PartyMembers add(Collection<GamePlayer> members) {
        final StringJoiner joiner = new StringJoiner("|", "+", "");

        for (GamePlayer member : members) {
            joiner.add(format(member));
        }

        return new PartyMembers(joiner.toString());
    }

    /**
     * Add the given member to the party panel
     */
    public static PartyMembers add(GamePlayer member) {
        return add(Collections.singleton(member));
    }

    /**
     * Update the information of a member on the party panel
     */
    public static PartyMembers update(GamePlayer member) {
        return new PartyMembers("~" + format(member));
    }

    /**
     * Remove a member from the party panel
     *
     * @param memberId The removed member id
     */
    public static PartyMembers remove(int memberId) {
        return new PartyMembers("-" + memberId);
    }

    private static String format(GamePlayer member) {
        final SpriteInfo sprite = member.spriteInfo();
        final PlayerData properties = member.properties();

        return member.id() + ";"
            + member.name() + ";"
            + sprite.gfxId() + ";"
            + sprite.colors().color1() + ";"
            + sprite.colors().color2() + ";"
            + sprite.colors().color3() + ";"
            + sprite.accessories() + ";"
            + properties.life().current() + "," + properties.life().max() + ";"
            + properties.experience().level() + ";"
            + properties.characteristics().initiative() + ";"
            + properties.characteristics().discernment() + ";"
            // The alignment is not displayed by the client : always neutral
            + "0"
        ;
    }
}
