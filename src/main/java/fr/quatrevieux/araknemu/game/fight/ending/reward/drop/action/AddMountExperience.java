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
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.network.game.out.mount.MountEquipped;

import java.util.function.Supplier;

/**
 * Give the won experience to the mount of the player
 */
public final class AddMountExperience implements DropRewardAction {
    private final Supplier<MountService> service;

    public AddMountExperience(Supplier<MountService> service) {
        this.service = service;
    }

    @Override
    public void apply(DropReward reward, Fighter fighter) {
        if (reward.mountXp() == 0) {
            return;
        }

        fighter.apply(new FighterOperation() {
            @Override
            public void onPlayer(PlayerFighter fighter) {
                final GameMount mount = fighter.player().mount();

                if (mount != null) {
                    service.get().addExperience(mount, reward.mountXp());
                    fighter.player().send(new MountEquipped(mount));
                }
            }
        });
    }
}
