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

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Capture a wild mount with a capture net
 *
 * Each wild mount of the loosers can be captured once, by a winner which :
 * - is under the taming state (given by the spell "Apprivoisement de monture") at the end of the fight
 * - has equipped a capture net
 * - has no equipped mount
 *
 * The capture chance is given by the net effect, multiplied by the capture rate.
 */
public final class PvmMountCaptureProvider implements DropRewardProvider {
    /**
     * Mount model of the wild mounts, by monster id
     */
    public static final Map<Integer, Integer> WILD_MOUNTS = new HashMap<>();

    /**
     * The taming state, given by the spell 414
     */
    public static final int TAMING_STATE = 10;

    static {
        WILD_MOUNTS.put(171, 1); // Wild almond dragoturkey
        WILD_MOUNTS.put(200, 6); // Wild ginger dragoturkey
        WILD_MOUNTS.put(666, 74); // Wild golden dragoturkey
    }

    private final Map<Integer, Integer> wildMounts;
    private final double rate;
    private final RandomUtil random = new RandomUtil();

    public PvmMountCaptureProvider() {
        this(WILD_MOUNTS, 1.0);
    }

    /**
     * @param wildMounts The mount model of the wild mounts, by monster id
     * @param rate The capture chance multiplier
     */
    public PvmMountCaptureProvider(Map<Integer, Integer> wildMounts, double rate) {
        this.wildMounts = wildMounts;
        this.rate = rate;
    }

    @Override
    public DropRewardProvider.Scope initialize(EndFightResults results) {
        final Deque<Integer> models = new ArrayDeque<>();

        results.applyToLoosers(new FighterOperation() {
            @Override
            public void onMonster(MonsterFighter fighter) {
                final Integer model = wildMounts.get(fighter.monster().id());

                if (model != null) {
                    models.add(model);
                }
            }
        });

        if (models.isEmpty()) {
            return DropRewardProvider.Scope.NOOP;
        }

        return reward -> reward.fighter().apply(new FighterOperation() {
            @Override
            public void onPlayer(PlayerFighter fighter) {
                if (models.isEmpty() || !fighter.states().has(TAMING_STATE) || fighter.player().mount() != null) {
                    return;
                }

                final double chance = Math.min(captureChance(fighter) * rate, 100);

                if (chance > 0 && random.decimal(100) < chance) {
                    final Integer model = models.poll();

                    if (model != null) {
                        reward.setCapturedMount(model);
                    }
                }
            }
        });
    }

    /**
     * Get the capture chance of the equipped capture net
     *
     * @return The chance in percent, or 0 if no net is equipped
     */
    private static int captureChance(PlayerFighter fighter) {
        return fighter.player().inventory().bySlot(WeaponSlot.SLOT_ID)
            .map(InventoryEntry::item)
            .flatMap(item -> item.specials().stream().filter(effect -> effect.effect() == Effect.MOUNT_CAPTURE).findFirst())
            .map(PvmMountCaptureProvider::chance)
            .orElse(0)
        ;
    }

    private static int chance(SpecialEffect effect) {
        return Math.max(effect.arguments()[0], effect.arguments()[1]);
    }
}
