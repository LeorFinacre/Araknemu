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

package fr.quatrevieux.araknemu.network.game.in;

import fr.quatrevieux.araknemu.core.network.parser.ParserLoader;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import fr.quatrevieux.araknemu.data.constant.ContactType;
import fr.quatrevieux.araknemu.network.game.in.account.AddCharacterRequest;
import fr.quatrevieux.araknemu.network.game.in.account.AskBoost;
import fr.quatrevieux.araknemu.network.game.in.account.AskCharacterList;
import fr.quatrevieux.araknemu.network.game.in.account.AskGift;
import fr.quatrevieux.araknemu.network.game.in.account.AskRandomName;
import fr.quatrevieux.araknemu.network.game.in.account.AskRegionalVersion;
import fr.quatrevieux.araknemu.network.game.in.account.ChoosePlayingCharacter;
import fr.quatrevieux.araknemu.network.game.in.account.ClientUid;
import fr.quatrevieux.araknemu.network.game.in.account.DeleteCharacterRequest;
import fr.quatrevieux.araknemu.network.game.in.account.LoginToken;
import fr.quatrevieux.araknemu.network.game.in.alignment.ConquestBalanceRequest;
import fr.quatrevieux.araknemu.network.game.in.alignment.ConquestBonusRequest;
import fr.quatrevieux.araknemu.network.game.in.alignment.ConquestWorldRequest;
import fr.quatrevieux.araknemu.network.game.in.alignment.PrismDefenseRequest;
import fr.quatrevieux.araknemu.network.game.in.alignment.PrismFightRequest;
import fr.quatrevieux.araknemu.network.game.in.basic.AskDate;
import fr.quatrevieux.araknemu.network.game.in.basic.WhoIsRequest;
import fr.quatrevieux.araknemu.network.game.in.basic.admin.AdminCommand;
import fr.quatrevieux.araknemu.network.game.in.basic.admin.AdminMove;
import fr.quatrevieux.araknemu.network.game.in.chat.Message;
import fr.quatrevieux.araknemu.network.game.in.chat.SubscribeChannels;
import fr.quatrevieux.araknemu.network.game.in.chat.UseSmiley;
import fr.quatrevieux.araknemu.network.game.in.contact.AddContactRequest;
import fr.quatrevieux.araknemu.network.game.in.contact.AskContactList;
import fr.quatrevieux.araknemu.network.game.in.contact.RemoveContactRequest;
import fr.quatrevieux.araknemu.network.game.in.contact.JoinSpouseRequest;
import fr.quatrevieux.araknemu.network.game.in.contact.SetNotifyOnConnectRequest;
import fr.quatrevieux.araknemu.network.game.in.contact.SpouseCompassRequest;
import fr.quatrevieux.araknemu.network.game.in.dialog.ChosenResponse;
import fr.quatrevieux.araknemu.network.game.in.dialog.CreateDialogRequest;
import fr.quatrevieux.araknemu.network.game.in.dialog.LeaveDialogRequest;
import fr.quatrevieux.araknemu.network.game.in.emote.SetOrientationRequest;
import fr.quatrevieux.araknemu.network.game.in.emote.SetEmoteRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.AcceptExchangeRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.ExchangeReady;
import fr.quatrevieux.araknemu.network.game.in.exchange.craft.RepeatCraftRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.craft.ReplayCraftRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.craft.StopRepeatCraftRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.ExchangeRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.LeaveExchangeRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.marketplace.MarketplaceAveragePriceRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.marketplace.MarketplaceBuyRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.marketplace.MarketplaceLinesRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.marketplace.MarketplaceSearchRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.marketplace.MarketplaceTemplatesRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.movement.ItemsMovement;
import fr.quatrevieux.araknemu.network.game.in.exchange.movement.PaymentMovement;
import fr.quatrevieux.araknemu.network.game.in.exchange.CrafterListRequest;
import fr.quatrevieux.araknemu.network.game.in.game.PvpModeRequest;
import fr.quatrevieux.araknemu.network.game.in.job.ChangeJobOptions;
import fr.quatrevieux.araknemu.network.game.in.job.CraftPublicModeRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.movement.KamasMovement;
import fr.quatrevieux.araknemu.network.game.in.exchange.store.AskMerchantMode;
import fr.quatrevieux.araknemu.network.game.in.exchange.store.BuyRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.store.SellRequest;
import fr.quatrevieux.araknemu.network.game.in.exchange.store.StartMerchantMode;
import fr.quatrevieux.araknemu.network.game.in.fight.AskFightDetails;
import fr.quatrevieux.araknemu.network.game.in.fight.FighterChangePlace;
import fr.quatrevieux.araknemu.network.game.in.fight.FighterReady;
import fr.quatrevieux.araknemu.network.game.in.fight.KickOrLeaveRequestParser;
import fr.quatrevieux.araknemu.network.game.in.fight.ListFightsRequest;
import fr.quatrevieux.araknemu.network.game.in.fight.ShowCellRequest;
import fr.quatrevieux.araknemu.network.game.in.fight.ShowChallengeTargetRequest;
import fr.quatrevieux.araknemu.network.game.in.fight.TurnEnd;
import fr.quatrevieux.araknemu.network.game.in.fight.option.BlockSpectatorRequest;
import fr.quatrevieux.araknemu.network.game.in.fight.option.LockTeamRequest;
import fr.quatrevieux.araknemu.network.game.in.fight.option.NeedHelpRequest;
import fr.quatrevieux.araknemu.network.game.in.fight.option.PartyOnlyRequest;
import fr.quatrevieux.araknemu.network.game.in.game.AskExtraInfo;
import fr.quatrevieux.araknemu.network.game.in.game.CreateGameRequest;
import fr.quatrevieux.araknemu.network.game.in.game.FreeSoul;
import fr.quatrevieux.araknemu.network.game.in.game.action.GameActionAcknowledge;
import fr.quatrevieux.araknemu.network.game.in.game.action.GameActionCancel;
import fr.quatrevieux.araknemu.network.game.in.game.action.GameActionRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.AcceptGuildInvitation;
import fr.quatrevieux.araknemu.network.game.in.guild.BoostGuildCharacteristicRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.BoostGuildSpellRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.ChangeGuildMemberRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.CreateGuildRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.GuildInformationRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.GuildInvitationRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.HireTaxCollectorRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.KickGuildMemberRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.LeaveGuildCreation;
import fr.quatrevieux.araknemu.network.game.in.guild.RefuseGuildInvitation;
import fr.quatrevieux.araknemu.network.game.in.guild.RemoveTaxCollectorRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.JoinTaxCollectorDefenseRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.LeaveTaxCollectorDefenseRequest;
import fr.quatrevieux.araknemu.network.game.in.house.BuyHouse;
import fr.quatrevieux.araknemu.network.game.in.house.KickFromHouseRequest;
import fr.quatrevieux.araknemu.network.game.in.house.HouseGuildRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.TeleportToGuildHouseRequest;
import fr.quatrevieux.araknemu.network.game.in.guild.TeleportToGuildParkRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.CastrateMountRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.FreeMountRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.MountDetailsRequest;
import fr.quatrevieux.araknemu.network.game.in.mountpark.ParkMountDetailsRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.MountXpPercentRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.RenameMountRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.RideMountRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.ShedMovementRequest;
import fr.quatrevieux.araknemu.network.game.in.mount.ParkMovementRequest;
import fr.quatrevieux.araknemu.network.game.in.mountpark.RemoveMountParkItem;
import fr.quatrevieux.araknemu.network.game.in.house.LeaveHouseSale;
import fr.quatrevieux.araknemu.network.game.in.house.LeaveKeyCode;
import fr.quatrevieux.araknemu.network.game.in.house.SellHouse;
import fr.quatrevieux.araknemu.network.game.in.house.SendKeyCode;
import fr.quatrevieux.araknemu.network.game.in.info.ScreenInfo;
import fr.quatrevieux.araknemu.network.game.in.mountpark.BuyMountPark;
import fr.quatrevieux.araknemu.network.game.in.mountpark.LeaveMountParkSale;
import fr.quatrevieux.araknemu.network.game.in.mountpark.SellMountPark;
import fr.quatrevieux.araknemu.network.game.in.object.LivingItemDissociateRequest;
import fr.quatrevieux.araknemu.network.game.in.object.LivingItemFeedRequest;
import fr.quatrevieux.araknemu.network.game.in.object.LivingItemSkinRequest;
import fr.quatrevieux.araknemu.network.game.in.object.ObjectDeleteRequest;
import fr.quatrevieux.araknemu.network.game.in.object.ObjectDropRequest;
import fr.quatrevieux.araknemu.network.game.in.object.ObjectMoveRequest;
import fr.quatrevieux.araknemu.network.game.in.object.ObjectUseRequest;
import fr.quatrevieux.araknemu.network.game.in.quest.QuestListRequest;
import fr.quatrevieux.araknemu.network.game.in.quest.QuestStepRequest;
import fr.quatrevieux.araknemu.network.game.in.party.AcceptPartyInvitation;
import fr.quatrevieux.araknemu.network.game.in.party.FollowMemberRequest;
import fr.quatrevieux.araknemu.network.game.in.party.LeavePartyRequest;
import fr.quatrevieux.araknemu.network.game.in.party.LocateMembersRequest;
import fr.quatrevieux.araknemu.network.game.in.party.PartyInvitationRequest;
import fr.quatrevieux.araknemu.network.game.in.party.RefusePartyInvitation;
import fr.quatrevieux.araknemu.network.game.in.spell.SpellMove;
import fr.quatrevieux.araknemu.network.game.in.spell.SpellForget;
import fr.quatrevieux.araknemu.network.game.in.spell.SpellUpgrade;
import fr.quatrevieux.araknemu.network.game.in.waypoint.LeaveZaap;
import fr.quatrevieux.araknemu.network.game.in.waypoint.LeavePrism;
import fr.quatrevieux.araknemu.network.game.in.waypoint.LeaveZaapi;
import fr.quatrevieux.araknemu.network.game.in.waypoint.UseZaap;
import fr.quatrevieux.araknemu.network.game.in.waypoint.UsePrism;
import fr.quatrevieux.araknemu.network.game.in.waypoint.UseZaapi;

