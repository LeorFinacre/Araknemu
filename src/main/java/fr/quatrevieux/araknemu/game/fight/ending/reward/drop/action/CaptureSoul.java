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
import fr.quatrevieux.araknemu.game.monster.soul.SoulStoneService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;

import java.util.function.Supplier;

/**
 * Replace the equipped soul stone by a full soul stone, which contains the captured monsters
 *
 * @see fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmSoulCaptureProvider
 */
public final class CaptureSoul implements DropRewardAction {
    private final Supplier<SoulStoneService> service;

    public CaptureSoul(Supplier<SoulStoneService> service) {
        this.service = service;
    }

    @Override
    public void apply(DropReward reward, Fighter fighter) {
        if (reward.capturedSoul().isEmpty()) {
            return;
        }

        fighter.apply(new FighterOperation() {
            @Override
            public void onPlayer(PlayerFighter fighter) {
                capture(reward, fighter.player());
            }
        });
    }

    private void capture(DropReward reward, GamePlayer player) {
        // The stone may have been removed since the end of the fight
        player.inventory().bySlot(WeaponSlot.SLOT_ID).ifPresent(stone -> {
            player.inventory().delete(stone.id());
            player.inventory().add(service.get().fill(reward.capturedSoul()));
            reward.setCapturedItem(SoulStoneService.FULL_SOUL_STONE);
        });
    }
}
