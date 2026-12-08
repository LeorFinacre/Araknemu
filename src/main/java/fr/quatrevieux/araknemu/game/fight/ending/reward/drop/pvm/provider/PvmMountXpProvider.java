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

import fr.quatrevieux.araknemu.game.fight.castable.effect.buff.FightBuff;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Give a part of the player experience to its ridden mount
 * The player loses the given percent of its experience, and the mount wins a part of it, according to the level difference
 * The spell "Apprivoisement de monture" gives a bonus to the mount experience, if its buff is still active at the end of the fight
 */
public final class PvmMountXpProvider implements DropRewardProvider {
    /**
     * Effect "Bonus à l'xp de la dragodinde : #1%"
     */
    public static final int MOUNT_XP_BONUS_EFFECT = 751;

    @Override
    public DropRewardProvider.Scope initialize(EndFightResults results) {
        return reward -> reward.fighter().apply(new FighterOperation() {
            @Override
            public void onPlayer(PlayerFighter fighter) {
                final GameMount mount = fighter.player().mount();

                if (mount == null || !mount.riding() || mount.entity().xpPercent() == 0 || reward.xp() == 0) {
                    return;
                }

                apply(reward, fighter.level(), mount, bonus(fighter));
            }
        });
    }

    private void apply(DropReward reward, int playerLevel, GameMount mount, int bonus) {
        final double xp = reward.xp();
        final double taken = xp * mount.entity().xpPercent() / 100.0;
        final double mountXp = taken * coefficient(Math.abs(playerLevel - mount.level())) * (100 + bonus) / 100.0;

        reward.setXp(nonNegative((long) (xp - taken)));
        reward.setMountXp(nonNegative(Math.round(mountXp)));
    }

    /**
     * Get the mount experience bonus, in percent, given by the active buffs of the fighter
     */
    private static int bonus(PlayerFighter fighter) {
        int bonus = 0;

        for (FightBuff buff : fighter.buffs()) {
            if (buff.effect().effect() == MOUNT_XP_BONUS_EFFECT) {
                bonus += buff.effect().min();
            }
        }

        return bonus;
    }

    /**
     * The part of the taken experience given to the mount, according to the level difference
     */
    private static double coefficient(int diff) {
        if (diff < 10) {
            return 0.1;
        }

        if (diff < 20) {
            return 0.08;
        }

        if (diff < 30) {
            return 0.06;
        }

        if (diff < 40) {
            return 0.04;
        }

        if (diff < 50) {
            return 0.03;
        }

        if (diff < 60) {
            return 0.02;
        }

        if (diff < 70) {
            return 0.015;
        }

        return 0.01;
    }

    private static @NonNegative long nonNegative(long value) {
        return Math.max(value, 0);
    }
}
