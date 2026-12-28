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
import fr.quatrevieux.araknemu.game.fight.reconnection.FightReconnectionService;
import fr.quatrevieux.araknemu.game.account.contact.OnlineContacts;
import fr.quatrevieux.araknemu.game.chat.ChatService;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.conquest.ConquestWorldViewers;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackService;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.house.GuildHouseService;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.mountpark.ParkMountService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationService;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttackService;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorService;
import fr.quatrevieux.araknemu.game.handler.alignment.SendConquestBalance;
import fr.quatrevieux.araknemu.game.handler.alignment.SendConquestBonus;
import fr.quatrevieux.araknemu.game.handler.alignment.ManagePrismDefense;
import fr.quatrevieux.araknemu.game.handler.alignment.SendConquestWorld;
import fr.quatrevieux.araknemu.game.handler.alignment.SendPrismDefense;
import fr.quatrevieux.araknemu.game.handler.quest.SendQuestList;
import fr.quatrevieux.araknemu.game.handler.quest.SendQuestStep;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.item.living.LivingItemService;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.handler.EnsureFightingOrSpectator;
import fr.quatrevieux.araknemu.game.handler.EnsureInactiveFight;
import fr.quatrevieux.araknemu.game.handler.account.BoostCharacteristic;
import fr.quatrevieux.araknemu.game.handler.basic.WhoIs;
import fr.quatrevieux.araknemu.game.handler.chat.SaveSubscription;
import fr.quatrevieux.araknemu.game.handler.chat.SendMessage;
import fr.quatrevieux.araknemu.game.handler.chat.SpamCheckAttachment;
import fr.quatrevieux.araknemu.game.handler.contact.AddContact;
import fr.quatrevieux.araknemu.game.handler.contact.RemoveContact;
import fr.quatrevieux.araknemu.game.handler.contact.SendContactList;
import fr.quatrevieux.araknemu.game.handler.contact.FollowSpouse;
import fr.quatrevieux.araknemu.game.handler.contact.SetNotifyOnConnect;
import fr.quatrevieux.araknemu.game.handler.fight.LeaveFight;
import fr.quatrevieux.araknemu.game.handler.fight.LeaveSpectatorFight;
import fr.quatrevieux.araknemu.game.handler.game.CreateGame;
import fr.quatrevieux.araknemu.game.handler.guild.BoostGuildCharacteristic;
import fr.quatrevieux.araknemu.game.handler.guild.BoostGuildSpell;
import fr.quatrevieux.araknemu.game.handler.guild.ChangeGuildMember;
import fr.quatrevieux.araknemu.game.handler.guild.KickGuildMember;
import fr.quatrevieux.araknemu.game.handler.guild.SendGuildInformation;
import fr.quatrevieux.araknemu.game.handler.guild.JoinTaxCollectorDefense;
import fr.quatrevieux.araknemu.game.handler.guild.LeaveTaxCollectorDefense;
import fr.quatrevieux.araknemu.game.handler.party.FollowMember;
import fr.quatrevieux.araknemu.game.handler.party.LeaveParty;
import fr.quatrevieux.araknemu.game.handler.party.LocateMembers;
import fr.quatrevieux.araknemu.game.party.PartyMemberLocator;
import fr.quatrevieux.araknemu.game.handler.object.ChangeLivingItemSkin;
import fr.quatrevieux.araknemu.game.handler.object.DissociateLivingItem;
import fr.quatrevieux.araknemu.game.handler.object.FeedLivingItem;
import fr.quatrevieux.araknemu.game.handler.object.MoveObject;
import fr.quatrevieux.araknemu.game.handler.object.RemoveObject;
import fr.quatrevieux.araknemu.game.handler.spell.MoveSpell;
import fr.quatrevieux.araknemu.game.handler.job.SetJobOptions;
import fr.quatrevieux.araknemu.game.handler.spell.UpgradeSpell;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.job.craft.CraftPublicModeService;
import fr.quatrevieux.araknemu.game.player.spouse.MarriageService;
import fr.quatrevieux.araknemu.game.player.spouse.SpouseJoinService;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.game.player.pet.PetService;

/**
 * Loader for playing packets
 */
public final class PlayingLoader implements Loader {
    @Override
    @SuppressWarnings("unchecked")
    public PacketHandler<GameSession, ?>[] load(Container container) throws ContainerException {
        return new PacketHandler[] {
            new SetJobOptions(container.get(JobService.class), container.get(CraftPublicModeService.class)),
            new CreateGame(
                container.get(ExplorationService.class),
                container.get(FightReconnectionService.class)
            ),
            new SendMessage(
                container.get(ChatService.class),
                container.get(SpamCheckAttachment.Key.class)
            ),
            new SaveSubscription(),
            new EnsureInactiveFight<>(new MoveObject(container.get(PetService.class), container.get(LivingItemService.class))),
            new EnsureInactiveFight<>(new DissociateLivingItem(container.get(LivingItemService.class))),
            new EnsureInactiveFight<>(new ChangeLivingItemSkin(container.get(LivingItemService.class))),
            new EnsureInactiveFight<>(new FeedLivingItem(container.get(LivingItemService.class))),
            new EnsureInactiveFight<>(new RemoveObject()),
            new EnsureInactiveFight<>(new BoostCharacteristic()),
            new EnsureInactiveFight<>(new UpgradeSpell()),
            new MoveSpell(),
            new EnsureFightingOrSpectator(new LeaveFight(), new LeaveSpectatorFight()), // @todo ? how to handle this case
            new SendGuildInformation(container.get(TaxCollectorService.class), container.get(MountParkService.class), container.get(GuildHouseService.class), container.get(ParkMountService.class)),
            new KickGuildMember(),
            new ChangeGuildMember(),
            new BoostGuildCharacteristic(container.get(TaxCollectorService.class)),
            new BoostGuildSpell(container.get(TaxCollectorService.class)),
            new JoinTaxCollectorDefense(container.get(TaxCollectorService.class), container.get(TaxCollectorAttackService.class)),
            new LeaveTaxCollectorDefense(container.get(TaxCollectorService.class), container.get(TaxCollectorAttackService.class)),
            new SendQuestList(),
            new SendConquestBonus(container.get(ConquestService.class)),
            new SendConquestBalance(container.get(ConquestService.class), container.get(ExplorationMapService.class)),
            new SendConquestWorld(container.get(ConquestWorldViewers.class)),
            new SendPrismDefense(container.get(PrismAttackService.class)),
            new ManagePrismDefense(container.get(PrismAttackService.class)),
            new SendQuestStep(container.get(QuestService.class)),
            new SendContactList(container.get(OnlineContacts.class), container.get(MarriageService.class), container.get(SpouseJoinService.class)),
            new AddContact(container.get(OnlineContacts.class)),
            new RemoveContact(container.get(OnlineContacts.class)),
            new SetNotifyOnConnect(),
            new FollowSpouse(container.get(SpouseJoinService.class)),
            new LeaveParty(container.get(PartyService.class)),
            new FollowMember(container.get(PartyService.class)),
            new LocateMembers(container.get(PartyService.class), container.get(PartyMemberLocator.class)),
            new WhoIs(container.get(PlayerService.class), container.get(ExplorationMapService.class)),
        };
    }
}
