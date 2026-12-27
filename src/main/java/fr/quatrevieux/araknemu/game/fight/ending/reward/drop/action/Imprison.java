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

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.conquest.prison.PrisonService;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Send the loser into the prison of the enemy city, or to its save position when it's not imprisoned
 *
 * @see PrisonService
 * @see ReturnToSavePosition
 */
public final class Imprison implements DropRewardAction, FighterOperation {
    private final Supplier<PrisonService> service;
    private final BiFunction<PrisonService, PlayerFighter, @Nullable Alignment> prison;

    /**
     * @param service The prison service
     * @param prison Get the prison alignment of the fighter, or null if it's not imprisoned
     *     Use {@link PrisonService#prismFightPrison(PlayerFighter)} or {@link PrisonService#aggressionPrison(PlayerFighter)}
     */
    public Imprison(Supplier<PrisonService> service, BiFunction<PrisonService, PlayerFighter, @Nullable Alignment> prison) {
        this.service = service;
        this.prison = prison;
    }

    @Override
    public void apply(DropReward reward, Fighter fighter) {
        fighter.apply(this);
    }

    @Override
    public void onPlayer(PlayerFighter fighter) {
        // A dead player (tomb) stays on the fight place
        if (!fighter.player().properties().energy().alive()) {
            return;
        }

        final PrisonService service = this.service.get();
        final Alignment alignment = prison.apply(service, fighter);

        if (alignment != null && service.imprison(fighter.player(), alignment)) {
            return;
        }

        fighter.player().setPosition(fighter.player().savedPosition());
    }
}
