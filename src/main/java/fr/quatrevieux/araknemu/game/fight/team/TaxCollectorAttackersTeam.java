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

package fr.quatrevieux.araknemu.game.fight.team;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.JoinFightError;
import fr.quatrevieux.araknemu.game.fight.exception.JoinFightException;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.SendPacket;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.map.FightCell;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Team of the players who attack a tax collector
 * Works like a simple team, but members of the tax collector guild cannot join it
 */
public final class TaxCollectorAttackersTeam implements FightTeam {
    private final PlayerFighter leader;
    private final List<Fighter> fighters;
    private final List<FightCell> startPlaces;
    private final int number;
    private final GameGuild defendingGuild;

    private final ConfigurableTeamOptions options;

    /**
     * @param fight The fight
     * @param leader The player who has started the attack
     * @param startPlaces Available start cells of the team
     * @param number The team number
     * @param defendingGuild The guild of the attacked tax collector
     */
    @SuppressWarnings({"argument", "assignment"})
    public TaxCollectorAttackersTeam(Fight fight, PlayerFighter leader, List<FightCell> startPlaces, int number, GameGuild defendingGuild) {
        this.leader = leader;
        this.fighters = new ArrayList<>();
        this.fighters.add(leader);
        this.startPlaces = startPlaces;
        this.number = number;
        this.defendingGuild = defendingGuild;
        this.options = new ConfigurableTeamOptions(this, fight);

        leader.setTeam(this);
    }

    @Override
    public Fighter leader() {
        return leader;
    }

    @Override
    public int id() {
        return leader.id();
    }

    @Override
    public int cell() {
        return leader.player().position().cell();
    }

    @Override
    public int type() {
        return 0;
    }

    @Override
    public Alignment alignment() {
        return Alignment.NONE;
    }

    @Override
    public int number() {
        return number;
    }

    @Override
    public List<FightCell> startPlaces() {
        return startPlaces;
    }

    @Override
    public Collection<Fighter> fighters() {
        return Collections.unmodifiableCollection(fighters);
    }

    @Override
    public void send(Object packet) {
        fighters.forEach(fighter -> fighter.apply(new SendPacket(packet)));
    }

    @Override
    public boolean alive() {
        return fighters.stream().anyMatch(fighter -> !fighter.dead());
    }

    @Override
    public ConfigurableTeamOptions options() {
        return options;
    }

    @Override
    public void join(Fighter fighter) throws JoinFightException {
        if (!options.allowJoinTeam()) {
            throw new JoinFightException(JoinFightError.TEAM_CLOSED);
        }

        fighter.apply(new FighterOperation() {
            @Override
            public void onPlayer(PlayerFighter fighter) {
                if (isDefendingGuildMember(fighter)) {
                    throw new JoinFightException(JoinFightError.CANT_DO_BECAUSE_GUILD);
                }

                if (fighters.size() >= startPlaces.size()) {
                    throw new JoinFightException(JoinFightError.TEAM_FULL);
                }

                fighter.setTeam(TaxCollectorAttackersTeam.this);
                fighters.add(fighter);
            }

            @Override
            public void onGenericFighter(Fighter fighter) {
                throw new JoinFightException(JoinFightError.TEAM_CLOSED);
            }
        });
    }

    @Override
    public void kick(Fighter fighter) {
        fighters.remove(fighter);
    }

    private boolean isDefendingGuildMember(PlayerFighter fighter) {
        final GameGuildMember member = fighter.player().guildMember();

        return member != null && member.guild() == defendingGuild;
    }
}
