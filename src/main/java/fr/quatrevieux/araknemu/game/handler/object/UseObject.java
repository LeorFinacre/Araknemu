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

package fr.quatrevieux.araknemu.game.handler.object;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.conquest.PrismTravelService;
import fr.quatrevieux.araknemu.game.conquest.prison.PrisonService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.house.GuildHouseService;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.handler.AbstractExploringPacketHandler;
import fr.quatrevieux.araknemu.game.item.type.BuffItem;
import fr.quatrevieux.araknemu.game.item.type.UsableItem;
import fr.quatrevieux.araknemu.game.job.protector.ResourceProtectorService;
import fr.quatrevieux.araknemu.game.item.gift.GiftService;
import fr.quatrevieux.araknemu.game.job.smithmagic.BreakingService;
import fr.quatrevieux.araknemu.game.monster.soul.SoulStoneService;
import fr.quatrevieux.araknemu.game.mountpark.ParkItemService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.object.ObjectUseRequest;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;
import fr.quatrevieux.araknemu.network.game.out.guild.OpenGuildPanel;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.checker.nullness.util.NullnessUtil;

/**
 * Use an object
 */
public final class UseObject extends AbstractExploringPacketHandler<ObjectUseRequest> {
    private final ResourceProtectorService protectorService;
    private final HouseService houseService;
    private final ParkItemService parkItemService;
    private final SoulStoneService soulStoneService;
    private final ConditionParser conditionParser;
    private final BreakingService breakingService;
    private final ConquestService conquestService;
    private final PrismTravelService prismTravelService;
    private final PrisonService prisonService;
    private final GiftService giftService;

    public UseObject(ResourceProtectorService protectorService, HouseService houseService, ParkItemService parkItemService, SoulStoneService soulStoneService, ConditionParser conditionParser, BreakingService breakingService, ConquestService conquestService, PrismTravelService prismTravelService, PrisonService prisonService, GiftService giftService) {
        this.protectorService = protectorService;
        this.houseService = houseService;
        this.parkItemService = parkItemService;
        this.soulStoneService = soulStoneService;
        this.conditionParser = conditionParser;
        this.breakingService = breakingService;
        this.conquestService = conquestService;
        this.prismTravelService = prismTravelService;
        this.prisonService = prisonService;
        this.giftService = giftService;
    }

    @Override
    public void handle(GameSession session, ExplorationPlayer exploration, ObjectUseRequest packet) throws Exception {
        final GamePlayer player = exploration.player();

        if (!player.restrictions().canUseObject()) {
            throw new ErrorPacket(Error.cantDoOnCurrentState());
        }

        final InventoryEntry entry = player.inventory().get(packet.objectId());

        // Conditions of the item template (ex: "Pg=23" for the items which require an alignment feat)
        if (!conditionParser.parse(entry.item().template().condition()).check(player)) {
            throw new ErrorPacket(Error.conditionsNotSatisfied());
        }

        // A prisoner cannot escape from the prison with a teleport item
        if (prisonService.isPrisoner(player) && isTeleportItem(entry)) {
            throw new ErrorPacket(Error.cantDoOnCurrentState());
        }

        if (handleSpecialItem(session, exploration, entry, packet)) {
            return;
        }

        final UsableItem item = UsableItem.class.cast(entry.item());

        boolean result = true;

        try {
            result = packet.isTarget()
                ? handleForTarget(exploration, item, packet)
                : handleForSelf(exploration, item)
            ;
        } finally {
            if (result) {
                entry.remove(1);
            } else {
                session.send(new Noop());
            }
        }
    }

    /**
     * Remove the used item on success
     */
    /**
     * Handle the items which are not used by applying their effects
     *
     * @return true if the item is handled
     */
    private boolean handleSpecialItem(GameSession session, ExplorationPlayer exploration, InventoryEntry entry, ObjectUseRequest packet) {
        if (handleContainer(session, exploration, entry)) {
            return true;
        }

        // Conquest prism : placed on the current cell of the player
        if (entry.templateId() == ConquestService.PRISM_ITEM) {
            consume(session, entry, conquestService.placeFromItem(exploration));
            return true;
        }

        if (handleTeleportPotion(session, exploration, entry)) {
            return true;
        }

        // Buff item (boost food, blessing, curse) : placed on its buff slot instead of being consumed
        if (entry.item() instanceof BuffItem) {
            if (!exploration.player().inventory().placeBuff(entry)) {
                session.send(new Noop());
            }

            return true;
        }

        // Full soul stone : release the captured group into the arena
        if (soulStoneService.isFullStone(entry.item())) {
            consume(session, entry, soulStoneService.release(exploration, entry.item()));
            return true;
        }

        // Breeding item : placed on the target cell of the mount park
        if (parkItemService.isBreedingItem(entry.item())) {
            consume(session, entry, packet.isTarget() && parkItemService.place(exploration, entry.item(), packet.cell()));
            return true;
        }

        return false;
    }

