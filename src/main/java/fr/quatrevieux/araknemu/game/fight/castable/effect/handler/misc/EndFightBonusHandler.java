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

package fr.quatrevieux.araknemu.game.fight.castable.effect.handler.misc;

import fr.quatrevieux.araknemu.game.fight.castable.BaseCastScope;
import fr.quatrevieux.araknemu.game.fight.castable.Castable;
import fr.quatrevieux.araknemu.game.fight.castable.FightCastScope;
import fr.quatrevieux.araknemu.game.fight.castable.effect.EffectValue;
import fr.quatrevieux.araknemu.game.fight.castable.effect.buff.BuffEffect;
import fr.quatrevieux.araknemu.game.fight.castable.effect.buff.BuffHook;
import fr.quatrevieux.araknemu.game.fight.castable.effect.buff.FightBuff;
import fr.quatrevieux.araknemu.game.fight.castable.effect.handler.EffectHandler;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.map.FightCell;
import fr.quatrevieux.araknemu.game.spell.effect.SpellEffect;

/**
 * Bonus applied at the end of the fight, like the bonus to the experience won by the mount (effect 751)
 * or the bonus to the soul capture chance (effect 750)
 * The bonus is only a buff : it is applied if the buff is still active at the end of the fight
 *
 * @see fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmMountXpProvider
 * @see fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmSoulCaptureProvider
 */
public final class EndFightBonusHandler implements EffectHandler, BuffHook {
    @Override
    public void handle(FightCastScope cast, BaseCastScope<Fighter, FightCell>.EffectScope effect) {
        // Without duration, the bonus cannot be active at the end of the fight
    }

    @Override
    public void buff(FightCastScope cast, BaseCastScope<Fighter, FightCell>.EffectScope effect) {
        final SpellEffect spellEffect = effect.effect();
        final Castable action = cast.action();
        final Fighter caster = cast.caster();

        EffectValue.forEachTargets(spellEffect, caster, cast.targets(), (target, effectValue) -> {
            target.buffs().add(new FightBuff(
                BuffEffect.fixed(spellEffect, effectValue.value()),
                action,
                caster,
                target,
                this
            ));
        });
    }
}
