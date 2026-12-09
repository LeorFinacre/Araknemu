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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.game.fight.castable.effect.buff.FightBuff;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Capture the souls of the defeated monster group into a soul stone
 *
 * The group can be captured once, by a winner which :
 * - is under the soul capture state (given by the spell "Capture d'âmes") at the end of the fight
 * - has equipped a soul stone, with a power greater or equal to the level of the strongest monster of the group
 *
 * The capture chance is given by the stone effect, increased by the bonus of the spell (effect 750).
 * The invoked monsters are not captured, and a group released from a soul stone into an arena cannot be captured again.
 */
public final class PvmSoulCaptureProvider implements DropRewardProvider {
    /**
     * The soul capture state, given by the spell 413
     */
    public static final int CAPTURE_STATE = 2;

    /**
     * Bonus to the capture chance, given by the spell 413
     */
    public static final int CAPTURE_BONUS_EFFECT = 750;

    private final RandomUtil random;

    public PvmSoulCaptureProvider() {
        this(new RandomUtil());
    }

    public PvmSoulCaptureProvider(RandomUtil random) {
        this.random = random;
    }

    @Override
    public DropRewardProvider.Scope initialize(EndFightResults results) {
        final @Nullable MonsterGroup group = results.fight().attachment(MonsterGroup.class);

        if (group != null && !group.capturable()) {
            return DropRewardProvider.Scope.NOOP;
        }

        final List<Monster> monsters = new ArrayList<>();

        results.applyToLoosers(new FighterOperation() {
            @Override
            public void onMonster(MonsterFighter fighter) {
                if (fighter.invoker() == null) {
                    monsters.add(fighter.monster());
                }
            }
        });

        if (monsters.isEmpty()) {
            return DropRewardProvider.Scope.NOOP;
        }

        final int maxLevel = monsters.stream().mapToInt(Monster::level).max().orElse(0);
        final boolean[] captured = {false};

        return reward -> reward.fighter().apply(new FighterOperation() {
            @Override
            public void onPlayer(PlayerFighter fighter) {
                if (!captured[0] && capture(fighter, maxLevel)) {
                    captured[0] = true;
                    reward.setCapturedSoul(monsters);
                }
            }
        });
    }

    /**
     * Try to capture the group
     *
     * @param fighter The winner
     * @param maxLevel The level of the strongest monster of the group
     *
     * @return true on success
     */
    private boolean capture(PlayerFighter fighter, int maxLevel) {
        if (!fighter.states().has(CAPTURE_STATE)) {
            return false;
        }

        final Optional<SpecialEffect> stone = stone(fighter);

        if (!stone.isPresent() || stone.get().arguments()[2] < maxLevel) {
            return false;
        }

        final int chance = Math.min(stone.get().arguments()[0] + bonus(fighter), 100);

        return chance > 0 && random.rand(1, 100) <= chance;
    }

    /**
     * Get the capture effect of the soul stone equipped by the fighter
     * The arguments of the effect are the capture chance in percent, and the power (the max level of the monsters) as third argument
     */
    private static Optional<SpecialEffect> stone(PlayerFighter fighter) {
        return fighter.player().inventory().bySlot(WeaponSlot.SLOT_ID)
            .map(InventoryEntry::item)
            .flatMap(item -> item.specials().stream().filter(effect -> effect.effect() == Effect.MONSTER_CAPTURE).findFirst())
        ;
    }

    /**
     * Get the capture chance bonus, in percent, given by the active buffs of the fighter
     */
    private static int bonus(PlayerFighter fighter) {
        int bonus = 0;

        for (FightBuff buff : fighter.buffs()) {
            if (buff.effect().effect() == CAPTURE_BONUS_EFFECT) {
                bonus += buff.effect().min();
            }
        }

        return bonus;
    }
}
