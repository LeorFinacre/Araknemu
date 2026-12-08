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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action;

import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.player.pet.PetService;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * The equipped soul eater pet of the winner eats the souls of the monsters of the other teams
 */
public final class PetEatSouls implements DropRewardAction, FighterOperation {
    private final Supplier<PetService> service;

    public PetEatSouls(Supplier<PetService> service) {
        this.service = service;
    }

    @Override
    public void apply(DropReward reward, Fighter fighter) {
        fighter.apply(this);
    }

    @Override
    public void onPlayer(PlayerFighter fighter) {
        final List<Integer> monsters = fighter.fight().fighters().stream()
            .filter(other -> other.team() != fighter.team())
            .filter(MonsterFighter.class::isInstance)
            .map(other -> ((MonsterFighter) other).monster().id())
            .collect(Collectors.toList())
        ;

        service.get().eatSouls(fighter.player(), monsters);
    }
}
