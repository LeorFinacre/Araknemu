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

package fr.quatrevieux.araknemu.game.guild.taxcollector;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.game.activity.ActivityService;
import fr.quatrevieux.araknemu.game.activity.Task;
import fr.quatrevieux.araknemu.game.exploration.map.RandomMovement;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.common.value.qual.IntRange;

import java.time.Duration;

/**
 * Periodically move tax collectors on their map, like monster groups
 */
public final class MoveTaxCollectors implements Task {
    private final TaxCollectorService service;
    private final Duration delay;
    private final @IntRange(from = 0, to = 100) int moveChance;
    private final RandomUtil random = new RandomUtil();
    private final RandomMovement movement;

    public MoveTaxCollectors(TaxCollectorService service, Duration delay, @IntRange(from = 0, to = 100) int moveChance, @Positive int maxDistance) {
        this.service = service;
        this.delay = delay;
        this.moveChance = moveChance;
        this.movement = new RandomMovement(random, maxDistance);
    }

    @Override
    public void execute(Logger logger) {
        for (GameTaxCollector taxCollector : service.all()) {
            if (taxCollector.map() != null && random.bool(moveChance)) {
                movement.path(taxCollector.cell()).ifPresent(taxCollector::move);
            }
        }
    }

    @Override
    public Duration delay() {
        return delay;
    }

    @Override
    public boolean retry(ActivityService service) {
        return false;
    }

    @Override
    public String toString() {
        return "Move tax collectors";
    }
}
