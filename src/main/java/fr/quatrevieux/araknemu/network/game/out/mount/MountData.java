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

package fr.quatrevieux.araknemu.network.game.out.mount;

import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.game.item.effect.CharacteristicEffect;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.mount.MountBreedingService;
import fr.quatrevieux.araknemu.game.mount.MountExperience;

import java.util.stream.Collectors;

/**
 * Serialize the mount data, as expected by the client
 *
 * Format : [id]:[model]:[ancestors]:[capacities]:[name]:[sex]:[xp],[xp min],[xp max]:[level]:[mountable]:[pods]:[wild]
 *     :[stamina],[max]:[maturity],[max]:[energy],[max]:[serenity],[min],[max]:[love],[max]:[fecundation]:[fecundable]
 *     :[effects]:[tiredness],[max]:[reproductions],[max]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Mount.as#L166
 */
public final class MountData {
    private MountData() {
        // Utility class
    }

    /**
     * Serialize the mount
     */
    public static String serialize(GameMount mount) {
        final Mount entity = mount.entity();

        return mount.id() + ":" +
            entity.modelId() + ":" +
            entity.ancestors() + ":" +
            entity.capacities() + ":" +
            entity.name() + ":" +
            entity.gender() + ":" +
            entity.experience() + "," + MountExperience.min(mount.level()) + "," + MountExperience.next(mount.level()) + ":" +
            mount.level() + ":" +
            (mount.mountable() ? "1" : "0") + ":" +
            mount.pods() + ":" +
            (entity.wild() ? "1" : "0") + ":" +
            entity.stamina() + "," + GameMount.MAX_STAMINA + ":" +
            entity.maturity() + "," + GameMount.MAX_MATURITY + ":" +
            entity.energy() + "," + GameMount.MAX_ENERGY + ":" +
            entity.serenity() + "," + GameMount.MIN_SERENITY + "," + GameMount.MAX_SERENITY + ":" +
            entity.love() + "," + GameMount.MAX_LOVE + ":" +
            fecundation(mount) + ":" +
            (MountBreedingService.fecundable(entity) ? "10" : "0") + ":" +
            effects(mount) + ":" +
            entity.tiredness() + "," + GameMount.MAX_TIREDNESS + ":" +
            (entity.castrated() ? "-1" : Integer.toString(entity.reproductions())) + "," + GameMount.MAX_REPRODUCTIONS
        ;
    }

    /**
     * Hours since the fecundation, with the gestation rate, or -1 if the mount is not fecundated
     */
    private static long fecundation(GameMount mount) {
        if (mount.entity().fecundationDate() == 0) {
            return -1;
        }

        return (long) mount.gestationTime() + 1;
    }

    private static String effects(GameMount mount) {
        return mount.characteristics().stream()
            .map(MountData::effect)
            .collect(Collectors.joining(","))
        ;
    }

    private static String effect(CharacteristicEffect effect) {
        return Integer.toHexString(effect.effect().id()) + "#" + Integer.toHexString(effect.value()) + "#0#0#0d0+" + effect.value();
    }
}
