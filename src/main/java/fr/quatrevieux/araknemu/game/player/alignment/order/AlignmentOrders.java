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

package fr.quatrevieux.araknemu.game.player.alignment.order;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The alignment orders and their specializations, from the alignment lang file of the client (A.o and A.s)
 *
 * Each alignment has a default order (the "new recruits" for Bonta and Brakmar), and the orders that the players can join.
 * The specialization of a player is the one of its order with the highest required alignment level reached by the player.
 */
public final class AlignmentOrders {
    /**
     * Maximal alignment level
     */
    public static final int MAX_LEVEL = 100;

    /**
     * Default orders of the alignments : "Nouvelles recrues de Bonta", "Nouvelles recrues de Brakmar" and "Clan de Sériane-Kerm"
     */
    public static final int BONTARIAN_RECRUITS = 1;
    public static final int BRAKMARIAN_RECRUITS = 5;
    public static final int MERCENARY_CLAN = 9;

    private static final Map<Integer, Alignment> ORDER_SIDES = new HashMap<>();

    private static final List<Specialization> SPECIALIZATIONS = List.of(
        new Specialization(1, 1, 0, List.of()), // Néophyte
        new Specialization(2, 2, 20, List.of(new AlignmentFeat(22, 1, 200), new AlignmentFeat(21, 1, 0))), // Disciple de Menalt
        new Specialization(3, 2, 40, List.of(new AlignmentFeat(22, 2, 400), new AlignmentFeat(21, 2, 0))), // Ecuyer
        new Specialization(4, 2, 60, List.of(new AlignmentFeat(21, 3, 0), new AlignmentFeat(22, 3, 600))), // Chevalier de l'Espoir
        new Specialization(5, 2, 80, List.of(new AlignmentFeat(22, 4, 800), new AlignmentFeat(21, 4, 0))), // Champion Merveilleux
        new Specialization(6, 2, 100, List.of(new AlignmentFeat(22, 5, 1000), new AlignmentFeat(21, 5, 0))), // Héros Légendaire
        new Specialization(7, 3, 20, List.of(new AlignmentFeat(23, 1, 0))), // Disciple de Jiva
        new Specialization(8, 3, 40, List.of(new AlignmentFeat(23, 2, 0))), // Apprenti
        new Specialization(9, 3, 60, List.of(new AlignmentFeat(23, 3, 0))), // Adepte des Ecrits
        new Specialization(10, 3, 80, List.of(new AlignmentFeat(23, 4, 0))), // Maître des Parchemins
        new Specialization(11, 3, 100, List.of(new AlignmentFeat(23, 5, 0))), // Gardien du Savoir
        new Specialization(13, 4, 20, List.of(new AlignmentFeat(10, 1, 0))), // Disciple de Silvosse
        new Specialization(14, 4, 40, List.of(new AlignmentFeat(10, 2, 0))), // Espion
        new Specialization(15, 4, 60, List.of(new AlignmentFeat(10, 3, 0))), // Chasseur de Renégats
        new Specialization(16, 4, 80, List.of(new AlignmentFeat(10, 4, 0))), // Assassin Suprême
        new Specialization(17, 4, 100, List.of(new AlignmentFeat(10, 5, 0))), // Maître des Illusions
        new Specialization(18, 5, 0, List.of()), // Néophyte
        new Specialization(19, 6, 20, List.of(new AlignmentFeat(22, 1, 200), new AlignmentFeat(21, 1, 0))), // Disciple de Djaul
        new Specialization(20, 6, 40, List.of(new AlignmentFeat(22, 2, 400), new AlignmentFeat(21, 2, 0))), // Surineur
        new Specialization(21, 6, 60, List.of(new AlignmentFeat(22, 3, 600), new AlignmentFeat(21, 3, 0))), // Chevalier du Désespoir
        new Specialization(22, 6, 80, List.of(new AlignmentFeat(21, 4, 0), new AlignmentFeat(22, 4, 800))), // Champion du Chaos
        new Specialization(23, 6, 100, List.of(new AlignmentFeat(21, 5, 0), new AlignmentFeat(22, 5, 1000))), // Héros de l'Apocalypse
        new Specialization(24, 7, 20, List.of(new AlignmentFeat(23, 1, 0))), // Disciple d'Hécate
        new Specialization(25, 7, 40, List.of(new AlignmentFeat(23, 2, 0))), // Apprenti Sombre
        new Specialization(26, 7, 60, List.of(new AlignmentFeat(23, 3, 0))), // Adepte des Douleurs
        new Specialization(27, 7, 80, List.of(new AlignmentFeat(23, 4, 0))), // Maître des Sévices
        new Specialization(28, 7, 100, List.of(new AlignmentFeat(23, 5, 0))), // Gardien des Tortures
        new Specialization(29, 8, 20, List.of(new AlignmentFeat(10, 1, 0))), // Disciple de Brumaire
        new Specialization(30, 8, 40, List.of(new AlignmentFeat(10, 2, 0))), // Espion Sombre
        new Specialization(31, 8, 60, List.of(new AlignmentFeat(10, 3, 0))), // Chasseur d'Ames
        new Specialization(32, 8, 80, List.of(new AlignmentFeat(10, 4, 0))), // Psychopathe
        new Specialization(33, 8, 100, List.of(new AlignmentFeat(10, 5, 0))), // Maître des Ombres
        new Specialization(34, 9, 0, List.of()), // Néophyte
        new Specialization(36, 9, 20, List.of(new AlignmentFeat(5, 1, 1), new AlignmentFeat(4, 1, 1), new AlignmentFeat(13, 1, 1500), new AlignmentFeat(2, 1, 50), new AlignmentFeat(6, 1, 1), new AlignmentFeat(3, 1, 1))), // Apprenti Mercenaire
        new Specialization(37, 9, 40, List.of(new AlignmentFeat(6, 2, 2), new AlignmentFeat(13, 2, 3500), new AlignmentFeat(4, 2, 2), new AlignmentFeat(5, 2, 2), new AlignmentFeat(3, 2, 2), new AlignmentFeat(2, 2, 100))), // Mercenaire
        new Specialization(38, 9, 60, List.of(new AlignmentFeat(5, 3, 3), new AlignmentFeat(8, 3, 50), new AlignmentFeat(2, 3, 150), new AlignmentFeat(4, 3, 3), new AlignmentFeat(13, 3, 5500), new AlignmentFeat(3, 3, 3), new AlignmentFeat(6, 3, 3))), // Grand Mercenaire
        new Specialization(39, 9, 80, List.of(new AlignmentFeat(2, 4, 200), new AlignmentFeat(3, 4, 4), new AlignmentFeat(4, 4, 4), new AlignmentFeat(13, 4, 7500), new AlignmentFeat(5, 4, 4), new AlignmentFeat(11, 1, 0), new AlignmentFeat(6, 4, 4), new AlignmentFeat(8, 4, 100))), // Maître Mercenaire
        new Specialization(40, 9, 100, List.of(new AlignmentFeat(8, 5, 150), new AlignmentFeat(13, 5, 9500), new AlignmentFeat(3, 5, 5), new AlignmentFeat(6, 5, 5), new AlignmentFeat(4, 5, 5), new AlignmentFeat(2, 5, 250), new AlignmentFeat(11, 1, 0), new AlignmentFeat(5, 5, 5))) // Grand Maître Mercenaire
    );

