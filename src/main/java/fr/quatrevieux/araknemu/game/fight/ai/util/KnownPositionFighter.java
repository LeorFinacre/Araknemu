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

package fr.quatrevieux.araknemu.game.fight.ai.util;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.game.fight.castable.effect.buff.Buff;
import fr.quatrevieux.araknemu.game.fight.castable.effect.buff.Buffs;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterCharacteristics;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterData;
import fr.quatrevieux.araknemu.game.fight.fighter.States;
import fr.quatrevieux.araknemu.game.fight.map.BattlefieldCell;
import fr.quatrevieux.araknemu.game.fight.team.Team;
import fr.quatrevieux.araknemu.game.world.creature.Life;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A hidden fighter, as perceived by the AI : located on its last known cell instead of its actual cell
 *
 * @see FighterData#knownCell()
 * @see FightersHelper#perceived(FighterData)
 */
public final class KnownPositionFighter implements FighterData {
    private final FighterData fighter;

    public KnownPositionFighter(FighterData fighter) {
        this.fighter = fighter;
    }

    /**
     * The real fighter
     */
    public FighterData fighter() {
        return fighter;
    }

    @Override
    public int id() {
        return fighter.id();
    }

    @Override
    public BattlefieldCell cell() {
        return fighter.knownCell();
    }

    @Override
    public BattlefieldCell knownCell() {
        return fighter.knownCell();
    }

    @Override
    public Sprite sprite() {
        return fighter.sprite();
    }

    @Override
    public Direction orientation() {
        return fighter.orientation();
    }

    @Override
    public Life life() {
        return fighter.life();
    }

    @Override
    public Buffs<? extends Buff> buffs() {
        return fighter.buffs();
    }

    @Override
    public States states() {
        return fighter.states();
    }

    @Override
    public @Positive int level() {
        return fighter.level();
    }

    @Override
    public FighterCharacteristics characteristics() {
        return fighter.characteristics();
    }

    @Override
    public Team<? extends FighterData> team() {
        return fighter.team();
    }

    @Override
    public boolean dead() {
        return fighter.dead();
    }

    @Override
    public boolean hidden() {
        return fighter.hidden();
    }

    @Override
    public @Nullable FighterData invoker() {
        return fighter.invoker();
    }

    @Override
    public boolean invoked() {
        return fighter.invoked();
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof FighterData)) {
            return false;
        }

        return id() == ((FighterData) o).id();
    }

    @Override
    public int hashCode() {
        return fighter.hashCode();
    }
}
