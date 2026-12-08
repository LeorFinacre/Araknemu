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

package fr.quatrevieux.araknemu.game.handler.fight.option;

import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.team.ConfigurableTeamOptions;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.fight.option.PartyOnlyRequest;

/**
 * Toggle the party only option of the team
 * Only the team leader, in a party, can change this option, and only during placement
 *
 * @see ConfigurableTeamOptions#partyOnly()
 */
public final class TogglePartyOnly extends AbstractToggleTeamOption<PartyOnlyRequest> {
    private final PartyService partyService;

    public TogglePartyOnly(PartyService partyService) {
        this.partyService = partyService;
    }

    @Override
    public Class<PartyOnlyRequest> packet() {
        return PartyOnlyRequest.class;
    }

    @Override
    protected boolean check(GameSession session, PlayerFighter fighter) {
        return !fighter.fight().active() && partyService.inParty(fighter.player());
    }

    @Override
    protected void toggleOption(ConfigurableTeamOptions options) {
        options.togglePartyOnly();
    }
}
