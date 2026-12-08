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

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.game.fight.FighterSprite;
import fr.quatrevieux.araknemu.game.fight.castable.Castable;
import fr.quatrevieux.araknemu.game.fight.fighter.AbstractPlayableFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.BaseFighterLife;
import fr.quatrevieux.araknemu.game.fight.fighter.BaseFighterSpellList;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterCharacteristics;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterLife;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterSpellList;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.spell.SpellList;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.DefaultCharacteristics;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.MutableCharacteristics;
import org.checkerframework.checker.index.qual.Positive;

import java.util.Optional;

/**
 * Fighter for an attacked tax collector
 *
 * The characteristics depend on the guild level:
 * - 100 life points per level
 * - 6 action points and 5 movement points
 * - 1 fixed damage per level
 * - 1% of resistance per level on all elements, up to 50%
 * - 1 point of action and movement points dodge per level
 *
 * The spells are the guild spells, with the level bought by the guild
 */
public final class TaxCollectorFighter extends AbstractPlayableFighter {
    public static final int LIFE_PER_LEVEL = 100;
    public static final int ACTION_POINTS = 6;
    public static final int MOVEMENT_POINTS = 5;
    public static final int MAX_RESISTANCE = 50;

    private final int id;
    private final GameTaxCollector taxCollector;
    private final FightTeam team;

    private final BaseFighterLife life;
    private final TaxCollectorFighterCharacteristics characteristics;
    private final TaxCollectorFighterSprite sprite;
    private final FighterSpellList spells;

    @SuppressWarnings({"assignment", "argument"})
    public TaxCollectorFighter(int id, GameTaxCollector taxCollector, FightTeam team, SpellList spells) {
        this.id = id;
        this.taxCollector = taxCollector;
        this.team = team;

        this.life = new BaseFighterLife(this, LIFE_PER_LEVEL * taxCollector.guild().level());
        this.characteristics = new TaxCollectorFighterCharacteristics(this, baseCharacteristics(taxCollector.guild().level()));
        this.sprite = new TaxCollectorFighterSprite(this, taxCollector);
        this.spells = new BaseFighterSpellList(spells);
    }

    @Override
    public int id() {
        return id;
    }

    @Override
    public FighterSprite sprite() {
        return sprite;
    }

    @Override
    public FighterLife life() {
        return life;
    }

    @Override
    public FighterCharacteristics characteristics() {
        return characteristics;
    }

    @Override
    public FighterSpellList spells() {
        return spells;
    }

    @Override
    public Optional<Castable> closeCombat() {
        return Optional.empty();
    }

    @Override
    public @Positive int level() {
        return taxCollector.guild().level();
    }

    @Override
    public FightTeam team() {
        return team;
    }

    /**
     * The tax collector is never ready: the fight starts only at the end of the preparation,
     * to let the defenders join the fight
     */
    @Override
    public boolean ready() {
        return false;
    }

    @Override
    public <O extends FighterOperation> O apply(O operation) {
        operation.onTaxCollector(this);

        return operation;
    }

    @Override
    public boolean invoked() {
        return false;
    }

    /**
     * Get the attacked tax collector
     */
    public GameTaxCollector taxCollector() {
        return taxCollector;
    }

    private static MutableCharacteristics baseCharacteristics(@Positive int level) {
        final MutableCharacteristics characteristics = new DefaultCharacteristics();
        final int resistance = Math.min(level, MAX_RESISTANCE);

        characteristics.set(Characteristic.ACTION_POINT, ACTION_POINTS);
        characteristics.set(Characteristic.MOVEMENT_POINT, MOVEMENT_POINTS);
        characteristics.set(Characteristic.FIXED_DAMAGE, level);
        characteristics.set(Characteristic.RESISTANCE_ACTION_POINT, level);
        characteristics.set(Characteristic.RESISTANCE_MOVEMENT_POINT, level);
        characteristics.set(Characteristic.RESISTANCE_PERCENT_NEUTRAL, resistance);
        characteristics.set(Characteristic.RESISTANCE_PERCENT_EARTH, resistance);
        characteristics.set(Characteristic.RESISTANCE_PERCENT_FIRE, resistance);
        characteristics.set(Characteristic.RESISTANCE_PERCENT_WATER, resistance);
        characteristics.set(Characteristic.RESISTANCE_PERCENT_AIR, resistance);

        return characteristics;
    }
}