    static {
        ORDER_SIDES.put(1, Alignment.BONTARIAN); // Nouvelles recrues de Bonta
        ORDER_SIDES.put(2, Alignment.BONTARIAN); // Ordre du Coeur Vaillant
        ORDER_SIDES.put(3, Alignment.BONTARIAN); // Ordre de l'Esprit Salvateur
        ORDER_SIDES.put(4, Alignment.BONTARIAN); // Ordre de l'Oeil Attentif
        ORDER_SIDES.put(5, Alignment.BRAKMARIAN); // Nouvelles recrues de Brakmar
        ORDER_SIDES.put(6, Alignment.BRAKMARIAN); // Ordre du Coeur Saignant
        ORDER_SIDES.put(7, Alignment.BRAKMARIAN); // Ordre de l'Esprit Malsain
        ORDER_SIDES.put(8, Alignment.BRAKMARIAN); // Ordre de l'Oeil Putride
        ORDER_SIDES.put(9, Alignment.MERCENARY); // Clan de Sériane-Kerm
    }

    private AlignmentOrders() {
    }

    /**
     * Get the alignment of an order
     *
     * @param order The order id
     *
     * @return The alignment, or null if the order does not exist
     */
    public static @Nullable Alignment side(int order) {
        return ORDER_SIDES.get(order);
    }

    /**
     * Check if the order can be joined by a player of the given alignment
     * The default orders of the alignments cannot be joined : they are given to the players without order
     */
    public static boolean canJoin(Alignment side, int order) {
        return side(order) == side && order != defaultOrder(side);
    }

    /**
     * Get the default order of an alignment
     *
     * @return The order id, or 0 for the neutral alignment
     */
    public static int defaultOrder(Alignment side) {
        return switch (side) {
            case BONTARIAN -> BONTARIAN_RECRUITS;
            case BRAKMARIAN -> BRAKMARIAN_RECRUITS;
            case MERCENARY -> MERCENARY_CLAN;
            default -> 0;
        };
    }

    /**
     * Get the specialization of an order for the given alignment level
     *
     * @param order The order id
     * @param level The alignment level
     *
     * @return The specialization with the highest required level reached, or null if there is none
     */
    public static @Nullable Specialization specialization(int order, @NonNegative int level) {
        Specialization current = null;

        for (Specialization specialization : SPECIALIZATIONS) {
            if (specialization.order() == order && specialization.level() <= level && (current == null || specialization.level() > current.level())) {
                current = specialization;
            }
        }

        return current;
    }
}
