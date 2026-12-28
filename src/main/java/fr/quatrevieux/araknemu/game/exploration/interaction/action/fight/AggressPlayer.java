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

package fr.quatrevieux.araknemu.game.exploration.interaction.action.fight;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.Action;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionQueue;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.JoinFightError;
import fr.quatrevieux.araknemu.game.fight.builder.PvpBuilder;
import fr.quatrevieux.araknemu.game.player.alignment.AlignmentRules;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.out.game.action.GameActionResponse;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Aggress another player on the map
 *
 * The PvP mode of the aggressor is enabled, and the aggression of a neutral player,
 * or of a player without PvP mode, is sanctioned by one dishonor point
 */
public final class AggressPlayer implements Action {
    private final ExplorationPlayer player;
    private final int target;
    private final FightService fightService;

    public AggressPlayer(ExplorationPlayer player, int target, FightService fightService) {
        this.player = player;
        this.target = target;
        this.fightService = fightService;
    }

    @Override
    public void start(ActionQueue queue) {
        final ExplorationMap map = player.map();

        if (map == null || !map.has(target)) {
            return;
        }

        map.creature(target).apply(new Operation<Void>() {
            @Override
            public @Nullable Void onExplorationPlayer(ExplorationPlayer aggressed) {
                if (aggressed != player) {
                    aggress(map, aggressed);
                }

                return null;
            }
        });
    }

    @Override
    public ExplorationPlayer performer() {
        return player;
    }

    @Override
    public ActionType type() {
        return ActionType.AGGRESS;
    }

    @Override
    public Object[] arguments() {
        return new Object[] {target};
    }

    private void aggress(ExplorationMap map, ExplorationPlayer aggressed) {
        final JoinFightError error = check(map, aggressed);

        if (error != null) {
            player.send(new GameActionResponse("", ActionType.JOIN_FIGHT, player.id(), Character.toString(error.error())));
            return;
        }

        final PlayerAlignment alignment = player.player().properties().alignment();

        alignment.enablePvp();

        if (!aggressed.player().properties().alignment().pvpEnabled()) {
            alignment.addDishonor(1);
            player.send(Information.dishonorableFight(1));
        }

        map.send(new GameActionResponse(this));
        fightService.handler(PvpBuilder.class).start(builder -> builder
            .map(map)
            .aggressor(player.player())
            .target(aggressed.player())
        );
    }

    private @Nullable JoinFightError check(ExplorationMap map, ExplorationPlayer aggressed) {
        if (!AlignmentRules.canAttack(player.player().properties().alignment().side(), aggressed.player().properties().alignment().side())) {
            return JoinFightError.CANT_FIGHT;
        }

        if (!player.restrictions().canAssault()) {
            return JoinFightError.CANT_FIGHT_NO_RIGHTS;
        }

        if (!map.canLaunchFight()) {
            return JoinFightError.CANT_BECAUSE_MAP;
        }

        if (player.interactions().busy()) {
            return JoinFightError.CANT_YOU_R_BUSY;
        }

        if (aggressed.interactions().busy()) {
            return JoinFightError.CANT_YOU_OPPONENT_BUSY;
        }

        return null;
    }
}
