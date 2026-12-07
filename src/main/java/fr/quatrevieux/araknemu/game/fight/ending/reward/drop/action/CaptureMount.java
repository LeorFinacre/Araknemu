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
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.mount.MountEquipped;
import fr.quatrevieux.araknemu.network.game.out.mount.MountXpPercent;

import java.util.NoSuchElementException;
import java.util.function.Supplier;

/**
 * Equip the captured wild mount on the player, and consume the capture net
 * The certificate of the mount is only displayed on the fight rewards
 */
public final class CaptureMount implements DropRewardAction {
    private final Supplier<MountService> service;

    public CaptureMount(Supplier<MountService> service) {
        this.service = service;
    }

    @Override
    public void apply(DropReward reward, Fighter fighter) {
        if (reward.capturedMount() < 0) {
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
        final MountService service = this.service.get();
        final GameMount mount;

        try {
            mount = service.create(player, reward.capturedMount(), true);
        } catch (NoSuchElementException e) {
            return; // The mount model is not configured
        }

        if (!service.equip(player, mount)) {
            service.delete(mount);
            return;
        }

        player.inventory().bySlot(WeaponSlot.SLOT_ID).ifPresent(entry -> player.inventory().delete(entry.id()));
        reward.setCapturedCertificate(service.template(mount.entity().modelId()).certificateId());

        player.send(new MountEquipped(mount));
        player.send(new MountXpPercent(mount.entity().xpPercent()));
    }
}
