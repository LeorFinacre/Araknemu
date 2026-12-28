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

package fr.quatrevieux.araknemu.game.handler.loader;

import fr.quatrevieux.araknemu.core.di.Container;
import fr.quatrevieux.araknemu.core.di.ContainerException;
import fr.quatrevieux.araknemu.core.network.parser.PacketHandler;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeFactory;
import fr.quatrevieux.araknemu.game.exploration.house.GuildHouseService;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.ChestService;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildInvitationHandler;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ground.GroundItemService;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObjectService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.PassageService;
import fr.quatrevieux.araknemu.game.exploration.merchant.MerchantService;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.handler.exchange.store.EnableMerchantMode;
import fr.quatrevieux.araknemu.game.handler.exchange.store.SendMerchantModeTax;
import fr.quatrevieux.araknemu.game.handler.house.ChangeHouseSalePrice;
import fr.quatrevieux.araknemu.game.handler.house.CloseHouseSale;
import fr.quatrevieux.araknemu.game.handler.house.KickFromHouse;
import fr.quatrevieux.araknemu.game.handler.house.ManageHouseGuild;
import fr.quatrevieux.araknemu.game.handler.guild.TeleportToGuildHouse;
import fr.quatrevieux.araknemu.game.handler.guild.TeleportToGuildPark;
import fr.quatrevieux.araknemu.game.handler.mount.CastrateMount;
import fr.quatrevieux.araknemu.game.handler.mount.FreeMount;
import fr.quatrevieux.araknemu.game.handler.mount.MoveParkMount;
import fr.quatrevieux.araknemu.game.handler.mountpark.RemoveParkItem;
import fr.quatrevieux.araknemu.game.mountpark.ParkItemService;
import fr.quatrevieux.araknemu.game.handler.mount.MoveShedMount;
import fr.quatrevieux.araknemu.game.handler.mount.RenameMount;
import fr.quatrevieux.araknemu.game.handler.mount.RideMount;
import fr.quatrevieux.araknemu.game.handler.mount.SetMountXpPercent;
import fr.quatrevieux.araknemu.game.handler.mount.ShowMountDetails;
import fr.quatrevieux.araknemu.game.handler.mountpark.ShowParkMountDetails;
import fr.quatrevieux.araknemu.game.mountpark.ParkMountService;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.game.handler.house.CloseKeyCode;
import fr.quatrevieux.araknemu.game.handler.house.ConfirmHousePurchase;
import fr.quatrevieux.araknemu.game.handler.house.ValidateKeyCode;
import fr.quatrevieux.araknemu.game.handler.mountpark.ChangeMountParkSalePrice;
import fr.quatrevieux.araknemu.game.handler.mountpark.CloseMountParkSale;
import fr.quatrevieux.araknemu.game.handler.mountpark.ConfirmMountParkPurchase;
import fr.quatrevieux.araknemu.game.player.spouse.SpouseJoinService;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.game.exploration.interaction.party.PartyInvitationHandler;
import fr.quatrevieux.araknemu.game.exploration.map.GeolocationService;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorService;
import fr.quatrevieux.araknemu.game.handler.basic.admin.GoToGeolocation;
import fr.quatrevieux.araknemu.game.handler.dialog.PerformResponseAction;
import fr.quatrevieux.araknemu.game.handler.dialog.StartDialog;
import fr.quatrevieux.araknemu.game.handler.dialog.StopDialog;
import fr.quatrevieux.araknemu.game.handler.contact.JoinSpouse;
import fr.quatrevieux.araknemu.game.handler.emote.ChangeOrientation;
import fr.quatrevieux.araknemu.game.handler.emote.PlayEmote;
import fr.quatrevieux.araknemu.game.handler.exchange.AcceptExchange;
import fr.quatrevieux.araknemu.game.handler.exchange.AskExchange;
import fr.quatrevieux.araknemu.game.handler.exchange.LeaveExchange;
import fr.quatrevieux.araknemu.game.handler.exchange.StartExchange;
import fr.quatrevieux.araknemu.game.handler.exchange.craft.RepeatCraft;
import fr.quatrevieux.araknemu.game.handler.exchange.craft.ListCrafters;
import fr.quatrevieux.araknemu.game.handler.exchange.craft.ToggleCraftPublicMode;
import fr.quatrevieux.araknemu.game.handler.exchange.movement.SetExchangePayment;
import fr.quatrevieux.araknemu.game.job.craft.CraftPublicModeService;
import fr.quatrevieux.araknemu.game.handler.exchange.craft.ReplayCraft;
import fr.quatrevieux.araknemu.game.handler.exchange.craft.StopRepeatCraft;
import fr.quatrevieux.araknemu.game.handler.exchange.marketplace.BuyMarketplaceItem;
import fr.quatrevieux.araknemu.game.handler.exchange.marketplace.ListMarketplaceLines;
import fr.quatrevieux.araknemu.game.handler.exchange.marketplace.ListMarketplaceTemplates;
import fr.quatrevieux.araknemu.game.handler.exchange.marketplace.SearchMarketplaceItem;
import fr.quatrevieux.araknemu.game.handler.exchange.marketplace.SendMarketplaceAveragePrice;
import fr.quatrevieux.araknemu.game.handler.exchange.movement.SetExchangeItems;
import fr.quatrevieux.araknemu.game.handler.exchange.movement.SetExchangeKamas;
import fr.quatrevieux.araknemu.game.handler.exchange.store.BuyItem;
import fr.quatrevieux.araknemu.game.handler.exchange.store.SellItem;
import fr.quatrevieux.araknemu.game.handler.fight.ListFights;
import fr.quatrevieux.araknemu.game.handler.fight.ShowFightDetails;
import fr.quatrevieux.araknemu.game.handler.game.CancelGameAction;
import fr.quatrevieux.araknemu.game.handler.game.LoadExtraInfo;
import fr.quatrevieux.araknemu.game.handler.ExploringOrFightingSwitcher;
import fr.quatrevieux.araknemu.game.handler.fight.LoadFightExtraInfo;
import fr.quatrevieux.araknemu.game.handler.game.ChangePvpMode;
import fr.quatrevieux.araknemu.game.handler.game.ReleaseSoul;
import fr.quatrevieux.araknemu.game.handler.guild.CancelGuildCreation;
import fr.quatrevieux.araknemu.game.handler.guild.CreateGuild;
import fr.quatrevieux.araknemu.game.handler.guild.DeclineGuildInvitation;
import fr.quatrevieux.araknemu.game.handler.guild.HireTaxCollector;
import fr.quatrevieux.araknemu.game.handler.guild.InviteInGuild;
import fr.quatrevieux.araknemu.game.handler.guild.JoinGuild;
import fr.quatrevieux.araknemu.game.handler.guild.RemoveTaxCollector;
import fr.quatrevieux.araknemu.game.handler.object.DropObject;
import fr.quatrevieux.araknemu.game.handler.party.DeclinePartyInvitation;
import fr.quatrevieux.araknemu.game.handler.party.InviteInParty;
import fr.quatrevieux.araknemu.game.handler.party.JoinParty;
import fr.quatrevieux.araknemu.game.handler.waypoint.CloseZaap;
import fr.quatrevieux.araknemu.game.handler.spell.ForgetSpell;
import fr.quatrevieux.araknemu.game.handler.waypoint.ClosePrism;
import fr.quatrevieux.araknemu.game.handler.waypoint.CloseZaapi;
import fr.quatrevieux.araknemu.game.handler.waypoint.TravelByZaap;
import fr.quatrevieux.araknemu.game.handler.waypoint.TravelByPrism;
import fr.quatrevieux.araknemu.game.handler.waypoint.TravelByZaapi;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import fr.quatrevieux.araknemu.network.game.GameSession;

