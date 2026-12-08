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

package fr.quatrevieux.araknemu.game.mount;

import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.data.world.entity.mount.MountTemplate;
import fr.quatrevieux.araknemu.game.item.effect.CharacteristicEffect;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.MutableCharacteristics;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

import java.util.ArrayList;
import java.util.List;

/**
 * A mount (i.e. a dragoturkey) of a player
 */
public final class GameMount {
    public static final int MAX_MATURITY = 1000;

    /**
     * The name displayed for a mount which is not named
     */
    public static final String DEFAULT_NAME = "SansNom";
    public static final int MAX_ENERGY = 1000;
    public static final int MIN_SERENITY = -10000;
    public static final int MAX_SERENITY = 10000;
    public static final int MAX_LOVE = 10000;
    public static final int MAX_STAMINA = 10000;
    public static final int MAX_TIREDNESS = 240;
    public static final int MAX_REPRODUCTIONS = 20;
    public static final int MAX_XP_PERCENT = 90;

    private final Mount entity;
    private final MountTemplate template;
    private final List<CharacteristicEffect> effects;
    private final double gestationRate;

    /**
     * @param entity The mount data
     * @param template The mount model
     * @param effects The characteristics given by the mount at level 100
     * @param gestationRate The gestation speed multiplier
     */
    public GameMount(Mount entity, MountTemplate template, List<CharacteristicEffect> effects, double gestationRate) {
        this.entity = entity;
        this.template = template;
        this.effects = effects;
        this.gestationRate = gestationRate;
    }

    public GameMount(Mount entity, MountTemplate template, List<CharacteristicEffect> effects) {
        this(entity, template, effects, 1.0);
    }

    /**
     * The display size of the mount, in percent
     * A young mount grows with its maturity : 50% at birth, 75% after a third of the maturity, and 100% after the half
     * A wild mount is always displayed at 100%
     */
    public int size() {
        if (entity.wild() || entity.maturity() * 2 > MAX_MATURITY) {
            return 100;
        }

        return entity.maturity() * 3 > MAX_MATURITY ? 75 : 50;
    }

    /**
     * Elapsed gestation time in hours, with the gestation rate
     * Returns 0 if the mount is not fecundated
     */
    public double gestationTime() {
        if (entity.fecundationDate() == 0) {
            return 0;
        }

        return (double) (System.currentTimeMillis() - entity.fecundationDate()) / 3_600_000 * gestationRate;
    }

    public int id() {
        return entity.id();
    }

    public Mount entity() {
        return entity;
    }

    public MountTemplate template() {
        return template;
    }

    /**
     * The name of the mount, or {@link GameMount#DEFAULT_NAME} if not named
     */
    public String name() {
        final String name = entity.name();

        return name.isEmpty() ? DEFAULT_NAME : name;
    }

    public @Positive int level() {
        return entity.level();
    }

    public @NonNegative long experience() {
        return entity.experience();
    }

    /**
     * Does the owner rides the mount ?
     */
    public boolean riding() {
        return entity.riding();
    }

    /**
     * Can the mount be ridden ?
     * Only a mature and not wild mount can be ridden
     */
    public boolean mountable() {
        return !entity.wild() && entity.maturity() >= MAX_MATURITY;
    }

    /**
     * The maximum weight of the mount inventory
     */
    public @NonNegative int pods() {
        return 100 + 5 * entity.level();
    }

    /**
     * Get the characteristics given by the mount, according to its level
     * The value of the effects at level 100 is multiplied by level / 100
     */
    public List<CharacteristicEffect> characteristics() {
        final List<CharacteristicEffect> list = new ArrayList<>();

        for (CharacteristicEffect effect : effects) {
            final int value = effect.value() * entity.level() / 100;

            if (value > 0) {
                list.add(new CharacteristicEffect(effect.effect(), value, effect.boost() < 0 ? -1 : 1, effect.characteristic()));
            }
        }

        return list;
    }

    /**
     * Apply the mount characteristics
     */
    public void apply(MutableCharacteristics characteristics) {
        for (CharacteristicEffect effect : characteristics()) {
            characteristics.add(effect.characteristic(), effect.boost());
        }
    }

    /**
     * Add experience to the mount, and compute the new level
     *
     * @return true if the mount level has changed
     */
    public boolean addExperience(@NonNegative long experience) {
        final int level = entity.level();

        entity.setExperience(entity.experience() + experience);
        entity.setLevel(MountExperience.level(entity.experience()));

        return level != entity.level();
    }
}
