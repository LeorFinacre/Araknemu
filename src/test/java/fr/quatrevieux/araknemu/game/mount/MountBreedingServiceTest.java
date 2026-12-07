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
import fr.quatrevieux.araknemu.data.living.entity.mount.MountItem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MountBreedingServiceTest extends GameBaseCase {
    private MountBreedingService service;
    private MountService mountService;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushExperience()
            .pushMountTemplates()
            .use(Mount.class)
            .use(MountItem.class)
        ;

        player = gamePlayer(true);
        mountService = container.get(MountService.class);
        service = container.get(MountBreedingService.class);
        requestStack.clear();
    }

    private GameMount fecundable(int gender) {
        GameMount mount = mountService.create(player, 18, false);

        mount.entity().setGender(gender);
        mount.entity().setLevel(5);
        mount.entity().setLove(10000);
        mount.entity().setStamina(8000);
        mount.entity().setLocation(Mount.LOCATION_SHED);
        mountService.save(mount);

        return mount;
    }

    @Test
    void fecundable() {
        Mount mount = fecundable(0).entity();

        assertTrue(MountBreedingService.fecundable(mount));

        mount.setLevel(4);
        assertFalse(MountBreedingService.fecundable(mount));
        mount.setWild(true);
        assertTrue(MountBreedingService.fecundable(mount));

        mount.setLove(7499);
        assertFalse(MountBreedingService.fecundable(mount));
        mount.setLove(7500);

        mount.setMaturity(999);
        assertFalse(MountBreedingService.fecundable(mount));
        mount.setMaturity(1000);

        mount.setReproductions(20);
        assertFalse(MountBreedingService.fecundable(mount));
        mount.setReproductions(0);

        mount.setFecundationDate(1);
        assertFalse(MountBreedingService.fecundable(mount));
        mount.setFecundationDate(0);

        mount.setCastrated(true);
        assertFalse(MountBreedingService.fecundable(mount));
    }

    @Test
    void mate() {
        GameMount male = fecundable(0);
        GameMount female = fecundable(1);

        assertFalse(service.mate(male, fecundable(0)));
        assertTrue(service.mate(male, female));

        Mount femaleEntity = mountService.find(female.id()).entity();
        Mount maleEntity = mountService.find(male.id()).entity();

        assertTrue(femaleEntity.fecundationDate() > 0);
        assertEquals(male.id(), femaleEntity.coupleId());
        assertEquals(2500, femaleEntity.love());
        assertEquals(500, femaleEntity.stamina());
        assertEquals(1, maleEntity.reproductions());
        assertEquals(0, maleEntity.fecundationDate());

        // Not fecundable anymore
        assertFalse(service.mate(male, female));
    }

    @Test
    void giveBirth() {
        GameMount male = fecundable(0);
        GameMount female = fecundable(1);
        service.mate(male, female);

        // Gestation not finished
        service.giveBirth(player);
        assertEquals(2, mountService.byLocation(player, Mount.LOCATION_SHED).size());

        female.entity().setFecundationDate(System.currentTimeMillis() - 25 * 3_600_000L);
        mountService.save(female);
        requestStack.clear();

        service.giveBirth(player);

        int babies = mountService.byLocation(player, Mount.LOCATION_SHED).size() - 2;

        assertTrue(babies >= 1 && babies <= 3);
        requestStack.assertLast("Im1111;" + babies);
        assertEquals(0, mountService.find(female.id()).entity().fecundationDate());
        assertEquals(1, mountService.find(female.id()).entity().reproductions());

        GameMount baby = mountService.byLocation(player, Mount.LOCATION_SHED).stream().filter(mount -> mount.id() != male.id() && mount.id() != female.id()).findFirst().get();

        assertEquals(18, baby.entity().modelId());
        assertEquals(1, baby.level());
        assertEquals(0, baby.entity().maturity());
        assertEquals("18,18,,,,,,,,,,,,", baby.entity().ancestors());
    }

    @Test
    void giveBirthWithGestationRate() {
        setConfigValue("mount.rate.gestation", "60");

        GameMount female = fecundable(1);
        service.mate(fecundable(0), female);

        female.entity().setFecundationDate(System.currentTimeMillis() - 25 * 60_000L);
        mountService.save(female);

        service.giveBirth(player);
        assertEquals(0, mountService.find(female.id()).entity().fecundationDate());
    }

    @Test
    void birthTooLate() {
        GameMount female = fecundable(1);
        service.mate(fecundable(0), female);

        female.entity().setFecundationDate(System.currentTimeMillis() - (24 + 24 * 7) * 3_600_000L);
        mountService.save(female);
        requestStack.clear();

        service.giveBirth(player);

        requestStack.assertLast("Im1112;");
        assertEquals(2, mountService.byLocation(player, Mount.LOCATION_SHED).size());
        assertEquals(0, mountService.find(female.id()).entity().fecundationDate());
    }

    @Test
    void wildMotherLeavesAfterBirth() {
        GameMount female = fecundable(1);
        female.entity().setWild(true);
        service.mate(fecundable(0), female);

        female.entity().setFecundationDate(System.currentTimeMillis() - 25 * 3_600_000L);
        mountService.save(female);

        service.giveBirth(player);

        assertNull(mountService.find(female.id()));
    }

    @Test
    void babySizeGrowsWithMaturity() {
        GameMount baby = mountService.breed(player, 18, ",,,,,,,,,,,,,", "");

        assertEquals(50, baby.size());

        baby.entity().setMaturity(334);
        assertEquals(75, baby.size());

        baby.entity().setMaturity(501);
        assertEquals(100, baby.size());

        baby.entity().setMaturity(0);
        baby.entity().setWild(true);
        assertEquals(100, baby.size());
    }
}