/**
 * Loader for exploration packets
 */
public final class ExploringLoader implements Loader {
    @Override
    @SuppressWarnings("unchecked")
    public PacketHandler<GameSession, ?>[] load(Container container) throws ContainerException {
        return new PacketHandler[] {
            new ExploringOrFightingSwitcher<>(
                new LoadExtraInfo(
                    container.get(FightService.class),
                    container.get(GroundItemService.class),
                    container.get(InteractiveObjectService.class),
                    container.get(PassageService.class),
                    container.get(HouseService.class),
                    container.get(ChestService.class),
                    container.get(MountParkService.class),
                    container.get(QuestService.class),
                    container.get(CraftPublicModeService.class),
                    container.get(ParkItemService.class)
                ),
                new LoadFightExtraInfo()
            ),
            new CancelGameAction(),
            new ReleaseSoul(container.get(EnergyService.class)),
            new ChangePvpMode(),
            new ListFights(container.get(FightService.class)),
            new ShowFightDetails(container.get(FightService.class)),
            new ChangeOrientation(),
            new StartDialog(container.get(QuestService.class)),
            new StopDialog(),
            new PerformResponseAction(),
            new AskExchange(container.get(ExchangeFactory.class), container.get(PlayerStoreService.class), container.get(CraftPublicModeService.class), container.get(MountService.class)),
            new LeaveExchange(),
            new StartExchange(),
            new SetExchangeKamas(),
            new SetExchangeItems(),
            new SetExchangePayment(),
            new ToggleCraftPublicMode(container.get(CraftPublicModeService.class)),
            new ListCrafters(),
            new ListMarketplaceTemplates(),
            new ListMarketplaceLines(),
            new BuyMarketplaceItem(),
            new SearchMarketplaceItem(),
            new SendMarketplaceAveragePrice(),
            new AcceptExchange(),
            new RepeatCraft(),
            new StopRepeatCraft(),
            new ReplayCraft(),
            new BuyItem(),
            new SendMerchantModeTax(container.get(MerchantService.class), container.get(GameConfiguration.class).economy()),
            new EnableMerchantMode(container.get(MerchantService.class)),
            new SellItem(),
            new GoToGeolocation(container.get(GeolocationService.class), container.get(MountParkService.class)),
            new CreateGuild(),
            new CancelGuildCreation(),
            new TravelByZaap(),
            new ConfirmHousePurchase(),
            new ChangeHouseSalePrice(),
            new CloseHouseSale(),
            new KickFromHouse(container.get(HouseService.class)),
            new ManageHouseGuild(container.get(HouseService.class), container.get(GuildHouseService.class)),
            new TeleportToGuildHouse(container.get(GuildHouseService.class)),
            new TeleportToGuildPark(container.get(MountParkService.class)),
            new ShowMountDetails(container.get(MountService.class)),
            new ShowParkMountDetails(container.get(ParkMountService.class)),
            new RideMount(container.get(MountService.class)),
            new RenameMount(container.get(MountService.class)),
            new SetMountXpPercent(container.get(MountService.class)),
            new FreeMount(container.get(MountService.class)),
            new CastrateMount(container.get(MountService.class)),
            new MoveShedMount(),
            new MoveParkMount(),
            new RemoveParkItem(container.get(ParkItemService.class)),
            new ValidateKeyCode(),
            new CloseKeyCode(),
            new ConfirmMountParkPurchase(),
            new ChangeMountParkSalePrice(),
            new CloseMountParkSale(),
            new CloseZaap(),
            new TravelByZaapi(),
            new CloseZaapi(),
            new TravelByPrism(),
            new ClosePrism(),
            new ForgetSpell(),
            new InviteInGuild(
                container.get(PlayerService.class),
                new GuildInvitationHandler(container.get(GuildService.class))
            ),
            new JoinGuild(),
            new DeclineGuildInvitation(),
            new HireTaxCollector(container.get(TaxCollectorService.class)),
            new RemoveTaxCollector(container.get(TaxCollectorService.class)),
            new InviteInParty(
                container.get(PlayerService.class),
                new PartyInvitationHandler(container.get(PartyService.class))
            ),
            new JoinParty(),
            new DeclinePartyInvitation(),
            new DropObject(container.get(GroundItemService.class)),
            new PlayEmote(),
            new JoinSpouse(container.get(SpouseJoinService.class)),
        };
    }
}
