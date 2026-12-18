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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.player.characteristic;

import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.data.value.BoostStatsData;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.item.type.AbstractEquipment;
import fr.quatrevieux.araknemu.game.item.type.BuffItem;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.game.player.alignment.order.AlignmentFeat;
import fr.quatrevieux.araknemu.game.player.characteristic.event.CharacteristicsChanged;
import fr.quatrevieux.araknemu.game.player.inventory.PlayerInventory;
import fr.quatrevieux.araknemu.game.player.race.GamePlayerRace;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.Characteristics;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.DefaultCharacteristics;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.MutableCharacteristics;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.NullCharacteristics;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Characteristic map for player
 * This class will handle aggregation of stats, and computed stats
 */
public final class PlayerCharacteristics implements CharacterCharacteristics {
    private final MutableCharacteristics base;
    private final Dispatcher dispatcher;
    private final Player entity;
    private final GamePlayerRace race;
    private final GamePlayer player;

    private final SpecialEffects specials = new SpecialEffects();

    private Characteristics stuff;
    private Characteristics boost;
    private Characteristics feats = NullCharacteristics.INSTANCE;
    private int featsSpecialization = 0;

    public PlayerCharacteristics(Dispatcher dispatcher, GamePlayer player, Player entity) {
        this.dispatcher = dispatcher;
        this.player = player;
        this.entity = entity;
        this.race = player.race();
        this.base = new MutableComputedCharacteristics(new BaseCharacteristics(dispatcher, race, entity));

        this.stuff = computeStuffStats(player);
        this.boost = computeBoostStats(player);
    }

    @Override
    public int get(Characteristic characteristic) {
        return base.get(characteristic) + stuff.get(characteristic) + feats().get(characteristic) + boost.get(characteristic);
    }

    @Override
    public MutableCharacteristics base() {
        return base;
    }

    @Override
    public Characteristics stuff() {
        return stuff;
    }

    @Override
    public Characteristics feats() {
        final PlayerAlignment alignment = player.properties().alignment();
        final int specialization = alignment.specialization();

        if (specialization != featsSpecialization) {
            feats = computeFeatsStats(alignment);
            featsSpecialization = specialization;
        }

        return feats;
    }

    @Override
    public Characteristics boost() {
        return boost;
    }

    /**
     * Get the current special effects
     */
    public SpecialEffects specials() {
        return specials;
    }

    /**
     * Boost a characteristic
     *
     * @throws IllegalStateException When the character has no enough points for boost the required characteristic
     */
    public void boostCharacteristic(Characteristic characteristic) {
        final BoostStatsData.Interval interval = race.boost(
            characteristic,
            base.get(characteristic)
        );

        final int points = entity.boostPoints() - interval.cost();

        if (points < 0) {
            throw new IllegalStateException("Not enough points for boost stats");
        }

        entity.setBoostPoints(points);
        base.add(characteristic, interval.boost());
    }

    /**
     * Reset all the base characteristics of the player, to the ones of a new character
     * The points gained with the scrolls are lost too, because they are not separated from the boosted points
     *
     * @param boostPoints The new characteristic boost points of the player
     */
    public void reset(@NonNegative int boostPoints) {
        final MutableCharacteristics stats = entity.stats();

        for (Characteristic characteristic : Characteristic.values()) {
            stats.set(characteristic, 0);
        }

        entity.setBoostPoints(boostPoints);
        dispatcher.dispatch(new CharacteristicsChanged());
    }

    /**
     * Check if the characteristics have already been reset against a doploon of a class temple
     * This reset is allowed only once per character
     */
    public boolean doploonResetUsed() {
        return entity.doploonReset();
    }

    /**
     * Reset the characteristics against a doploon : the reset will not be allowed anymore
     *
     * @param boostPoints The new characteristic boost points of the player
     *
     * @see PlayerCharacteristics#reset(int)
     */
    public void resetWithDoploon(@NonNegative int boostPoints) {
        entity.setDoploonReset(true);
        reset(boostPoints);
    }

    @Override
    public int boostPoints() {
        return entity.boostPoints();
    }

    @Override
    public int initiative() {
        final int value =
            race.initiative(player.properties().life().max())
            + get(Characteristic.STRENGTH)
            + get(Characteristic.LUCK)
            + get(Characteristic.AGILITY)
            + get(Characteristic.INTELLIGENCE)
            + specials.get(SpecialEffects.Type.INITIATIVE)
            + player.properties().alignment().feat(AlignmentFeat.INITIATIVE).map(AlignmentFeat::value).orElse(0)
        ;

        return Math.max(
            value * player.properties().life().current() / player.properties().life().max(),
            1
        );
    }

    @Override
    public int discernment() {
        return race.startDiscernment()
            + get(Characteristic.LUCK) / 10
            + specials.get(SpecialEffects.Type.DISCERNMENT)
        ;
    }

    @Override
    public int pods() {
        return race.startPods()
            + specials.get(SpecialEffects.Type.PODS)
            + get(Characteristic.STRENGTH) * 5
            + player.jobs().podsBonus()
        ;
    }

    /**
     * Rebuild the stuff stats
     */
    public void rebuildStuffStats() {
        stuff = computeStuffStats(player);

        dispatcher.dispatch(new CharacteristicsChanged());
    }

    /**
     * Rebuild the boost stats, given by the buff items (boost food, blessings and curses)
     */
    public void rebuildBoostStats() {
        boost = computeBoostStats(player);

        dispatcher.dispatch(new CharacteristicsChanged());
    }

    /**
     * Rebuild the special effects
     */
    public void rebuildSpecialEffects() {
        specials.clear();

        for (AbstractEquipment equipment : player.inventory().equipments()) {
            for (SpecialEffect effect : equipment.specials()) {
                effect.apply(player);
            }
        }

        player.inventory().itemSets().applySpecials(player);
    }

    /**
     * Compute the stuff stats
     */
    private static Characteristics computeStuffStats(GamePlayer player) {
        final PlayerInventory inventory = player.inventory();
        final MutableCharacteristics characteristics = new DefaultCharacteristics();
        final GameMount mount = player.mount();

        if (mount != null && mount.riding()) {
            mount.apply(characteristics);
        }

        for (AbstractEquipment equipment : inventory.equipments()) {
            equipment.apply(characteristics);
        }

        inventory.itemSets().apply(characteristics);

        return new ComputedCharacteristics<>(characteristics);
    }

    /**
     * Compute the characteristics given by the alignment feats ("dons")
     */
    private static Characteristics computeFeatsStats(PlayerAlignment alignment) {
        final MutableCharacteristics characteristics = new DefaultCharacteristics();

        for (AlignmentFeat feat : alignment.feats()) {
            final Characteristic characteristic = feat.characteristic();

            if (characteristic != null) {
                characteristics.add(characteristic, feat.value());
            }
        }

        return new ComputedCharacteristics<>(characteristics);
    }

    /**
     * Compute the boost stats, given by the buff items (boost food, blessings and curses)
     */
    private static Characteristics computeBoostStats(GamePlayer player) {
        final MutableCharacteristics characteristics = new DefaultCharacteristics();

        for (BuffItem buff : player.inventory().buffs()) {
            buff.apply(characteristics);
        }

        return new ComputedCharacteristics<>(characteristics);
    }
}