import java.util.Arrays;
import java.util.Collection;

/**
 * Parser loader for game packets
 */
public final class GameParserLoader implements ParserLoader {
    @Override
    public Collection<SinglePacketParser<?>> load() {
        return Arrays.asList(
            new LoginToken.Parser(),
            new AskCharacterList.Parser(),
            new AskRegionalVersion.Parser(),
            new AddCharacterRequest.Parser(),
            new ChoosePlayingCharacter.Parser(),
            new ClientUid.Parser(),
            new ScreenInfo.Parser(),
            new AskGift.Parser(),
            new CreateGameRequest.Parser(),
            new AskExtraInfo.Parser(),
            new FreeSoul.Parser(),
            new PvpModeRequest.Parser(),
            new ConquestBonusRequest.Parser(),
            new ConquestBalanceRequest.Parser(),
            new ConquestWorldRequest.Parser(),
            new PrismDefenseRequest.Parser(),
            new PrismFightRequest.Parser(),
            new GameActionRequest.Parser(),
            new GameActionAcknowledge.Parser(),
            new GameActionCancel.Parser(),
            new AskDate.Parser(),
            new WhoIsRequest.Parser(),
            new UseSmiley.Parser(),
            new Ping.Parser(),
            new Message.Parser(),
            new DeleteCharacterRequest.Parser(),
            new SubscribeChannels.Parser(),
            new AskRandomName.Parser(),
            new AdminCommand.Parser(),
            new ObjectMoveRequest.Parser(),
            new LivingItemDissociateRequest.Parser(),
            new LivingItemSkinRequest.Parser(),
            new LivingItemFeedRequest.Parser(),
            new AskBoost.Parser(),
            new ObjectDeleteRequest.Parser(),
            new ObjectDropRequest.Parser(),
            new ObjectUseRequest.Parser(),
            new SpellMove.Parser(),
            new SpellUpgrade.Parser(),
            new SpellForget.Parser(),
            new FighterChangePlace.Parser(),
            new FighterReady.Parser(),
            new TurnEnd.Parser(),
            new QuickPing.Parser(),
            new ListFightsRequest.Parser(),
            new AskFightDetails.Parser(),
            new KickOrLeaveRequestParser(),
            new SetOrientationRequest.Parser(),
            new CreateDialogRequest.Parser(),
            new LeaveDialogRequest.Parser(),
            new ChosenResponse.Parser(),
            new ExchangeRequest.Parser(),
            new LeaveExchangeRequest.Parser(),
            new AcceptExchangeRequest.Parser(),
            new KamasMovement.Parser(),
            new ItemsMovement.Parser(),
            new PaymentMovement.Parser(),
            new CraftPublicModeRequest.Parser(),
            new CrafterListRequest.Parser(),
            new ChangeJobOptions.Parser(),
            new MarketplaceTemplatesRequest.Parser(),
            new MarketplaceLinesRequest.Parser(),
            new MarketplaceBuyRequest.Parser(),
            new MarketplaceSearchRequest.Parser(),
            new MarketplaceAveragePriceRequest.Parser(),
            new ExchangeReady.Parser(),
            new RepeatCraftRequest.Parser(),
            new StopRepeatCraftRequest.Parser(),
            new ReplayCraftRequest.Parser(),
            new BuyRequest.Parser(),
            new SellRequest.Parser(),
            new AskMerchantMode.Parser(),
            new StartMerchantMode.Parser(),
            new AdminMove.Parser(),
            new BlockSpectatorRequest.Parser(),
            new LockTeamRequest.Parser(),
            new PartyOnlyRequest.Parser(),
            new NeedHelpRequest.Parser(),
            new ShowCellRequest.Parser(),
            new ShowChallengeTargetRequest.Parser(),
            new AcceptGuildInvitation.Parser(),
            new BoostGuildCharacteristicRequest.Parser(),
            new BoostGuildSpellRequest.Parser(),
            new ChangeGuildMemberRequest.Parser(),
            new CreateGuildRequest.Parser(),
            new GuildInformationRequest.Parser(),
            new GuildInvitationRequest.Parser(),
            new KickGuildMemberRequest.Parser(),
            new LeaveGuildCreation.Parser(),
            new UseZaap.Parser(),
            new LeaveZaap.Parser(),
            new UseZaapi.Parser(),
            new LeaveZaapi.Parser(),
            new UsePrism.Parser(),
            new LeavePrism.Parser(),
            new BuyHouse.Parser(),
            new SellHouse.Parser(),
            new LeaveHouseSale.Parser(),
            new KickFromHouseRequest.Parser(),
            new HouseGuildRequest.Parser(),
            new TeleportToGuildHouseRequest.Parser(),
            new TeleportToGuildParkRequest.Parser(),
            new MountDetailsRequest.Parser(),
            new ParkMountDetailsRequest.Parser(),
            new RideMountRequest.Parser(),
            new RenameMountRequest.Parser(),
            new MountXpPercentRequest.Parser(),
            new FreeMountRequest.Parser(),
            new CastrateMountRequest.Parser(),
            new ShedMovementRequest.Parser(),
            new ParkMovementRequest.Parser(),
            new RemoveMountParkItem.Parser(),
            new SendKeyCode.Parser(),
            new LeaveKeyCode.Parser(),
            new BuyMountPark.Parser(),
            new SellMountPark.Parser(),
            new LeaveMountParkSale.Parser(),
            new HireTaxCollectorRequest.Parser(),
            new RemoveTaxCollectorRequest.Parser(),
            new JoinTaxCollectorDefenseRequest.Parser(),
            new LeaveTaxCollectorDefenseRequest.Parser(),
            new RefuseGuildInvitation.Parser(),
            new QuestListRequest.Parser(),
            new QuestStepRequest.Parser(),
            new AskContactList.Parser(ContactType.FRIEND),
            new AskContactList.Parser(ContactType.ENEMY),
            new AddContactRequest.Parser(ContactType.FRIEND),
            new AddContactRequest.Parser(ContactType.ENEMY),
            new RemoveContactRequest.Parser(ContactType.FRIEND),
            new RemoveContactRequest.Parser(ContactType.ENEMY),
            new SetNotifyOnConnectRequest.Parser(),
            new JoinSpouseRequest.Parser(),
            new SpouseCompassRequest.Parser(),
            new PartyInvitationRequest.Parser(),
            new AcceptPartyInvitation.Parser(),
            new RefusePartyInvitation.Parser(),
            new LeavePartyRequest.Parser(),
            new FollowMemberRequest.Parser(false),
            new FollowMemberRequest.Parser(true),
            new LocateMembersRequest.Parser(),
            new SetEmoteRequest.Parser()
        );
    }
}