    /**
     * Handle the items which are opened to give other items : bags of resources, Fragment Magique and gifts
     *
     * @return true if the item is handled
     */
    private boolean handleContainer(GameSession session, ExplorationPlayer exploration, InventoryEntry entry) {
        // Bag of resources : give the resources instead of applying the effects
        if (protectorService.isBag(entry.templateId())) {
            consume(session, entry, protectorService.open(exploration, entry.templateId()));
            return true;
        }

        // Fragment Magique : give the runes extracted from the broken items
        if (entry.templateId() == BreakingService.FRAGMENT) {
            breakingService.open(exploration, entry.item());
            consume(session, entry, true);
            return true;
        }

        // Gift (ex: "Cadeau de Nowel") : give an item drawn among the items of the gift
        if (giftService.isGift(entry.templateId())) {
            giftService.open(exploration, entry.templateId());
            consume(session, entry, true);
            return true;
        }

        return false;
    }

    /**
     * Handle the potions which teleport to a house or a mount park
     *
     * @return true if the item is handled
     */
    private boolean handleTeleportPotion(GameSession session, ExplorationPlayer exploration, InventoryEntry entry) {
        // Prismatic recall potion : teleport to the nearest allied prism
        if (entry.templateId() == PrismTravelService.RECALL_POTION) {
            consume(session, entry, prismTravelService.recall(exploration));
            return true;
        }

        // Village potion : teleport to the heart of the village, if it's owned by the player alignment
        if (PrismTravelService.isVillagePotion(entry.templateId())) {
            consume(session, entry, prismTravelService.villageRecall(exploration, entry.templateId()));
            return true;
        }

        if (entry.templateId() == HouseService.HEARTH_POTION) {
            consume(session, entry, houseService.hearth(exploration));
            return true;
        }

        // Guild potions : the player chooses the destination on the guild panel, and the potion is consumed by the teleport
        if (entry.templateId() == GuildHouseService.GUILD_HEARTH_POTION) {
            session.send(OpenGuildPanel.HOUSES);
            return true;
        }

        if (entry.templateId() == MountParkService.GUILD_PARK_POTION) {
            session.send(OpenGuildPanel.MOUNT_PARKS);
            return true;
        }

        return false;
    }

    /**
     * Check if the item teleports the player : teleport potions, or items returning to the save point
     */
    private static boolean isTeleportItem(InventoryEntry entry) {
        switch (entry.templateId()) {
            case PrismTravelService.RECALL_POTION:
            case HouseService.HEARTH_POTION:
            case GuildHouseService.GUILD_HEARTH_POTION:
            case MountParkService.GUILD_PARK_POTION:
                return true;

            default:
                return PrismTravelService.isVillagePotion(entry.templateId())
                    || entry.item().effects().stream().anyMatch(effect -> effect.effect() == Effect.RETURN_TO_SAVE_POINT);
        }
    }

    private void consume(GameSession session, InventoryEntry entry, boolean success) {
        if (success) {
            entry.remove(1);
        } else {
            session.send(new Noop());
        }
    }

    @Override
    public Class<ObjectUseRequest> packet() {
        return ObjectUseRequest.class;
    }

    private boolean handleForSelf(ExplorationPlayer exploration, UsableItem item) {
        if (!item.check(exploration)) {
            return false;
        }

        item.apply(exploration);
        return true;
    }

    private boolean handleForTarget(ExplorationPlayer exploration, UsableItem item, ObjectUseRequest packet) {
        final ExplorationMap map = exploration.map();

        if (map == null || packet.cell() >= map.size()) {
            return false;
        }

        final ExplorationMapCell cell = packet.cell() != -1 ? map.get(packet.cell()) : null;
        final ApplyItemOperation operation = new ApplyItemOperation(item, exploration, cell);

        return map.has(packet.target())
            ? NullnessUtil.castNonNull(map.creature(packet.target()).apply(operation)) // The implementation ensure that the return value is never null
            : operation.onNull()
        ;
    }

    private static class ApplyItemOperation implements Operation<Boolean> {
        private final UsableItem item;
        private final ExplorationPlayer caster;
        private final @Nullable ExplorationMapCell targetCell;

        public ApplyItemOperation(UsableItem item, ExplorationPlayer caster, @Nullable ExplorationMapCell targetCell) {
            this.item = item;
            this.caster = caster;
            this.targetCell = targetCell;
        }

        @Override
        public Boolean onExplorationPlayer(@Nullable ExplorationPlayer target) {
            if (!item.checkTarget(caster, target, targetCell)) {
                return false;
            }

            item.applyToTarget(caster, target, targetCell);
            return true;
        }

        @Override
        public Boolean onCreature(ExplorationCreature creature) {
            return onNull();
        }

        public Boolean onNull() {
            return onExplorationPlayer(null);
        }
    }
}
