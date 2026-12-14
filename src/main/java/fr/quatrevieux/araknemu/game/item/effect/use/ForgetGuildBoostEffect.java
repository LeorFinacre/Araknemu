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

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildBoost;
import fr.quatrevieux.araknemu.game.item.effect.UseEffect;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Forget one level of a tax collector boost of the guild, and give back its boost points, like the "Potion d'oubli Percepteur"
 * The member must have the right to manage the boosts
 *
 * The boost id is the first parameter of the effect (or the third one) :
 * - 1 : pods
 * - 2 : number of tax collectors
 * - 3 : prospecting
 * - 4 : wisdom
 * - other : the tax collector spell id
 */
public final class ForgetGuildBoostEffect implements UseEffectHandler {
    @Override
    public void apply(UseEffect effect, ExplorationPlayer caster) {
        final GameGuildMember member = caster.player().guildMember();

        if (member == null) {
            return;
        }

        final GameGuild guild = member.guild();
        final int boostId = boostId(effect);
        final GuildBoost boost = characteristic(boostId);

        if (boost != null) {
            guild.forget(member, boost);
        } else {
            guild.forgetSpell(member, boostId);
        }
    }

    @Override
    public boolean check(UseEffect effect, ExplorationPlayer caster) {
        final GameGuildMember member = caster.player().guildMember();

        if (member == null || !canForget(member, boostId(effect))) {
            caster.send(Error.cantDoOnCurrentState());

            return false;
        }

        return true;
    }

    @Override
    public boolean checkTarget(UseEffect effect, ExplorationPlayer caster, @Nullable ExplorationPlayer target, @Nullable ExplorationMapCell cell) {
        return false;
    }

    private static boolean canForget(GameGuildMember member, int boostId) {
        final GuildBoost boost = characteristic(boostId);

        if (boost != null) {
            return member.guild().canForget(member, boost);
        }

        return member.guild().canForgetSpell(member, boostId);
    }

    private static int boostId(UseEffect effect) {
        final int[] arguments = effect.arguments();

        return arguments[0] != 0 ? arguments[0] : arguments[2];
    }

    /**
     * Get the tax collector characteristic of the boost id, or null if it's a spell
     */
    private static @Nullable GuildBoost characteristic(int boostId) {
        switch (boostId) {
            case 1:
                return GuildBoost.PODS;
            case 2:
                return GuildBoost.TAX_COLLECTORS;
            case 3:
                return GuildBoost.PROSPECTING;
            case 4:
                return GuildBoost.WISDOM;
            default:
                return null;
        }
    }
}
