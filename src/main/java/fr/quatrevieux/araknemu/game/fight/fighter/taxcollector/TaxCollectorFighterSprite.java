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

package fr.quatrevieux.araknemu.game.fight.fighter.taxcollector;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.game.fight.FighterSprite;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorSprite;

/**
 * Sprite of the tax collector fighter
 *
 * Format: [cell];[direction];0;[id];[firstName],[lastName];-6;6000^100;[level];[life];[AP];[MP];[resistances: neutral, earth, fire, water, air, AP dodge, MP dodge];[team]
 */
public final class TaxCollectorFighterSprite implements FighterSprite {
    private final Fighter fighter;
    private final GameTaxCollector taxCollector;

    public TaxCollectorFighterSprite(Fighter fighter, GameTaxCollector taxCollector) {
        this.fighter = fighter;
        this.taxCollector = taxCollector;
    }

    @Override
    public int id() {
        return fighter.id();
    }

    @Override
    public int cell() {
        return fighter.dead() || fighter.hidden() ? -1 : fighter.cell().id();
    }

    @Override
    public Direction orientation() {
        return fighter.orientation();
    }

    @Override
    public Type type() {
        return Type.COLLECTOR;
    }

    @Override
    public int gfxId() {
        return TaxCollectorSprite.GFX_ID;
    }

    @Override
    public String name() {
        return taxCollector.firstName() + "," + taxCollector.lastName();
    }

    @Override
    public String toString() {
        return
            cell() + ";" +
            fighter.orientation().ordinal() + ";" +
            "0;" + // Bonus
            id() + ";" +
            name() + ";" +
            type().id() + ";" +
            gfxId() + "^100;" +
            fighter.level() + ";" +
            fighter.life().current() + ";" +
            fighter.characteristics().get(Characteristic.ACTION_POINT) + ";" +
            fighter.characteristics().get(Characteristic.MOVEMENT_POINT) + ";" +
            fighter.characteristics().get(Characteristic.RESISTANCE_PERCENT_NEUTRAL) + ";" +
            fighter.characteristics().get(Characteristic.RESISTANCE_PERCENT_EARTH) + ";" +
            fighter.characteristics().get(Characteristic.RESISTANCE_PERCENT_FIRE) + ";" +
            fighter.characteristics().get(Characteristic.RESISTANCE_PERCENT_WATER) + ";" +
            fighter.characteristics().get(Characteristic.RESISTANCE_PERCENT_AIR) + ";" +
            fighter.characteristics().get(Characteristic.RESISTANCE_ACTION_POINT) + ";" +
            fighter.characteristics().get(Characteristic.RESISTANCE_MOVEMENT_POINT) + ";" +
            fighter.team().number()
        ;
    }

    @Override
    public FighterSprite withFighter(Fighter fighter) {
        return new TaxCollectorFighterSprite(fighter, taxCollector);
    }
}
