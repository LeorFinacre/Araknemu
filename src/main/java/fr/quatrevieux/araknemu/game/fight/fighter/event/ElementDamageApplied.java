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

package fr.quatrevieux.araknemu.game.fight.fighter.event;

import fr.quatrevieux.araknemu.game.fight.castable.effect.Element;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;

/**
 * Damage of an element has been applied on a fighter by a spell or a weapon effect (including traps and glyphs)
 * Damage over time (i.e. poisons), push damage and reflected damage do not dispatch this event
 *
 * This event is dispatched after the damage is applied, so the target may be dead
 */
public final class ElementDamageApplied {
    private final Fighter target;
    private final Fighter caster;
    private final Element element;
    private final int value;
    private final boolean trap;

    public ElementDamageApplied(Fighter target, Fighter caster, Element element, int value, boolean trap) {
        this.target = target;
        this.caster = caster;
        this.element = element;
        this.value = value;
        this.trap = trap;
    }

    /**
     * The fighter which has received the damage
     */
    public Fighter target() {
        return target;
    }

    /**
     * The fighter which has caused the damage
     */
    public Fighter caster() {
        return caster;
    }

    /**
     * The element of the damage
     */
    public Element element() {
        return element;
    }

    /**
     * The life change of the target
     * Negative for damage, positive if the damage has been transformed to heal
     */
    public int value() {
        return value;
    }

    /**
     * Is the damage caused by a trap ?
     */
    public boolean trap() {
        return trap;
    }
}
