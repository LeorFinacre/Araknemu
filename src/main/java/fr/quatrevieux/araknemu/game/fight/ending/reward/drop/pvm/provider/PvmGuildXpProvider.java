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

import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Give a part of the player experience to its guild
 * Must be registered after {@link PvmXpProvider}, because it takes the experience computed by this provider
 *
 * The player loses the configured percent of its experience.
 * The guild receives at most 10% of the taken experience, reduced by the level difference between the player and the guild:
 * - difference lower than 10 : 100%
 * - difference between 10 and 30 : 100% - 20% per ten levels
 * - difference between 31 and 69 : 100% - 10% per ten levels, plus 30%
 * - difference of 70 or more : 10%
 */
public final class PvmGuildXpProvider implements DropRewardProvider {
    @Override
    public DropRewardProvider.Scope initialize(EndFightResults results) {
        return reward -> reward.fighter().apply(new FighterOperation() {
            @Override
            public void onPlayer(PlayerFighter fighter) {
                final GameGuildMember member = fighter.player().guildMember();

                if (member == null || member.experiencePercent() == 0 || reward.xp() == 0) {
                    return;
                }

                apply(reward, fighter.level(), member);
            }
        });
    }

    private void apply(DropReward reward, int playerLevel, GameGuildMember member) {
        final double xp = reward.xp();
        final double percent = member.experiencePercent() / 100.0;
        final double taken = xp * percent;

        reward.setXp(nonNegative((long) (xp - taken)));
        reward.setGuildXp(nonNegative(Math.round(guildPart(taken * 0.10, Math.abs(playerLevel - member.guild().level())))));
    }

    /**
     * Compute the experience given to the guild according to the level difference
     *
     * @param max The maximum experience given to the guild
     * @param diff The level difference between the player and the guild
     */
    private static double guildPart(double max, int diff) {
        if (diff >= 70) {
            return max * 0.10;
        }

        if (diff >= 31) {
            return max - max * 0.10 * Math.floor((diff + 30) / 10.0);
        }

        if (diff >= 10) {
            return max - max * 0.20 * Math.floor(diff / 10.0);
        }

        return max;
    }

    private static @NonNegative long nonNegative(long value) {
        return Math.max(value, 0);
    }
}
