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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.type.Weapon;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.job.RareHarvestResources;
import fr.quatrevieux.araknemu.game.job.protector.ResourceProtectorService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import fr.quatrevieux.araknemu.network.game.out.info.QuantityGained;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.function.ToDoubleFunction;

/**
 * Harvest a resource (tree, ore, cereal, fish...) with a job skill
 *
 * The player must have learned the job, equipped one of its tools, and reached the level of the skill
 * The harvest fails when the inventory is full at the start or at the end of the action
 */
public final class Harvest implements Skill {
    private final JobSkill skill;
    private final JobService jobService;
    private final ItemService itemService;
    private final RandomUtil random;
    private final ResourceProtectorService protectorService;
    private final double rareChance;
    private final ToDoubleFunction<GamePlayer> quantityRate;

    public Harvest(JobSkill skill, JobService jobService, ItemService itemService, RandomUtil random, ResourceProtectorService protectorService) {
        this(skill, jobService, itemService, random, protectorService, 0);
    }

    /**
     * @param rareChance Chance, in percent, to obtain the rare variant of the resource in addition to the harvest
     */
    public Harvest(JobSkill skill, JobService jobService, ItemService itemService, RandomUtil random, ResourceProtectorService protectorService, double rareChance) {
        this(skill, jobService, itemService, random, protectorService, rareChance, player -> 1);
    }

    /**
     * @param rareChance Chance, in percent, to obtain the rare variant of the resource in addition to the harvest
     * @param quantityRate Multiplier of the harvested quantity of the player, like the territory bonus of the conquest
     */
    public Harvest(JobSkill skill, JobService jobService, ItemService itemService, RandomUtil random, ResourceProtectorService protectorService, double rareChance, ToDoubleFunction<GamePlayer> quantityRate) {
        this.skill = skill;
        this.jobService = jobService;
        this.itemService = itemService;
        this.random = random;
        this.protectorService = protectorService;
        this.rareChance = rareChance;
        this.quantityRate = quantityRate;
    }

    @Override
    public int id() {
        return skill.id();
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        if (job(player.player()) == null) {
            return false;
        }

        if (full(player.player())) {
            player.send(Information.harvestLost());
            return false;
        }

        return object.use(InteractiveObject.STATE_IN_USE);
    }

    @Override
    @SuppressWarnings("argument") // harvest quantity is always positive
    public void end(ExplorationPlayer player, InteractiveObject object) {
        object.change(InteractiveObject.STATE_USED, false);
        object.respawn(InteractiveObject.STATE_RESPAWNING);

        final GamePlayer gamePlayer = player.player();
        final GameJob job = job(gamePlayer);

        if (job == null) {
            return;
        }

        // The protector of the resource attacks the harvester : the resource is lost
        if (protectorService.attack(player, job, skill.harvestedItemId())) {
            return;
        }

        if (full(gamePlayer)) {
            player.send(Information.harvestLost());
            return;
        }

        final int quantity = withBonus(gamePlayer, random.rand(job.minHarvestQuantity(skill), job.maxHarvestQuantity(skill)));
        final Item item = itemService.create(skill.harvestedItemId());

        try {
            gamePlayer.inventory().add(item, quantity);
        } catch (InventoryException e) {
            return;
        }

        player.send(new QuantityGained(player.id(), quantity));
        jobService.gainExperience(gamePlayer, job, job.harvestExperience(skill));
        harvestRare(player);
    }

    /**
     * Apply the quantity rate of the player on the harvested quantity
     * The decimal part of the bonus quantity is a chance to obtain one more resource : 3 resources with a bonus of 10% give 3.3, so 4 resources with a chance of 30%
     */
    private int withBonus(GamePlayer player, int quantity) {
        final double total = quantity * quantityRate.applyAsDouble(player);
        final int base = (int) total;
        final double extraChance = total - base;

        return extraChance > 0 && random.decimal(100) < extraChance * 100 ? base + 1 : base;
    }

    /**
     * Try to obtain the rare variant of the resource, like a "Blé d'Or" when harvesting wheat
     */
    private void harvestRare(ExplorationPlayer player) {
        final Integer rareId = RareHarvestResources.rare(skill.harvestedItemId());

        if (rareId == null || rareChance <= 0 || random.decimal(100) >= rareChance || full(player.player())) {
            return;
        }

        try {
            player.player().inventory().add(itemService.create(rareId), 1);
        } catch (InventoryException e) {
            return;
        }

        player.send(ItemInformation.obtained(1, rareId));
    }

    @Override
    public void cancel(ExplorationPlayer player, InteractiveObject object) {
        object.reset(InteractiveObject.STATE_AVAILABLE);
    }

    @Override
    public int duration(ExplorationPlayer player, InteractiveObject object) {
        final GameJob job = job(player.player());

        return job != null ? job.harvestDuration() : object.template().duration();
    }

    @Override
    public int range(ExplorationPlayer player, InteractiveObject object) {
        // The range of the tool, like a fishing rod
        return player.inventory().bySlot(WeaponSlot.SLOT_ID)
            .map(InventoryEntry::item)
            .filter(Weapon.class::isInstance)
            .map(item -> ((Weapon) item).info().range().max())
            .orElse(1)
        ;
    }

    @Override
    public int animation(ExplorationPlayer player, InteractiveObject object) {
        return TOOL_ANIMATION;
    }

    /**
     * Get the job of the equipped tool, if it can use the skill
     */
    private @Nullable GameJob job(GamePlayer player) {
        final GameJob job = jobService.currentJob(player);

        if (job == null || job.job().id() != skill.jobId() || job.level() < skill.minLevel()) {
            return null;
        }

        return job;
    }

    /**
     * The inventory is full : the weight reaches the max pods
     */
    private boolean full(GamePlayer player) {
        return player.inventory().weight() >= player.properties().characteristics().pods();
    }
}
