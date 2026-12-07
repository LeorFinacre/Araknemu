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
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.util.Asserter;
import fr.arakne.utils.value.helper.RandomUtil;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Reproduction of the mounts (StarLoco rules)
 *
 * Two fecundable mounts of different genders meet into a park : the female is fecundated.
 * After the gestation, the babies are born into the shed when the owner opens it.
 */
public final class MountBreedingService {
    /**
     * Minimal love and stamina to be fecundable, removed by the reproduction
     */
    public static final int REPRODUCTION_COST = 7500;

    /**
     * Minimal level of a tamed mount to be fecundable
     */
    public static final int MIN_LEVEL = 5;

    /**
     * After the gestation, the babies must be born within this delay, in hours, or they are lost
     */
    public static final int BIRTH_DELAY = 24 * 7;

    public static final int FEMALE = 1;

    private final MountService service;
    private final MountGenetics genetics = new MountGenetics(new RandomUtil());

    public MountBreedingService(MountService service) {
        this.service = service;
    }

    /**
     * Check if the mount can be fecundated
     * The mount must have full maturity, enough love and stamina, and be level 5 (or wild)
     */
    public static boolean fecundable(Mount mount) {
        return canReproduce(mount) && hasBreedingGauges(mount) && (mount.wild() || mount.level() >= MIN_LEVEL);
    }

    /**
     * The mount is not castrated, not already fecundated, and has not reached the maximum reproductions
     */
    private static boolean canReproduce(Mount mount) {
        return !mount.castrated() && mount.fecundationDate() == 0 && mount.reproductions() < GameMount.MAX_REPRODUCTIONS;
    }

    /**
     * The mount has enough love, stamina and maturity
     */
    private static boolean hasBreedingGauges(Mount mount) {
        return mount.love() >= REPRODUCTION_COST && mount.stamina() >= REPRODUCTION_COST && mount.maturity() >= GameMount.MAX_MATURITY;
    }

    /**
     * Two mounts meet into a park : the female is fecundated if both mounts are fecundable
     *
     * @return true if the female is fecundated
     */
    public boolean mate(GameMount first, GameMount second) {
        final Mount firstEntity = first.entity();
        final Mount secondEntity = second.entity();

        if (firstEntity.gender() == secondEntity.gender() || !fecundable(firstEntity) || !fecundable(secondEntity)) {
            return false;
        }

        final Mount female = firstEntity.gender() == FEMALE ? firstEntity : secondEntity;
        final Mount male = female == firstEntity ? secondEntity : firstEntity;

        female.setFecundationDate(Asserter.castNonNegative(System.currentTimeMillis()));
        female.setCoupleId(male.id());
        male.setReproductions(Asserter.castNonNegative(male.reproductions() + 1));

        payReproduction(female);
        payReproduction(male);

        service.save(first);
        service.save(second);

        return true;
    }

    /**
     * The babies of the fecundated mounts of the shed are born
     * If the birth is too late, the babies are lost
     *
     * @param owner The owner who opens the shed
     */
    public void giveBirth(GamePlayer owner) {
        for (GameMount mount : service.byLocation(owner, Mount.LOCATION_SHED)) {
            final Mount entity = mount.entity();

            if (entity.fecundationDate() == 0) {
                continue;
            }

            final double time = mount.gestationTime();
            final int gestation = MountGenetics.gestationHours(entity.modelId());

            if (time >= gestation + BIRTH_DELAY) {
                owner.send(new Error(112));
                endGestation(mount);
            } else if (time >= gestation) {
                birth(owner, mount);
            }
        }
    }

    private void birth(GamePlayer owner, GameMount mother) {
        final Mount entity = mother.entity();
        final @Nullable GameMount father = service.find(entity.coupleId());
        final Mount fatherEntity = father == null ? entity : father.entity();
        final int babies = genetics.babies(entity, fatherEntity);

        for (int i = 0; i < babies; ++i) {
            service.breed(
                owner,
                genetics.model(entity, fatherEntity),
                MountGenetics.ancestors(entity, fatherEntity),
                genetics.capacities(entity, fatherEntity)
            );
        }

        owner.send(new Error(111, babies));

        if (entity.wild()) {
            // A wild mother leaves after the birth
            owner.send(new Information(112, entity.name().isEmpty() ? "" : " " + entity.name()));
            service.delete(mother);
            return;
        }

        endGestation(mother);
    }

    /**
     * The reproduction costs love and stamina
     */
    private static void payReproduction(Mount mount) {
        mount.setLove(Asserter.castNonNegative(Math.max(mount.love() - REPRODUCTION_COST, 0)));
        mount.setStamina(Asserter.castNonNegative(Math.max(mount.stamina() - REPRODUCTION_COST, 0)));
    }

    private void endGestation(GameMount mount) {
        final Mount entity = mount.entity();

        entity.setFecundationDate(0);
        entity.setCoupleId(0);
        entity.setReproductions(Asserter.castNonNegative(Math.min(entity.reproductions() + 1, GameMount.MAX_REPRODUCTIONS)));
        service.save(mount);
    }
}
