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

package fr.quatrevieux.araknemu.game.mountpark;

import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * The types of breeding items, and their effect on the mounts which touch them
 *
 * The gain is computed from the maximum durability of the item, and multiplied by the tiredness bonus.
 * Except for the feeding troughs, each contact adds one point of tiredness.
 */
public enum BreedingItemType {
    /**
     * Decrease the serenity
     */
    SLAPPER(range(7755, 7774), new int[] {7625, 7626, 7627, 7629}) {
        @Override
        protected void apply(Mount mount, int gain) {
            mount.setSerenity(Math.max(mount.serenity() - gain, GameMount.MIN_SERENITY));
        }
    },

    /**
     * Increase the stamina if the serenity is negative
     */
    LIGHTNING_THROWER(range(7775, 7798), new int[0]) {
        @Override
        protected void apply(Mount mount, int gain) {
            if (mount.serenity() < 0) {
                mount.setStamina(Asserter.castNonNegative(Math.min(mount.stamina() + gain, GameMount.MAX_STAMINA)));
            }
        }
    },

    /**
     * Increase the energy and decrease the tiredness
     */
    FEEDING_TROUGH(range(7606, 7621), range(7683, 7690)) {
        @Override
        public void touch(Mount mount, int resistance) {
            mount.setTiredness(Asserter.castNonNegative(Math.max(mount.tiredness() - 20, 0)));
            mount.setEnergy(Asserter.castNonNegative(Math.min(mount.energy() + (int) (resistance / 500 * tirednessBonus(mount)), GameMount.MAX_ENERGY)));
        }

        @Override
        protected void apply(Mount mount, int gain) {
            // Handled by touch()
        }
    },

    /**
     * Increase the love if the serenity is positive
     */
    DRAGOBUTT(range(7634, 7637), range(7691, 7700)) {
        @Override
        protected void apply(Mount mount, int gain) {
            if (mount.serenity() > 0) {
                mount.setLove(Asserter.castNonNegative(Math.min(mount.love() + gain, GameMount.MAX_LOVE)));
            }
        }
    },

    /**
     * Increase the serenity
     */
    CARESSER(range(7622, 7624), concat(new int[] {7628}, range(7733, 7746))) {
        @Override
        protected void apply(Mount mount, int gain) {
            mount.setSerenity(Math.min(mount.serenity() + gain, GameMount.MAX_SERENITY));
        }
    },

    /**
     * Increase the maturity if the serenity is between -2000 and 2000
     */
    DRINKING_TROUGH(range(7590, 7605), concat(range(7673, 7679), new int[] {7682})) {
        @Override
        protected void apply(Mount mount, int gain) {
            if (mount.serenity() >= -2000 && mount.serenity() <= 2000) {
                mount.setMaturity(Asserter.castNonNegative(Math.min(mount.maturity() + gain, GameMount.MAX_MATURITY)));
            }
        }
    },
    ;

    /**
     * The "classic" items do not lose durability
     */
    private static final int[] UNBREAKABLE = new int[] {7605, 7606, 7625, 7628, 7634, 7798};

    private final int[] items;

    BreedingItemType(int[] items, int[] otherItems) {
        this.items = concat(items, otherItems);
    }

    /**
     * Apply the effect of the item on the mount
     *
     * @param mount The mount which touches the item
     * @param resistance The resistance of the item : the maximum durability, or 0 if the item is worn out
     */
    public void touch(Mount mount, int resistance) {
        apply(mount, (int) (resistance / 100 * tirednessBonus(mount)));
        mount.setTiredness(Asserter.castNonNegative(Math.min(mount.tiredness() + 1, GameMount.MAX_TIREDNESS)));
    }

    /**
     * Apply the gain on the mount gauge
     */
    protected abstract void apply(Mount mount, int gain);

    /**
     * Get the type of the breeding item
     *
     * @param itemTemplateId The item template id
     *
     * @return The type, or null if the item is not a breeding item
     */
    public static @Nullable BreedingItemType byItem(int itemTemplateId) {
        for (BreedingItemType type : values()) {
            for (int item : type.items) {
                if (item == itemTemplateId) {
                    return type;
                }
            }
        }

        return null;
    }

    /**
     * Check if the item loses durability when a mount touches it
     */
    public static boolean breakable(int itemTemplateId) {
        for (int item : UNBREAKABLE) {
            if (item == itemTemplateId) {
                return false;
            }
        }

        return true;
    }

    /**
     * The gain multiplier, increased with the tiredness of the mount
     */
    public static double tirednessBonus(Mount mount) {
        final int tiredness = mount.tiredness();

        if (tiredness <= 160 || tiredness >= 240) {
            return 1;
        }

        if (tiredness <= 170) {
            return 1.15;
        }

        if (tiredness <= 180) {
            return 1.30;
        }

        if (tiredness <= 200) {
            return 1.50;
        }

        if (tiredness <= 210) {
            return 1.80;
        }

        if (tiredness <= 220) {
            return 2.10;
        }

        return tiredness <= 230 ? 2.50 : 3.00;
    }

    private static int[] range(int from, int to) {
        final int[] range = new int[Asserter.castNonNegative(to - from + 1)];

        for (int i = 0; i < range.length; ++i) {
            range[i] = from + i;
        }

        return range;
    }

    private static int[] concat(int[] first, int[] second) {
        final int[] result = new int[first.length + second.length];

        System.arraycopy(first, 0, result, 0, first.length);
        System.arraycopy(second, 0, result, first.length, second.length);

        return result;
    }
}
