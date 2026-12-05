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

package fr.quatrevieux.araknemu.game.item.effect.use;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.item.effect.UseEffect;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;
import fr.quatrevieux.araknemu.game.player.energy.PlayerEnergy;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.checker.nullness.util.NullnessUtil;

import java.util.function.Supplier;

/**
 * Add energy points to the player
 * The player must be alive and must not have the maximum energy
 *
 * The service is lazy loaded to avoid circular dependencies
 */
public final class AddEnergyEffect implements UseEffectHandler {
    private final RandomUtil random = new RandomUtil();
    private final Supplier<EnergyService> service;

    public AddEnergyEffect(Supplier<EnergyService> service) {
        this.service = service;
    }

    @Override
    public void apply(UseEffect effect, ExplorationPlayer caster) {
        service.get().recover(caster.player(), Math.max(random.rand(effect.arguments()), 0));
    }

    @Override
    public void applyToTarget(UseEffect effect, ExplorationPlayer caster, @Nullable ExplorationPlayer target, @Nullable ExplorationMapCell cell) {
        apply(effect, NullnessUtil.castNonNull(target)); // target must be checked before using checkTarget()
    }

    @Override
    public boolean check(UseEffect effect, ExplorationPlayer caster) {
        final PlayerEnergy energy = caster.player().properties().energy();

        return energy.alive() && energy.current() < energy.max();
    }

    @Override
    public boolean checkTarget(UseEffect effect, ExplorationPlayer caster, @Nullable ExplorationPlayer target, @Nullable ExplorationMapCell cell) {
        return target != null && check(effect, target);
    }
}
