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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop;

import fr.quatrevieux.araknemu.game.fight.ending.reward.FightReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.DropRewardAction;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.util.CopyOnFirstWriteCollection;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.dataflow.qual.Pure;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Reward for drop
 */
public final class DropReward implements FightReward {
    private final RewardType type;
    private final Fighter fighter;

    private final Map<Integer, @Positive Integer> items = new HashMap<>();
    private final Collection<DropRewardAction> actions;

    private @NonNegative long xp = 0;
    private @NonNegative long mountXp = 0;
    private @NonNegative long guildXp = 0;
    private int capturedMount = -1;
    private int capturedItem = -1;
    private List<Monster> capturedSoul = Collections.emptyList();
    private @NonNegative int kamas = 0;
    private boolean honourFight = false;
    private int honor = 0;
    private int dishonor = 0;

    public DropReward(RewardType type, Fighter fighter, Collection<DropRewardAction> actions) {
        this.type = type;
        this.fighter = fighter;
        this.actions = new CopyOnFirstWriteCollection<>(actions);
    }

    @Override
    public Fighter fighter() {
        return fighter;
    }

    @Override
    public RewardType type() {
        return type;
    }

    @Override
    public void apply() {
        actions.forEach(action -> action.apply(this, fighter));
    }

    @Override
    public String render() {
        if (honourFight) {
            return renderHonour();
        }

        return
            type().id() + ";" +
            fighter().id() + ";" +
            fighter().sprite().name() + ";" +
            fighter().level() + ";" +
            (fighter().dead() ? "1" : "0") + ";" +
            fighter().apply(new FormatExperience()).format() + ";" +
            (xp() != 0 ? xp() : "") + ";" +
            (guildXp() != 0 ? guildXp() : "") + ";" +
            (mountXp() != 0 ? mountXp() : "") + ";" +
            Stream.concat(
                items.entrySet().stream().map(entry -> entry.getKey() + "~" + entry.getValue()),
                capturedItem > 0 ? Stream.of(capturedItem + "~1") : Stream.empty()
            ).collect(Collectors.joining(",")) + ";" +
            (kamas() != 0 ? kamas() : "")
        ;
    }

    /**
     * Render the reward line of an honour fight
     * See: https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L1315
     */
    private String renderHonour() {
        final FormatHonour honour = fighter().apply(new FormatHonour());

        return
            type().id() + ";" +
            fighter().id() + ";" +
            fighter().sprite().name() + ";" +
            fighter().level() + ";" +
            (fighter().dead() ? "1" : "0") + ";" +
            honour.format() + ";" +
            honor + ";" +
            honour.grade() + ";" +
            honour.dishonor() + ";" +
            dishonor + ";" +
            items.entrySet().stream().map(entry -> entry.getKey() + "~" + entry.getValue()).collect(Collectors.joining(",")) + ";" +
            (kamas() != 0 ? kamas() : "") + ";" +
            fighter().apply(new FormatExperience()).format() + ";" +
            (xp() != 0 ? xp() : "")
        ;
    }

    /**
     * Get player win xp
     */
    @Pure
    public @NonNegative long xp() {
        return xp;
    }

    /**
     * Xp given to the player's guild
     */
    @Pure
    public @NonNegative long guildXp() {
        return guildXp;
    }

    /**
     * Xp given to the player's mount
     */
    @Pure
    public @NonNegative long mountXp() {
        return mountXp;
    }

    /**
     * Win kamas
     */
    @Pure
    public @NonNegative int kamas() {
        return kamas;
    }

    /**
     * Get list of win items
     *
     * The key is the item id
     * The value is the item quantity
     */
    @Pure
    public Map<Integer, @Positive Integer> items() {
        return items;
    }

    /**
     * Set the player win XP
     *
     * @see DropReward#xp()
     */
    public void setXp(@NonNegative long xp) {
        this.xp = xp;
    }

    /**
     * Get the model of the captured mount
     *
     * @return The mount model, or -1 if no mount is captured
     */
    public int capturedMount() {
        return capturedMount;
    }

    /**
     * Set the model of the captured mount
     *
     * @see DropReward#capturedMount()
     */
    public void setCapturedMount(int capturedMount) {
        this.capturedMount = capturedMount;
    }

    /**
     * Get the monsters captured into the soul stone of the fighter
     *
     * @return The captured monsters, or an empty list if no soul is captured
     */
    public List<Monster> capturedSoul() {
        return capturedSoul;
    }

    /**
     * Set the monsters captured into the soul stone
     *
     * @see DropReward#capturedSoul()
     */
    public void setCapturedSoul(List<Monster> capturedSoul) {
        this.capturedSoul = capturedSoul;
    }

    /**
     * Display the captured item on the rewards (the certificate of the captured mount, or the full soul stone)
     * The item is not given to the player by this method
     * Note: the client sorts the displayed items by level, so the order of the items is not kept
     *
     * @param capturedItem The item template id
     */
    public void setCapturedItem(int capturedItem) {
        this.capturedItem = capturedItem;
    }

    /**
     * Set xp give to mount
     *
     * @see DropReward#mountXp()
     */
    public void setMountXp(@NonNegative long mountXp) {
        this.mountXp = mountXp;
    }

    /**
     * Set the xp give to guild
     *
     * @see DropReward#guildXp()
     */
    public void setGuildXp(@NonNegative long guildXp) {
        this.guildXp = guildXp;
    }

    /**
     * Set win kamas
     *
     * @see DropReward#kamas()
     */
    public void setKamas(@NonNegative int kamas) {
        this.kamas = kamas;
    }

    /**
     * Add an item to the win items
     *
     * @param itemId The item template id
     * @param quantity Quantity of the item to add
     *
     * @see fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate#id()
     */
    public void addItem(int itemId, @Positive int quantity) {
        items.merge(itemId, quantity, (a, b) -> a + b); // Do not use Integer::sum because it does not handle @Positive
    }

    /**
     * Add one item to the win items
     *
     * @param itemId The item template id
     *
     * @see fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate#id()
     * @see DropReward#addItem(int, int)
     */
    public void addItem(int itemId) {
        addItem(itemId, 1);
    }

    /**
     * Won honor points
     * A negative value means that points are lost
     */
    @Pure
    public int honor() {
        return honor;
    }

    /**
     * Won dishonor points
     * A negative value means that points are redeemed
     */
    @Pure
    public int dishonor() {
        return dishonor;
    }

    /**
     * Set the won honor and dishonor points, and render the reward as an honour fight reward
     *
     * @param honor The won honor points. Negative for a loss
     * @param dishonor The won dishonor points. Negative for redeemed points
     */
    public void setHonour(int honor, int dishonor) {
        this.honourFight = true;
        this.honor = honor;
        this.dishonor = dishonor;
    }

    /**
     * Add an end fight action
     */
    public void addAction(DropRewardAction action) {
        actions.add(action);
    }

    /**
     * Format the experience string for the reward line
     */
    private static class FormatExperience implements FighterOperation {
        private String format = "0;0;0";

        @Override
        public void onPlayer(PlayerFighter fighter) {
            format = fighter.properties().experience().min() + ";" + fighter.properties().experience().current() + ";" + fighter.properties().experience().max();
        }

        public String format() {
            return format;
        }
    }

    /**
     * Format the honor of the player for the reward line
     */
    private static class FormatHonour implements FighterOperation {
        private String format = "0;0;0";
        private int grade = 0;
        private int dishonor = 0;

        @Override
        public void onPlayer(PlayerFighter fighter) {
            final PlayerAlignment alignment = fighter.player().properties().alignment();

            format = alignment.gradeMinHonor() + ";" + alignment.honor() + ";" + alignment.gradeMaxHonor();
            grade = alignment.grade();
            dishonor = alignment.dishonor();
        }

        public String format() {
            return format;
        }

        public int grade() {
            return grade;
        }

        public int dishonor() {
            return dishonor;
        }
    }
}
