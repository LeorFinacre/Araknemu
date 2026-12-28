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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.Araknemu;
import fr.quatrevieux.araknemu.common.account.banishment.BanIpService;
import fr.quatrevieux.araknemu.common.account.banishment.BanishmentService;
import fr.quatrevieux.araknemu.common.account.banishment.network.BanIpCheck;
import fr.quatrevieux.araknemu.common.session.SessionLogService;
import fr.quatrevieux.araknemu.core.di.ContainerConfigurator;
import fr.quatrevieux.araknemu.core.di.ContainerException;
import fr.quatrevieux.araknemu.core.di.ContainerModule;
import fr.quatrevieux.araknemu.core.event.DefaultListenerAggregate;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.core.network.Server;
import fr.quatrevieux.araknemu.core.network.netty.NettyServer;
import fr.quatrevieux.araknemu.core.network.parser.AggregatePacketParser;
import fr.quatrevieux.araknemu.core.network.parser.AggregateParserLoader;
import fr.quatrevieux.araknemu.core.network.parser.DefaultDispatcher;
import fr.quatrevieux.araknemu.core.network.parser.Dispatcher;
import fr.quatrevieux.araknemu.core.network.parser.PacketParser;
import fr.quatrevieux.araknemu.core.network.parser.ParserLoader;
import fr.quatrevieux.araknemu.core.network.session.SessionConfigurator;
import fr.quatrevieux.araknemu.core.network.session.SessionFactory;
import fr.quatrevieux.araknemu.core.network.session.extension.RateLimiter;
import fr.quatrevieux.araknemu.core.network.session.extension.SessionLogger;
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.living.constraint.player.PlayerConstraints;
import fr.quatrevieux.araknemu.data.living.repository.BanIpRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountBankRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountContactRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.AccountRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.BanishmentRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.BankItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.ConnectionLogRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.HouseChestItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.HouseChestStorageRepository;
import fr.quatrevieux.araknemu.data.living.repository.account.HouseOwnerRepository;
import fr.quatrevieux.araknemu.data.living.repository.conquest.ConquestVillageOwnerRepository;
import fr.quatrevieux.araknemu.data.living.repository.conquest.PrismRepository;
import fr.quatrevieux.araknemu.data.living.repository.conquest.PrisonerRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.GuildMemberRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.GuildRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.MountParkOwnerRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorRepository;
import fr.quatrevieux.araknemu.data.living.repository.marketplace.MarketplaceItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerJobRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerQuestRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerSpellRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerWaypointRepository;
import fr.quatrevieux.araknemu.data.world.repository.SpellTemplateRepository;
import fr.quatrevieux.araknemu.data.world.repository.character.PlayerExperienceRepository;
import fr.quatrevieux.araknemu.data.world.repository.character.PlayerRaceRepository;
import fr.quatrevieux.araknemu.data.world.repository.conquest.ConquestVillageRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.HouseChestRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.HouseRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.MapTemplateRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.InteractiveObjectTemplateRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.MapTriggerRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.MountParkRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.WaypointRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.area.AreaRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.area.SubAreaRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.MarketplaceRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.MarketplaceBotPriceRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.NpcExchangeRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.NpcRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.NpcTemplateRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.QuestionRepository;
import fr.quatrevieux.araknemu.data.world.repository.environment.npc.ResponseActionRepository;
import fr.quatrevieux.araknemu.data.world.repository.fight.ChallengeTemplateRepository;
import fr.quatrevieux.araknemu.data.world.repository.item.ItemEffectTemplateRepository;
import fr.quatrevieux.araknemu.data.world.repository.item.ItemSetRepository;
import fr.quatrevieux.araknemu.data.world.repository.item.ItemGiftRepository;
import fr.quatrevieux.araknemu.data.world.repository.item.ItemTemplateRepository;
import fr.quatrevieux.araknemu.data.world.repository.item.ItemTypeRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.CraftRecipeRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobToolRepository;
import fr.quatrevieux.araknemu.data.world.repository.quest.QuestObjectiveRepository;
import fr.quatrevieux.araknemu.data.world.repository.quest.QuestRepository;
import fr.quatrevieux.araknemu.data.world.repository.quest.QuestStepRepository;
import fr.quatrevieux.araknemu.data.world.repository.monster.MonsterGroupDataRepository;
import fr.quatrevieux.araknemu.data.world.repository.monster.MonsterGroupPositionRepository;
import fr.quatrevieux.araknemu.data.world.repository.monster.MonsterRewardItemRepository;
import fr.quatrevieux.araknemu.data.world.repository.monster.MonsterRewardRepository;
import fr.quatrevieux.araknemu.data.world.repository.monster.MonsterTemplateRepository;
import fr.quatrevieux.araknemu.data.world.transformer.ItemEffectsTransformer;
import fr.quatrevieux.araknemu.game.account.AccountService;
import fr.quatrevieux.araknemu.game.account.CharactersService;
import fr.quatrevieux.araknemu.game.account.TokenService;
import fr.quatrevieux.araknemu.game.account.bank.BankService;
import fr.quatrevieux.araknemu.game.account.contact.ContactService;
import fr.quatrevieux.araknemu.game.account.contact.OnlineContacts;
import fr.quatrevieux.araknemu.game.account.generator.CamelizeName;
import fr.quatrevieux.araknemu.game.account.generator.NameCheckerGenerator;
import fr.quatrevieux.araknemu.game.account.generator.NameGenerator;
import fr.quatrevieux.araknemu.game.account.generator.SimpleNameGenerator;
import fr.quatrevieux.araknemu.game.activity.ActivityService;
import fr.quatrevieux.araknemu.game.chat.channel.AlignmentChannel;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.condition.PlayerConditions;
import fr.quatrevieux.araknemu.game.condition.PositionConditions;
import fr.quatrevieux.araknemu.game.chat.ChannelType;
import fr.quatrevieux.araknemu.game.chat.ChatService;
import fr.quatrevieux.araknemu.game.chat.channel.Channel;
import fr.quatrevieux.araknemu.game.chat.channel.FightChannel;
import fr.quatrevieux.araknemu.game.chat.channel.FightSpectatorChannel;
import fr.quatrevieux.araknemu.game.chat.channel.FightTeamChannel;
import fr.quatrevieux.araknemu.game.chat.channel.FloodGuardChannel;
import fr.quatrevieux.araknemu.game.chat.channel.GlobalChannel;
import fr.quatrevieux.araknemu.game.chat.channel.GuildChannel;
import fr.quatrevieux.araknemu.game.chat.channel.MapChannel;
import fr.quatrevieux.araknemu.game.chat.channel.NullChannel;
import fr.quatrevieux.araknemu.game.chat.channel.PartyChannel;
import fr.quatrevieux.araknemu.game.chat.channel.PrivateChannel;
import fr.quatrevieux.araknemu.game.connector.ConnectorService;
import fr.quatrevieux.araknemu.game.conquest.ConquestConditions;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.conquest.ConquestWorldViewers;
import fr.quatrevieux.araknemu.game.conquest.PrismTravelService;
import fr.quatrevieux.araknemu.game.conquest.ReplaceTerritoryGuards;
import fr.quatrevieux.araknemu.game.conquest.TerritoryBonus;
import fr.quatrevieux.araknemu.game.conquest.VillageAttackService;
import fr.quatrevieux.araknemu.game.conquest.VillageConditions;
import fr.quatrevieux.araknemu.game.conquest.VillageSkill;
import fr.quatrevieux.araknemu.game.conquest.VillageStore;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackService;
import fr.quatrevieux.araknemu.game.conquest.prison.PrisonConditions;
import fr.quatrevieux.araknemu.game.conquest.prison.PrisonService;
import fr.quatrevieux.araknemu.game.connector.RealmConnector;
import fr.quatrevieux.araknemu.game.exploration.ExplorationService;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.game.exploration.exchange.DefaultExchangeFactory;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeFactory;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.exchange.npc.NpcExchangeFactories;
import fr.quatrevieux.araknemu.game.exploration.exchange.player.PlayerExchangeFactories;
import fr.quatrevieux.araknemu.game.exploration.house.GuildHouseService;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.ChestService;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionFactory;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ExplorationActionRegistry;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.challenge.ChallengeActionsFactories;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.fight.FightActionsFactories;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.fight.PrismActionsFactories;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.fight.TaxCollectorActionsFactories;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.marriage.MarriageActionsFactories;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.object.InteractiveObjectActionsFactories;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.MoveFactory;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.validator.StopBeforeClickableCellAction;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.validator.StopBeforeInteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.validator.StopBeforeMonsterGroup;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.validator.StopOnAggressiveMonsters;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.validator.StopOnTrigger;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.validator.ValidateOverweight;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.validator.ValidateRestrictedDirections;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.validator.ValidateWalkableWithPassages;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObjectService;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Craft;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Smithmagic;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.ActivateObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.DrawWater;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.EnterHouse;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Harvest;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.LockChest;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.LockHouse;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.ManageHouseSale;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.ManageMountParkSale;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.OpenMountShed;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.condition.CheckCondition;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.emote.TeachEmote;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.spell.ForgetSpell;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.spell.LearnSpell;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.characteristic.ResetCharacteristics;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.marriage.Divorce;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.marriage.Marry;
import fr.quatrevieux.araknemu.game.fight.builder.PvpBuilderFactory;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.ApplyHonour;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.conquest.PrismRewardsGenerator;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvp.PvpRewardsGenerator;
import fr.quatrevieux.araknemu.game.fight.type.PvpType;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.game.mount.MountBreedingService;
import fr.quatrevieux.araknemu.game.mountpark.ParkItemService;
import fr.quatrevieux.araknemu.game.mountpark.ParkMountService;
import fr.quatrevieux.araknemu.data.living.repository.mountpark.MountParkItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.mount.MountItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.mount.MountRepository;
import fr.quatrevieux.araknemu.data.world.repository.mount.MountTemplateRepository;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.AddMountExperience;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.CaptureMount;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.CaptureSoul;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmMountCaptureProvider;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmSoulCaptureProvider;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmMountXpProvider;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.OpenChest;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.PickUp;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.SearchTrashCan;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.OpenCrafterBook;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.OpenZaap;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.OpenZaapi;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.SaveZaapPosition;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.ReturnToIncarnam;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Skill;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.GeolocationService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.CellLoader;
import fr.quatrevieux.araknemu.game.exploration.map.cell.CellLoaderAggregate;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.MapTriggerService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.TriggerLoader;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.ActionFactoryRegistry;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellActionFactory;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.teleport.Teleport;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.teleport.TeleportFactory;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceService;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceBot;
import fr.quatrevieux.araknemu.game.trace.GameTrace;
import fr.quatrevieux.araknemu.game.trace.SessionTrace;
import fr.quatrevieux.araknemu.game.exploration.waypoint.WaypointService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.emote.LearnEmote;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.emote.LearnEmoteFactory;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.guild.GuildCreationPedestal;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.guild.GuildCreationPedestalFactory;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.OpenPassage;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.OpenPassageFactory;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.PassageService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.prison.FreePrisoners;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.prison.FreePrisonersFactory;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.quest.FindQuestItem;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.quest.FindQuestItemFactory;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.quest.SearchWithTool;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.quest.SearchWithToolFactory;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.quest.ValidateQuestObjectiveOnCell;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.quest.UseQuestItem;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.quest.UseQuestItemFactory;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.quest.ValidateQuestObjectiveOnCellFactory;
import fr.quatrevieux.araknemu.game.exploration.npc.NpcService;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.DialogService;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.alignment.BecomeNeutral;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.alignment.AddAlignmentLevel;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.alignment.JoinAlignment;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.alignment.JoinOrder;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.alignment.LeavePrison;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.alignment.PayPrisonBail;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.exchange.DoplonTrade;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.exchange.OpenBank;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.job.LearnJob;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.object.AddObject;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.object.RemoveObject;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.fight.StartMonsterFight;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.quest.StartQuest;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.reward.ChangeEnergy;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.reward.GiveExperience;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.reward.GiveKamas;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.reward.TakeKamas;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.quest.ValidateQuestObjective;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.teleport.GoToAstrub;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.teleport.VillageTransport;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.parameter.BankCostResolver;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.parameter.GetterResolver;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.parameter.ParametersResolver;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.parameter.VariableResolver;
import fr.quatrevieux.araknemu.game.exploration.npc.exchange.NpcExchangeService;
import fr.quatrevieux.araknemu.game.exploration.npc.store.NpcStoreService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.ai.factory.AggregateAiFactory;
import fr.quatrevieux.araknemu.game.fight.ai.factory.AiFactory;
import fr.quatrevieux.araknemu.game.fight.ai.factory.AiFactoryLoader;
import fr.quatrevieux.araknemu.game.fight.ai.factory.AiNameResolver;
import fr.quatrevieux.araknemu.game.fight.ai.factory.ChainAiFactory;
import fr.quatrevieux.araknemu.game.fight.ai.factory.DoubleAiFactory;
import fr.quatrevieux.araknemu.game.fight.ai.factory.ListAiFactoryLoader;
import fr.quatrevieux.araknemu.game.fight.ai.factory.scripting.ScriptingAiLoader;
import fr.quatrevieux.araknemu.game.fight.ai.factory.type.Aggressive;
import fr.quatrevieux.araknemu.game.fight.ai.factory.type.Blocking;
import fr.quatrevieux.araknemu.game.fight.ai.factory.type.Fixed;
import fr.quatrevieux.araknemu.game.fight.ai.factory.type.Lunatic;
import fr.quatrevieux.araknemu.game.fight.ai.factory.type.Poutch;
import fr.quatrevieux.araknemu.game.fight.ai.factory.type.Runaway;
import fr.quatrevieux.araknemu.game.fight.ai.factory.type.Support;
import fr.quatrevieux.araknemu.game.fight.ai.factory.type.Tactical;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.Simulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.AddCharacteristicOnDamageSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.AddMaxSummonedCreatureSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.AlterActionPointsSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.AlterCharacteristicSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.ArmorSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.DamageOnActionPointUseSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.DamageSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.FixedCasterDamage;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.FixedDamageSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.FixedHealSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.FixedStealLifeSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.GivePercentLifeSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.HealOrMultiplyDamageSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.HealSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.InvisibilitySimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.InvokeDoubleSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.InvokeMonsterSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.KillSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.MoveBackSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.MultiplyDamageSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.PercentLifeDamageSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.PercentLifeLostDamageSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.PunishmentSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.ReflectDamageSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.RemovePointsSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.SetStateSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.SkipTurnSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.SpellReturnSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.StealCharacteristicSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.StealLifeSimulator;
import fr.quatrevieux.araknemu.game.fight.ai.simulation.effect.SwitchPositionOnAttackSimulator;
import fr.quatrevieux.araknemu.game.fight.builder.ChallengeBuilderFactory;
import fr.quatrevieux.araknemu.game.fight.builder.PvmBuilderFactory;
import fr.quatrevieux.araknemu.game.fight.builder.PrismBuilderFactory;
import fr.quatrevieux.araknemu.game.fight.builder.TaxCollectorBuilderFactory;
import fr.quatrevieux.araknemu.game.fight.castable.closeCombat.CloseCombatValidator;
import fr.quatrevieux.araknemu.game.fight.castable.effect.Element;
import fr.quatrevieux.araknemu.game.fight.castable.spell.SpellConstraintsValidator;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.AddExperience;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.AddGuildExperience;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.AddItems;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.AddKamas;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.LoseEnergy;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.LoseFeatEnergy;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.PetEatSouls;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.PetLoseLife;
import fr.quatrevieux.araknemu.game.player.pet.PetService;
import fr.quatrevieux.araknemu.data.world.repository.item.PetTemplateRepository;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.Imprison;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.OpenVillageDoor;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.ReturnToSavePosition;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.SetDead;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.SynchronizeLife;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.PvmRewardsGenerator;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.taxcollector.TaxCollectorRewardsGenerator;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmEndFightActionProvider;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmGuildXpProvider;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmItemDropProvider;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmHuntingDropProvider;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmKamasProvider;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmXpProvider;
import fr.quatrevieux.araknemu.game.fight.fighter.DefaultFighterFactory;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterFactory;
import fr.quatrevieux.araknemu.game.fight.fighter.PlayableFighter;
import fr.quatrevieux.araknemu.game.fight.module.AiModule;
import fr.quatrevieux.araknemu.game.fight.challenge.ChallengeModule;
import fr.quatrevieux.araknemu.game.fight.reconnection.FightReconnectionService;
import fr.quatrevieux.araknemu.game.fight.reconnection.ReconnectionModule;
import fr.quatrevieux.araknemu.game.fight.challenge.ChallengeRules;
import fr.quatrevieux.araknemu.game.fight.challenge.ChallengeService;
import fr.quatrevieux.araknemu.game.fight.module.CarryingModule;
import fr.quatrevieux.araknemu.game.fight.module.CommonEffectsModule;
import fr.quatrevieux.araknemu.game.fight.module.FighterInitializationModule;
import fr.quatrevieux.araknemu.game.fight.module.IndirectSpellApplyEffectsModule;
import fr.quatrevieux.araknemu.game.fight.module.LaunchedSpellsModule;
import fr.quatrevieux.araknemu.game.fight.module.MonsterInvocationModule;
import fr.quatrevieux.araknemu.game.fight.module.RaulebaqueModule;
import fr.quatrevieux.araknemu.game.fight.module.SpiritualLeashModule;
import fr.quatrevieux.araknemu.game.fight.module.StatesModule;
import fr.quatrevieux.araknemu.game.fight.spectator.DefaultSpectatorFactory;
import fr.quatrevieux.araknemu.game.fight.spectator.SpectatorFactory;
import fr.quatrevieux.araknemu.game.fight.turn.action.cast.CastFactory;
import fr.quatrevieux.araknemu.game.fight.turn.action.closeCombat.CloseCombatFactory;
import fr.quatrevieux.araknemu.game.fight.turn.action.factory.ActionsFactory;
import fr.quatrevieux.araknemu.game.fight.turn.action.factory.FightActionsFactoryRegistry;
import fr.quatrevieux.araknemu.game.fight.turn.action.move.validators.FightPathValidator;
import fr.quatrevieux.araknemu.game.fight.turn.action.move.validators.StopOnBattlefieldObjectValidator;
import fr.quatrevieux.araknemu.game.fight.turn.action.move.validators.StopOnEnemyValidator;
import fr.quatrevieux.araknemu.game.fight.turn.action.move.validators.TackleValidator;
import fr.quatrevieux.araknemu.game.fight.turn.action.util.BaseCriticalityStrategy;
import fr.quatrevieux.araknemu.game.fight.turn.action.util.CriticalityStrategy;
import fr.quatrevieux.araknemu.game.fight.type.ChallengeType;
import fr.quatrevieux.araknemu.game.fight.type.PrismType;
import fr.quatrevieux.araknemu.game.fight.type.TaxCollectorType;
import fr.quatrevieux.araknemu.game.fight.type.PvmType;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.exploration.ground.GroundItemService;
import fr.quatrevieux.araknemu.game.exploration.exchange.merchant.MerchantExchangeFactory;
import fr.quatrevieux.araknemu.game.exploration.merchant.MerchantService;
import fr.quatrevieux.araknemu.game.player.spouse.MarriageService;
import fr.quatrevieux.araknemu.game.player.spouse.SpouseJoinService;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.data.living.repository.player.MerchantRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerStoreItemRepository;
import fr.quatrevieux.araknemu.game.party.PartyMemberLocator;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttackService;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorService;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorExchangeFactory;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorRewardProvider;
import fr.quatrevieux.araknemu.game.listener.guild.SendTaxCollectorAttackNotifications;
import fr.quatrevieux.araknemu.game.handler.chat.SpamCheckAttachment;
import fr.quatrevieux.araknemu.game.handler.loader.AdminLoader;
import fr.quatrevieux.araknemu.game.handler.loader.AggregateLoader;
import fr.quatrevieux.araknemu.game.handler.loader.CommonLoader;
import fr.quatrevieux.araknemu.game.handler.loader.ExploringLoader;
import fr.quatrevieux.araknemu.game.handler.loader.ExploringOrFightingLoader;
import fr.quatrevieux.araknemu.game.handler.loader.FightingLoader;
import fr.quatrevieux.araknemu.game.handler.loader.LoggedLoader;
import fr.quatrevieux.araknemu.game.handler.loader.PlayingLoader;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.living.LivingItemService;
import fr.quatrevieux.araknemu.game.item.SuperType;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffectTemplates;
import fr.quatrevieux.araknemu.game.item.effect.mapping.EffectToCharacteristicMapping;
import fr.quatrevieux.araknemu.game.item.effect.mapping.EffectToSpecialMapping;
import fr.quatrevieux.araknemu.game.item.effect.mapping.EffectToTaxCollectorPotionMapping;
import fr.quatrevieux.araknemu.game.item.effect.mapping.EffectToUseMapping;
import fr.quatrevieux.araknemu.game.item.effect.mapping.EffectToWeaponMapping;
import fr.quatrevieux.araknemu.game.item.factory.BuffItemFactory;
import fr.quatrevieux.araknemu.game.item.factory.DefaultItemFactory;
import fr.quatrevieux.araknemu.game.item.factory.ItemFactory;
import fr.quatrevieux.araknemu.game.item.factory.ResourceFactory;
import fr.quatrevieux.araknemu.game.item.factory.UsableFactory;
import fr.quatrevieux.araknemu.game.item.factory.WeaponFactory;
import fr.quatrevieux.araknemu.game.item.factory.PetFactory;
import fr.quatrevieux.araknemu.game.item.factory.WearableFactory;
import fr.quatrevieux.araknemu.game.job.craft.CraftService;
import fr.quatrevieux.araknemu.game.item.gift.GiftService;
import fr.quatrevieux.araknemu.game.job.smithmagic.BreakingService;
import fr.quatrevieux.araknemu.game.job.smithmagic.SmithmagicService;
import fr.quatrevieux.araknemu.game.job.craft.CraftPublicModeService;
import fr.quatrevieux.araknemu.game.job.protector.ResourceProtectorService;
import fr.quatrevieux.araknemu.data.world.repository.job.ResourceProtectorRepository;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.monster.archmonster.ArchmonsterService;
import fr.quatrevieux.araknemu.game.monster.aggression.MonsterAggressionService;
import fr.quatrevieux.araknemu.game.monster.environment.MonsterEnvironmentService;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroupFactory;
import fr.quatrevieux.araknemu.game.monster.soul.SoulStoneService;
import fr.quatrevieux.araknemu.game.monster.group.generator.FixedMonsterListGenerator;
import fr.quatrevieux.araknemu.game.monster.group.generator.MonsterListGeneratorSwitch;
import fr.quatrevieux.araknemu.game.monster.group.generator.RandomMonsterListGenerator;
import fr.quatrevieux.araknemu.game.monster.reward.MonsterRewardService;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.emote.EmoteService;
import fr.quatrevieux.araknemu.game.player.alignment.AlignmentService;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import fr.quatrevieux.araknemu.game.player.incarnation.IncarnationService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryService;
import fr.quatrevieux.araknemu.game.player.race.PlayerRaceService;
import fr.quatrevieux.araknemu.game.player.spell.SpellBookService;
import fr.quatrevieux.araknemu.game.quest.QuestConditions;
import fr.quatrevieux.araknemu.game.quest.QuestRewards;
import fr.quatrevieux.araknemu.game.quest.QuestService;
import fr.quatrevieux.araknemu.game.quest.QuestSouls;
import fr.quatrevieux.araknemu.game.spell.SpellService;
import fr.quatrevieux.araknemu.game.spell.effect.SpellEffectService;
import fr.quatrevieux.araknemu.network.game.GameExceptionConfigurator;
import fr.quatrevieux.araknemu.network.game.GamePacketConfigurator;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.GameParserLoader;
import fr.quatrevieux.araknemu.network.in.CommonParserLoader;
import fr.quatrevieux.araknemu.util.ExecutorFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.MalformedURLException;
import java.util.ArrayList;
import java.time.Clock;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Module for game service
 */
public final class GameModule implements ContainerModule {
    private final Araknemu app;

    public GameModule(Araknemu app) {
        this.app = app;
    }

    @Override
    public void configure(ContainerConfigurator configurator) {
        configurator.factory(
            Logger.class,
            container -> LogManager.getLogger(GameService.class)
        );

        configurator.persist(
            GameService.class,
            container -> new GameService(
                container.get(GameConfiguration.class),
                container.get(RealmConnector.class),
                container.get(Server.class),
                container.get(Logger.class),
                container.get(ListenerAggregate.class),

                // Preload
                Arrays.asList(
                    container.get(ItemService.class),
                    container.get(SpellService.class),

                    container.get(DialogService.class),
                    container.get(NpcExchangeService.class),
                    container.get(NpcService.class),

                    container.get(MonsterRewardService.class),
                    container.get(MonsterService.class),
                    container.get(MonsterEnvironmentService.class),

                    container.get(AreaService.class),
                    container.get(ConquestService.class),
                    container.get(PrisonService.class),
                    container.get(MapTriggerService.class),
                    container.get(InteractiveObjectService.class),
                    container.get(WaypointService.class),
                    container.get(ChallengeService.class),
                    container.get(ExplorationMapService.class),

                    container.get(PlayerRaceService.class),
                    container.get(PlayerExperienceService.class),
                    container.get(GuildService.class),
                    container.get(TaxCollectorService.class),
                    container.get(HouseService.class),
                    container.get(ChestService.class),
                    container.get(MountParkService.class),
                    container.get(MountService.class),
                    container.get(ParkMountService.class),
                    container.get(MarketplaceService.class),
                    container.get(MarketplaceBot.class),

                    container.get(GameBanIpSynchronizer.class),
                    container.get(SavingService.class)
                ),

                // Subscribers
                Arrays.asList(
                    container.get(AreaService.class),
                    container.get(ExplorationMapService.class),
                    container.get(MapTriggerService.class),
                    container.get(InteractiveObjectService.class),
                    container.get(PassageService.class),
                    container.get(ChatService.class),
                    container.get(InventoryService.class),
                    container.get(SpellBookService.class),
                    container.get(IncarnationService.class),
                    container.get(LivingItemService.class),
                    container.get(ContactService.class),
                    container.get(OnlineContacts.class),
                    container.get(EmoteService.class),
                    container.get(PetService.class),
                    container.get(PlayerExperienceService.class),
                    container.get(JobService.class),
                    container.get(QuestService.class),
                    container.get(SpouseJoinService.class),
                    container.get(FightService.class),
                    container.get(ExplorationService.class),
                    container.get(NpcService.class),
                    container.get(MonsterEnvironmentService.class),
                    container.get(MonsterAggressionService.class),
                    container.get(NpcExchangeService.class),
                    container.get(ActivityService.class),
                    container.get(PlayerService.class),
                    container.get(AccountService.class),
                    container.get(GuildService.class),
                    container.get(TaxCollectorService.class),
                    container.get(HouseService.class),
                    container.get(GuildHouseService.class),
                    container.get(ChestService.class),
                    container.get(EnergyService.class),
                    container.get(AlignmentService.class),
                    container.get(ConquestService.class),
                    container.get(VillageAttackService.class),
                    container.get(ConquestWorldViewers.class),
                    new ReplaceTerritoryGuards(container.get(MonsterEnvironmentService.class)),
                    container.get(MountParkService.class),
                    container.get(MountService.class),
                    container.get(ParkMountService.class),
                    container.get(MarketplaceService.class),
                    container.get(CraftPublicModeService.class),
                    container.get(PartyService.class),
                    container.get(GroundItemService.class),
                    container.get(MerchantService.class),
                    new SendTaxCollectorAttackNotifications(container.get(ExplorationMapService.class)),
                    container.get(ShutdownService.class),
                    container.get(GameBanIpSynchronizer.class),
                    container.get(SavingService.class),
                    container.get(GameTrace.class)
                )
            )
        );

        configurator.factory(
            GameConfiguration.class,
            container -> app.configuration().module(GameConfiguration.MODULE)
        );

        configurator.factory(
            Server.class,
            container -> new NettyServer(
                container.get(SessionFactory.class),
                container.get(GameConfiguration.class).port(),
                container.get(GameConfiguration.class).inactivityTime()
            )
        );

        configurator.factory(
            SessionFactory.class,
            container -> new SessionConfigurator<>(GameSession::new)
                .add(new BanIpCheck<>(container.get(BanIpService.class)))
                .add(new RateLimiter.Configurator<>(container.get(GameConfiguration.class).packetRateLimit()))
                .add(new SessionTrace.Configurator<>(container.get(GameConfiguration.class).trace()))
                .add(new SessionLogger.Configurator<>(container.get(Logger.class)))
                .add(new GameExceptionConfigurator(container.get(Logger.class)))
                .add(new GamePacketConfigurator(
                    container.get(Dispatcher.class),
                    container.get(PacketParser.class)
                ))
        );

        configurator.factory(
            Dispatcher.class,
            container -> new DefaultDispatcher(
                new AggregateLoader(
                    new CommonLoader(),
                    new LoggedLoader(),
                    new PlayingLoader(),
                    new ExploringLoader(),
                    new AdminLoader(), // @todo should be defined into the AdminModule
                    new FightingLoader(),
                    new ExploringOrFightingLoader()
                ).load(container)
            )
        );

        configurator.factory(
            PacketParser.class,
            container ->  new AggregatePacketParser(
                new AggregateParserLoader(
                    new ParserLoader[]{
                        new CommonParserLoader(),
                        new GameParserLoader(),
                    }
                ).load()
            )
        );

        configurator.factory(
            PlayerConstraints.class,
            container -> new PlayerConstraints(
                container.get(PlayerRepository.class),
                container.get(GameConfiguration.class).player()
            )
        );

        configurator.persist(
            HouseService.class,
            container -> new HouseService(
                container.get(HouseRepository.class),
                container.get(HouseOwnerRepository.class),
                container.get(AccountService.class),
                container.get(BankService.class),
                container.get(ExplorationMapService.class),
                container.get(GameConfiguration.class),
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class),
                container.get(GuildService.class)
            )
        );

        configurator.persist(
            GuildHouseService.class,
            container -> new GuildHouseService(
                container.get(HouseService.class),
                container.get(ExplorationMapService.class),
                container.get(InteractiveObjectService.class),
                container.get(GameConfiguration.class)
            )
        );

        configurator.persist(
            ChestService.class,
            container -> new ChestService(
                container.get(HouseChestRepository.class),
                container.get(HouseChestStorageRepository.class),
                container.get(HouseChestItemRepository.class),
                container.get(HouseService.class),
                container.get(ItemService.class),
                container.get(AccountService.class),
                container.get(BankService.class),
                container.get(ExplorationMapService.class),
                container.get(GameConfiguration.class)
            )
        );

        configurator.persist(
            AlignmentService.class,
            container -> new AlignmentService()
        );

        configurator.persist(
            PetService.class,
            container -> new PetService(
                container.get(PetTemplateRepository.class),
                container.get(ItemService.class),
                Clock.systemDefaultZone()
            )
        );

        configurator.persist(
            EnergyService.class,
            container -> new EnergyService(
                container.get(GameConfiguration.class).energy(),
                container.get(ExplorationMapService.class),
                container.get(HouseService.class),
                container.get(ChestService.class),
                player -> container.get(PrisonService.class).cemetery(player)
            )
        );

        configurator.persist(
            ParkItemService.class,
            container -> new ParkItemService(
                container.get(MountParkItemRepository.class),
                container.get(MountParkService.class),
                container.get(ItemService.class),
                container.get(GameConfiguration.class)
            )
        );

        configurator.persist(
            ParkMountService.class,
            container -> new ParkMountService(
                container.get(MountService.class),
                container.get(MountRepository.class),
                container.get(PlayerRepository.class),
                container.get(MountParkRepository.class),
                container.get(ParkItemService.class),
                container.get(MountBreedingService.class),
                container.get(GameConfiguration.class)
            )
        );

        configurator.persist(
            MountBreedingService.class,
            container -> new MountBreedingService(
                container.get(MountService.class)
            )
        );

        configurator.persist(
            MountService.class,
            container -> new MountService(
                container.get(MountTemplateRepository.class),
                container.get(MountRepository.class),
                container.get(MountItemRepository.class),
                container.get(ItemTemplateRepository.class),
                container.get(ItemService.class),
                container.get(EffectToCharacteristicMapping.class),
                container.get(GameConfiguration.class)
            )
        );

        configurator.persist(
            MountParkService.class,
            container -> new MountParkService(
                container.get(MountParkRepository.class),
                container.get(MountParkOwnerRepository.class),
                container.get(GuildService.class),
                container.get(AccountService.class),
                container.get(BankService.class),
                container.get(ExplorationMapService.class),
                container.get(GameConfiguration.class)
            )
        );

        configurator.persist(
            MarketplaceService.class,
            container -> new MarketplaceService(
                container.get(MarketplaceRepository.class),
                container.get(MarketplaceItemRepository.class),
                container.get(ItemEffectsTransformer.class),
                container.get(ItemService.class),
                container.get(AccountService.class),
                container.get(BankService.class),
                container.get(PlayerService.class),
                container.get(ActivityService.class),
                container.get(GameConfiguration.class).id()
            )
        );

        configurator.persist(
            GameTrace.class,
            container -> new GameTrace(container.get(GameConfiguration.class).trace())
        );

        configurator.persist(
            MarketplaceBot.class,
            container -> new MarketplaceBot(
                container.get(MarketplaceService.class),
                container.get(MarketplaceBotPriceRepository.class),
                container.get(ItemService.class),
                container.get(GameConfiguration.class).marketplaceBot(),
                container.get(ActivityService.class),
                container.get(MonsterRewardItemRepository.class),
                container.get(JobSkillRepository.class),
                container.get(CraftRecipeRepository.class)
            )
        );

        configureServices(configurator);
    }

    private void configureServices(ContainerConfigurator configurator) {
        configurator.persist(
            ChallengeService.class,
            container -> new ChallengeService(
                container.get(ChallengeTemplateRepository.class),
                new ChallengeRules(),
                new Random(),
                container.get(GameConfiguration.class).fight().challengesCount(),
                container.get(GameConfiguration.class).fight().dungeonChallengesCount(),
                container.get(GameConfiguration.class).fight().challengesBosses()
            )
        );

        configurator.persist(
            ConnectorService.class,
            container -> new ConnectorService(
                container.get(TokenService.class),
                container.get(AccountService.class)
            )
        );

        configurator.persist(
            TokenService.class,
            container -> new TokenService()
        );

        configurator.persist(
            AccountService.class,
            container -> new AccountService(
                container.get(AccountRepository.class),
                container.get(GameConfiguration.class)
            )
        );

        configurator.persist(
            CharactersService.class,
            container -> new CharactersService(
                container.get(PlayerRepository.class),
                container.get(PlayerConstraints.class),
                container.get(PlayerRaceRepository.class),
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class),
                container.get(PlayerItemRepository.class),
                container.get(MerchantRepository.class),
                container.get(PlayerStoreItemRepository.class)
            )
        );

        configurator.persist(
            PlayerService.class,
            container -> new PlayerService(
                container.get(PlayerRepository.class),
                container.get(GameConfiguration.class),
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class),
                container.get(InventoryService.class),
                container.get(PlayerRaceService.class),
                container.get(SpellBookService.class),
                container.get(PlayerExperienceService.class),
                container.get(ContactService.class)
            )
        );

        configurator.persist(
            ContactService.class,
            container -> new ContactService(
                container.get(AccountContactRepository.class),
                container.get(AccountRepository.class),
                container.get(GameConfiguration.class).player()
            )
        );

        configurator.persist(
            OnlineContacts.class,
            container -> new OnlineContacts(
                container.get(PlayerService.class)
            )
        );

        configurator.persist(
            ExplorationService.class,
            container -> new ExplorationService(
                container.get(ExplorationMapService.class),
                container.get(GameConfiguration.class).player(),
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class)
            )
        );

        configurator.persist(
            TaxCollectorService.class,
            container -> new TaxCollectorService(
                container.get(TaxCollectorRepository.class),
                container.get(TaxCollectorItemRepository.class),
                container.get(ItemService.class),
                container.get(GuildService.class),
                container.get(ExplorationMapService.class),
                container.get(ActivityService.class),
                container.get(GameConfiguration.class)
            )
        );

        configurator.persist(
            ExplorationMapService.class,
            container -> new ExplorationMapService(
                container.get(MapTemplateRepository.class),
                container.get(FightService.class),
                container.get(AreaService.class),
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class),
                // Use proxy to fix circular reference between ExplorationMapService and MapTriggerService
                (map, cells) -> container.get(CellLoader.class).load(map, cells)
            )
        );

        configurator.persist(
            GeolocationService.class,
            container -> new GeolocationService(
                container.get(ExplorationMapService.class),
                container.get(AreaService.class),
                container.get(MapTemplateRepository.class)
            )
        );

        configurator.persist(
            CellLoader.class,
            container -> new CellLoaderAggregate(new CellLoader[] {
                new TriggerLoader(container.get(MapTriggerService.class)),
            })
        );

        configurator.persist(
            MapTriggerService.class,
            container -> new MapTriggerService(
                container.get(MapTriggerRepository.class),
                container.get(CellActionFactory.class),
                container.get(ConditionParser.class)
            )
        );

        configurator.persist(
            CellActionFactory.class,
            container -> new ActionFactoryRegistry()
                .register(Teleport.ACTION_ID, new TeleportFactory(container.get(ExplorationMapService.class)))
                .register(LearnEmote.ACTION_ID, new LearnEmoteFactory())
                .register(OpenPassage.ACTION_ID, new OpenPassageFactory(container.get(PassageService.class)))
                .register(GuildCreationPedestal.ACTION_ID, new GuildCreationPedestalFactory(container.get(GuildService.class)))
                .register(FindQuestItem.ACTION_ID, new FindQuestItemFactory(container.get(ItemService.class)))
                .register(SearchWithTool.ACTION_ID, new SearchWithToolFactory(container.get(ItemService.class)))
                .register(ValidateQuestObjectiveOnCell.ACTION_ID, new ValidateQuestObjectiveOnCellFactory(container.get(QuestService.class)))
                .register(UseQuestItem.ACTION_ID, new UseQuestItemFactory(container.get(QuestService.class)))
                .register(FreePrisoners.ACTION_ID, new FreePrisonersFactory(container.get(PassageService.class), () -> container.get(PrisonService.class), () -> container.get(ExplorationMapService.class)))
        );

        configurator.persist(
            PassageService.class,
            container -> new PassageService(ExecutorFactory.createSingleThread())
        );

        configurator.persist(
            WaypointService.class,
            container -> new WaypointService(
                container.get(WaypointRepository.class),
                container.get(PlayerWaypointRepository.class),
                container.get(MapTemplateRepository.class),
                container.get(AreaService.class),
                container.get(GameConfiguration.class).player()
            )
        );

        configurator.persist(
            InteractiveObjectService.class,
            container -> new InteractiveObjectService(
                container.get(InteractiveObjectTemplateRepository.class),
                ExecutorFactory.createSingleThread(),
                new Skill[] {
                    new DrawWater(container.get(ItemService.class), new RandomUtil()),
                    new OpenZaap(container.get(WaypointService.class), container.get(ExplorationMapService.class)),
                    new SaveZaapPosition(container.get(WaypointService.class)),
                    new ReturnToIncarnam(container.get(ExplorationMapService.class), container.get(GameConfiguration.class).player().incarnamMaxLevel()),
                    new OpenZaapi(container.get(WaypointService.class), container.get(ExplorationMapService.class)),
                    new EnterHouse(container.get(HouseService.class)),
                    new LockHouse(LockHouse.LOCK, container.get(HouseService.class)),
                    new LockHouse(LockHouse.UNLOCK, container.get(HouseService.class)),
                    new ManageHouseSale(ManageHouseSale.BUY, container.get(HouseService.class)),
                    new ManageHouseSale(ManageHouseSale.SELL, container.get(HouseService.class)),
                    new ManageHouseSale(ManageHouseSale.CHANGE_PRICE, container.get(HouseService.class)),
                    new OpenChest(container.get(ChestService.class)),
                    new PickUp(),
                    new LockChest(LockChest.LOCK, container.get(ChestService.class)),
                    new LockChest(LockChest.UNLOCK, container.get(ChestService.class)),
                    new SearchTrashCan(container.get(ChestService.class)),
                    new ActivateObject(container.get(MapTriggerService.class)),
                    new ManageMountParkSale(ManageMountParkSale.BUY, container.get(MountParkService.class)),
                    new ManageMountParkSale(ManageMountParkSale.SELL, container.get(MountParkService.class)),
                    new ManageMountParkSale(ManageMountParkSale.CHANGE_PRICE, container.get(MountParkService.class)),
                    new OpenMountShed(container.get(MountParkService.class), container.get(MountService.class), container.get(ParkMountService.class), container.get(MountBreedingService.class)),
                },
                () -> Stream.of(
                    container.get(JobService.class).harvestSkills().stream()
                        .map(skill -> (Skill) new Harvest(skill, container.get(JobService.class), container.get(ItemService.class), new RandomUtil(), container.get(ResourceProtectorService.class), container.get(GameConfiguration.class).job().rareHarvestChance(), container.get(TerritoryBonus.class)::rate)),
                    container.get(CraftService.class).skills().stream()
                        .map(skill -> {
                            final Skill craft = new Craft(skill, container.get(JobService.class), container.get(CraftService.class));

                            // The craft skills without job of a conquest village are reserved to its owner (pyrotechnic workbench)
                            return skill.jobId() == CraftService.NO_JOB ? new VillageSkill(craft, container.get(ConquestService.class)) : craft;
                        }),
                    container.get(SmithmagicService.class).skills().stream()
                        .map(skill -> (Skill) new Smithmagic(skill, container.get(JobService.class), container.get(SmithmagicService.class))),
                    Stream.of((Skill) new OpenCrafterBook(container.get(CraftPublicModeService.class)))
                ).flatMap(skills -> skills).collect(Collectors.toList())
            )
        );

        configurator.persist(
            ResourceProtectorService.class,
            container -> new ResourceProtectorService(
                container.get(ResourceProtectorRepository.class),
                container.get(MonsterService.class),
                container.get(MonsterGroupFactory.class),
                container.get(FightService.class),
                container.get(ItemService.class),
                container.get(GameConfiguration.class).activity(),
                new RandomUtil()
            )
        );

        configurator.persist(
            LivingItemService.class,
            container -> new LivingItemService(
                container.get(ItemService.class),
                Clock.systemDefaultZone()
            )
        );

        configurator.persist(
            IncarnationService.class,
            container -> new IncarnationService(
                container.get(SpellService.class),
                container.get(ItemService.class),
                () -> container.get(MountService.class)
            )
        );

        configurator.persist(
            FightReconnectionService.class,
            container -> new FightReconnectionService(
                container.get(GameConfiguration.class).fight(),
                container.get(ExplorationMapService.class),
                container.get(Logger.class)
            )
        );

        configurator.persist(
            SoulStoneService.class,
            container -> new SoulStoneService(
                container.get(ItemService.class),
                container.get(MonsterService.class),
                container.get(MonsterGroupFactory.class),
                container.get(MonsterEnvironmentService.class),
                container.get(FightService.class)
            )
        );

        configurator.persist(
            ActionFactory.class,
            container -> new ExplorationActionRegistry(
                new MoveFactory(
                    new StopBeforeClickableCellAction(container.get(MapTriggerService.class)),
                    new ValidateWalkableWithPassages(container.get(PassageService.class)),
                    new ValidateOverweight(),
                    new ValidateRestrictedDirections(),
                    new StopOnAggressiveMonsters(container.get(MonsterAggressionService.class)),
                    new StopOnTrigger(),
                    new StopBeforeMonsterGroup(),
                    new StopBeforeInteractiveObject(container.get(InteractiveObjectService.class))
                ),
                new ChallengeActionsFactories(container.get(FightService.class)),
                new MarriageActionsFactories(container.get(MarriageService.class)),
                new FightActionsFactories(
                    container.get(FightService.class),
                    container.get(FighterFactory.class),
                    container.get(SpectatorFactory.class),
                    container.get(PartyService.class)
                ),
                new TaxCollectorActionsFactories(container.get(TaxCollectorAttackService.class)),
                new PrismActionsFactories(container.get(PrismAttackService.class), container.get(PrismTravelService.class)),
                new InteractiveObjectActionsFactories(container.get(InteractiveObjectService.class))
            )
        );

        configurator.persist(
            ChatService.class,
            container -> new ChatService(
                container.get(GameConfiguration.class).chat(),
                new Channel[] {
                    new MapChannel(),
                    new GlobalChannel(ChannelType.INCARNAM, container.get(PlayerService.class)),
                    new FloodGuardChannel(
                        new GlobalChannel(ChannelType.TRADE, container.get(PlayerService.class)),
                        container.get(GameConfiguration.class).chat()
                    ),
                    new FloodGuardChannel(
                        new GlobalChannel(ChannelType.RECRUITMENT, container.get(PlayerService.class)),
                        container.get(GameConfiguration.class).chat()
                    ),
                    new GlobalChannel(
                        ChannelType.ADMIN,
                        player -> player.account().isMaster(),
                        container.get(PlayerService.class)
                    ),
                    new NullChannel(ChannelType.MEETIC),
                    new PrivateChannel(container.get(PlayerService.class)),
                    new PartyChannel(container.get(PartyService.class)),
                    new GuildChannel(container.get(GuildService.class), container.get(PlayerService.class)),
                    new AlignmentChannel(container.get(PlayerService.class)),
                    new FightChannel(),
                    new FightTeamChannel(),
                    new FightSpectatorChannel(ChannelType.FIGHT_TEAM),
                    new FightSpectatorChannel(ChannelType.MESSAGES),
                }
            )
        );

        configurator.persist(SpamCheckAttachment.Key.class, container -> new SpamCheckAttachment.Key(
            container.get(GameConfiguration.class).chat().spamCheckInterval(),
            container.get(GameConfiguration.class).chat().spamCheckMaxCount()
        ));

        configurator.persist(
            AreaService.class,
            container -> new AreaService(
                container.get(AreaRepository.class),
                container.get(SubAreaRepository.class)
            )
        );

        configurator.persist(
            ConquestService.class,
            container -> new ConquestService(
                container.get(PrismRepository.class),
                container.get(ConquestVillageRepository.class),
                container.get(ConquestVillageOwnerRepository.class),
                container.get(AreaService.class),
                container.get(PlayerService.class),
                container.get(ExplorationMapService.class),
                container.get(GameConfiguration.class),
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class)
            )
        );

        configurator.persist(
            InventoryService.class,
            container -> new InventoryService(
                container.get(PlayerItemRepository.class),
                container.get(ItemService.class)
            )
        );

        configurator.persist(
            ListenerAggregate.class,
            container -> new DefaultListenerAggregate(container.get(Logger.class))
        );

        configurator.factory(
            fr.quatrevieux.araknemu.core.event.Dispatcher.class,
            container -> container.get(ListenerAggregate.class)
        );

        configurator.persist(
            NameGenerator.class,
            container -> new NameCheckerGenerator(
                new CamelizeName(
                    new SimpleNameGenerator(
                        container.get(GameConfiguration.class).player()
                    )
                ),
                container.get(PlayerRepository.class),
                container.get(GameConfiguration.class)
            )
        );

        configurator.persist(
            ItemService.class,
            container -> new ItemService(
                container.get(ItemTemplateRepository.class),
                container.get(ItemFactory.class),
                container.get(ItemSetRepository.class),
                container.get(ItemTypeRepository.class),
                container.get(EffectToCharacteristicMapping.class),
                container.get(EffectToSpecialMapping.class),
                container.get(ItemEffectTemplates.class)
            )
        );

        configurator.persist(
            SpellService.class,
            container -> new SpellService(
                container.get(SpellTemplateRepository.class),
                container.get(SpellEffectService.class)
            )
        );

        configurator.persist(
            SpellEffectService.class,
            container -> new SpellEffectService()
        );

        configurator.persist(
            PlayerRaceService.class,
            container -> new PlayerRaceService(
                container.get(PlayerRaceRepository.class),
                container.get(SpellService.class),
                container.get(SpellEffectService.class)
            )
        );

        configurator.persist(
            SpellBookService.class,
            container -> new SpellBookService(
                container.get(PlayerSpellRepository.class),
                container.get(SpellService.class),
                container.get(PlayerRaceService.class)
            )
        );

        configurator.persist(
            JobService.class,
            container -> new JobService(
                container.get(PlayerJobRepository.class),
                container.get(JobSkillRepository.class),
                container.get(JobToolRepository.class),
                container.get(GameConfiguration.class).job().xpRate()
            )
        );

        configurator.persist(
            QuestService.class,
            container -> new QuestService(
                container.get(QuestRepository.class),
                container.get(QuestStepRepository.class),
                container.get(QuestObjectiveRepository.class),
                container.get(PlayerQuestRepository.class),
                container.get(ResponseActionRepository.class),
                container.get(ConditionParser.class),
                new QuestRewards(
                    container.get(ItemService.class),
                    container.get(SpellService.class),
                    container.get(JobService.class),
                    container.get(GameConfiguration.class).quest().xpRate()
                ),
                new QuestSouls(container.get(ItemService.class))
            )
        );

        configurator.persist(
            ConditionParser.class,
            container -> ConquestConditions.register(
                QuestConditions.register(
                    VillageConditions.register(
                        PrisonConditions.register(
                            PositionConditions.register(PlayerConditions.register(new ConditionParser(container.get(Logger.class)))),
                            () -> container.get(PrisonService.class)
                        ),
                        () -> container.get(ConquestService.class)
                    )
                ),
                () -> container.get(ConquestService.class)
            )
        );

        configurator.persist(
            CraftService.class,
            container -> new CraftService(
                container.get(CraftRecipeRepository.class),
                container.get(JobService.class),
                container.get(ItemService.class),
                new RandomUtil(),
                ExecutorFactory.createSingleThread(),
                container.get(BreakingService.class)
            )
        );

        configurator.persist(
            GiftService.class,
            container -> new GiftService(
                container.get(ItemGiftRepository.class),
                container.get(ItemService.class),
                new Random()
            )
        );

        configurator.persist(
            BreakingService.class,
            container -> new BreakingService(
                container.get(ItemService.class),
                container.get(ItemTemplateRepository.class),
                container.get(ItemEffectTemplates.class),
                new RandomUtil()
            )
        );

        configurator.persist(
            SmithmagicService.class,
            container -> new SmithmagicService(
                container.get(ItemService.class),
                container.get(JobService.class),
                new RandomUtil(),
                container.get(ItemEffectTemplates.class)
            )
        );

        configurator.persist(
            CraftPublicModeService.class,
            container -> new CraftPublicModeService(
                container.get(JobService.class),
                container.get(CraftService.class),
                container.get(InteractiveObjectService.class),
                container.get(PlayerService.class)
            )
        );

        configurator.persist(
            EmoteService.class,
            container -> new EmoteService()
        );

        configurator.persist(
            PlayerExperienceService.class,
            container -> new PlayerExperienceService(
                container.get(PlayerExperienceRepository.class),
                container.get(GameConfiguration.class).player()
            )
        );

        configurator.persist(
            PlayerStoreService.class,
            container -> new PlayerStoreService(
                container.get(PlayerStoreItemRepository.class),
                container.get(ItemService.class)
            )
        );

        configurator.persist(
            MerchantService.class,
            container -> new MerchantService(
                container.get(MerchantRepository.class),
                container.get(PlayerStoreService.class),
                container.get(GameConfiguration.class)
            )
        );

        configurator.persist(
            GroundItemService.class,
            container -> new GroundItemService(
                container.get(GameConfiguration.class).economy(),
                container.get(ActivityService.class)
            )
        );

        configurator.persist(
            PartyService.class,
            container -> new PartyService(
                container.get(GameConfiguration.class).party(),
                container.get(PartyMemberLocator.class)
            )
        );

        configurator.persist(
            PartyMemberLocator.class,
            container -> new PartyMemberLocator(container.get(ExplorationMapService.class))
        );

        configurator.persist(
            GuildService.class,
            container -> new GuildService(
                container.get(GuildRepository.class),
                container.get(GuildMemberRepository.class),
                container.get(PlayerRepository.class),
                container.get(PlayerExperienceService.class),
                container.get(GameConfiguration.class),
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class)
            )
        );

        configurator.persist(
            fr.quatrevieux.araknemu.game.fight.turn.action.move.MoveFactory.class,
            container -> new fr.quatrevieux.araknemu.game.fight.turn.action.move.MoveFactory(new FightPathValidator[] {
                new TackleValidator(),
                new StopOnEnemyValidator(),
                new StopOnBattlefieldObjectValidator(),
            })
        );

        configurator.persist(
            ActionsFactory.Factory.class,
            container -> fight -> new FightActionsFactoryRegistry(
                container.get(fr.quatrevieux.araknemu.game.fight.turn.action.move.MoveFactory.class),
                new CastFactory(
                    new SpellConstraintsValidator(fight),
                    container.get(CriticalityStrategy.class)
                ),
                new CloseCombatFactory(
                    new CloseCombatValidator(fight),
                    container.get(CriticalityStrategy.class)
                )
            )
        );

        configurator.persist(
            FightService.FightFactory.class,
            container -> (id, type, map, teams, statesFlow, executor) -> new Fight(
                id,
                type,
                map,
                teams,
                statesFlow,
                container.get(Logger.class), // @todo fight logger
                executor,
                container.get(ActionsFactory.Factory.class)
            )
        );

        configurator.persist(
            FightService.class,
            container -> new FightService(
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class),
                Arrays.asList(
                    new ChallengeBuilderFactory(
                        container.get(FighterFactory.class),
                        container.get(ChallengeType.class)
                    ),
                    new PvmBuilderFactory(
                        container.get(FighterFactory.class),
                        container.get(PvmType.class)
                    ),
                    new PvpBuilderFactory(
                        container.get(FighterFactory.class),
                        container.get(PvpType.class)
                    ),
                    new TaxCollectorBuilderFactory(
                        container.get(FighterFactory.class),
                        container.get(SpellService.class),
                        container.get(TaxCollectorType.class)
                    ),
                    new PrismBuilderFactory(
                        container.get(FighterFactory.class),
                        container.get(MonsterService.class),
                        container.get(PrismType.class)
                    )
                ),
                Arrays.asList(
                    CommonEffectsModule::new,
                    fight -> new IndirectSpellApplyEffectsModule(fight, container.get(SpellService.class)),
                    StatesModule::new,
                    RaulebaqueModule::new,
                    LaunchedSpellsModule::new,
                    fight -> new AiModule(container.get(AiFactory.class), fight, container.get(Logger.class)),
                    fight -> new MonsterInvocationModule(container.get(MonsterService.class), container.get(FighterFactory.class), fight),
                    SpiritualLeashModule::new,
                    fight -> new ChallengeModule(fight, container.get(ChallengeService.class)),
                    CarryingModule::new,
                    fight -> new FighterInitializationModule(container.get(GameConfiguration.class).fight()),
                    fight -> new ReconnectionModule(fight, container.get(FightReconnectionService.class))
                ),
                container.get(FightService.FightFactory.class),
                container.get(GameConfiguration.class).fight()
            )
        );

        configurator.persist(
            NpcService.class,
            container -> new NpcService(
                container.get(DialogService.class),
                container.get(NpcTemplateRepository.class),
                container.get(NpcRepository.class),
                Arrays.asList(
                    // The stores of the conquest villages are reserved to the owner alignment
                    new VillageStore(container.get(NpcStoreService.class), () -> container.get(ConquestService.class)),
                    container.get(NpcExchangeService.class),
                    container.get(MarketplaceService.class).provider(ExchangeType.HDV_SELL),
                    container.get(MarketplaceService.class).provider(ExchangeType.HDV_BUY)
                )
            )
        );

        configurator.persist(
            DialogService.class,
            container -> {
                final DialogService service = new DialogService(
                    container.get(QuestionRepository.class),
                    container.get(ResponseActionRepository.class),
                    new fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory[] {
                        new fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.teleport.Teleport.Factory(
                            container.get(ExplorationMapService.class)
                        ),
                        new GoToAstrub.Factory(container.get(ExplorationMapService.class)),
                        new RemoveObject.Factory(),
                        new AddObject.Factory(container.get(ItemService.class)),
                        new OpenBank.Factory(container.get(BankService.class)),
                        new StartQuest.Factory(container.get(QuestService.class)),
                        new ValidateQuestObjective.Factory(container.get(QuestService.class)),
                        new GiveExperience.Factory(),
                        new GiveKamas.Factory(),
                        new TakeKamas.Factory(),
                        new ChangeEnergy.Factory(container.get(EnergyService.class)),
                        new JoinAlignment.Factory(),
                        new JoinOrder.Factory(),
                        new AddAlignmentLevel.Factory(),
                        new BecomeNeutral.Factory(),
                        new TeachEmote.Factory(),
                        new LearnSpell.Factory(container.get(SpellService.class)),
                        new ForgetSpell.Factory(),
                        new ResetCharacteristics.Factory(container.get(GameConfiguration.class).player()),
                        new Marry.Factory(container.get(MarriageService.class)),
                        new Divorce.Factory(container.get(MarriageService.class)),
                        new CheckCondition.Factory(container.get(ConditionParser.class)),
                        new PayPrisonBail.Factory(container.get(PrisonService.class)),
                        new VillageTransport.Factory(container.get(ConquestService.class), container.get(ExplorationMapService.class)),
                        new LeavePrison.Factory(container.get(PrisonService.class)),
                        new StartMonsterFight.Factory(container.get(MonsterService.class), container.get(MonsterGroupFactory.class), container.get(FightService.class)),
                    },
                    container.get(ParametersResolver.class),
                    container.get(ConditionParser.class),
                    container.get(Logger.class)
                );

                // The job learning action can display the next question, so it needs the dialog service
                service.registerActionFactory(new LearnJob.Factory(container.get(JobService.class), service));

                // The doploons exchange displays a question when the player has not enough doploons
                service.registerActionFactory(new DoplonTrade.Factory(container.get(ItemService.class), service, container.get(GameConfiguration.class).player()));

                return service;
            }
        );

        configurator.persist(
            NpcStoreService.class,
            container -> new NpcStoreService(
                container.get(ItemService.class),
                container.get(ItemTemplateRepository.class),
                container.get(GameConfiguration.class).economy()
            )
        );

        configurator.persist(
            NpcExchangeService.class,
            container -> new NpcExchangeService(
                container.get(ItemService.class),
                container.get(NpcExchangeRepository.class),
                container.get(ItemTemplateRepository.class)
            )
        );

        configurator.persist(
            MonsterService.class,
            container -> new MonsterService(
                container.get(SpellService.class),
                container.get(MonsterRewardService.class),
                container.get(MonsterTemplateRepository.class)
            )
        );

        configurator.persist(
            MonsterEnvironmentService.class,
            container -> new MonsterEnvironmentService(
                container.get(ActivityService.class),
                container.get(FightService.class),
                container.get(MonsterGroupFactory.class),
                container.get(MonsterGroupPositionRepository.class),
                container.get(MonsterGroupDataRepository.class),
                container.get(GameConfiguration.class).activity(),
                map -> container.get(MountParkService.class).parkCells(map.id())
            )
        );

        configurator.persist(MonsterAggressionService.class, container -> new MonsterAggressionService());

        configurator.persist(
            MonsterRewardService.class,
            container -> new MonsterRewardService(
                container.get(MonsterRewardRepository.class),
                container.get(MonsterRewardItemRepository.class)
            )
        );

        configurator.persist(
            ActivityService.class,
            container -> new ActivityService(
                container.get(GameConfiguration.class).activity(),
                container.get(Logger.class) // @todo custom logger ?
            )
        );

        configurator.persist(
            BankService.class,
            container -> new BankService(
                container.get(ItemService.class),
                container.get(AccountBankRepository.class),
                container.get(BankItemRepository.class),
                container.get(GameConfiguration.class).economy()
            )
        );

        configurator.persist(
            BanishmentService.class,
            container -> new BanishmentService<>(
                container.get(BanishmentRepository.class),
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class),
                ids -> container.get(AccountService.class).getByIds(ids)
            )
        );

        configurator.persist(
            BanIpService.class,
            container -> new BanIpService<>(
                container.get(BanIpRepository.class),
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class),
                ids -> container.get(AccountService.class).getByIds(ids)
            )
        );

        configurator.persist(
            GameBanIpSynchronizer.class,
            container -> new GameBanIpSynchronizer(
                container.get(BanIpService.class),
                () -> container.get(GameService.class).sessions(),
                container.get(Logger.class),
                container.get(GameConfiguration.class).banIpRefresh()
            )
        );

        configurator.persist(
            ParametersResolver.class,
            container -> new ParametersResolver(
                new VariableResolver[] {
                    new GetterResolver("name", session -> session.player().name()),
                    new BankCostResolver(container.get(BankService.class)),
                },
                container.get(Logger.class)
            )
        );

        configurator.persist(
            FighterFactory.class,
            container -> new DefaultFighterFactory(
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class),
                container.get(IncarnationService.class)::fighterSpells
            )
        );

        configurator.persist(SpectatorFactory.class, container -> new DefaultSpectatorFactory());

        configurator.persist(
            ItemEffectTemplates.class,
            container -> new ItemEffectTemplates(() -> container.get(ItemEffectTemplateRepository.class).load())
        );
        configurator.persist(EffectToSpecialMapping.class, container -> new EffectToSpecialMapping(container.get(ItemEffectTemplates.class)));
        configurator.persist(EffectToWeaponMapping.class, container -> new EffectToWeaponMapping(container.get(ItemEffectTemplates.class)));
        configurator.persist(EffectToCharacteristicMapping.class, container -> new EffectToCharacteristicMapping(container.get(ItemEffectTemplates.class)));
        configurator.persist(EffectToUseMapping.class, container -> new EffectToUseMapping(
            container.get(ItemEffectTemplates.class),
            container.get(SpellService.class),
            () -> container.get(EnergyService.class),
            () -> container.get(JobService.class),
            () -> container.get(ExplorationMapService.class)
        ));

        configurator.persist(
            ItemFactory.class,
            container -> new DefaultItemFactory(
                new ResourceFactory(container.get(EffectToSpecialMapping.class)),
                new ResourceFactory(SuperType.QUEST, container.get(EffectToSpecialMapping.class)),
                new ResourceFactory(SuperType.LIVING_OBJECT, container.get(EffectToSpecialMapping.class)),
                new UsableFactory(
                    container.get(EffectToUseMapping.class),
                    container.get(EffectToSpecialMapping.class),
                    Collections.singletonMap(
                        EffectToTaxCollectorPotionMapping.ITEM_TYPE,
                        new EffectToTaxCollectorPotionMapping(container.get(ItemEffectTemplates.class), container.get(EffectToUseMapping.class))
                    )
                ),
                new WeaponFactory(
                    container.get(SpellEffectService.class),
                    container.get(EffectToWeaponMapping.class),
                    container.get(EffectToCharacteristicMapping.class),
                    container.get(EffectToSpecialMapping.class)
                ),
                new WearableFactory(SuperType.AMULET, container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)),
                new WearableFactory(SuperType.RING, container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)),
                new WearableFactory(SuperType.BELT, container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)),
                new WearableFactory(SuperType.BOOT, container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)),
                new WearableFactory(SuperType.SHIELD, container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)),
                new WearableFactory(SuperType.HELMET, container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)),
                new WearableFactory(SuperType.MANTLE, container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)),
                new WearableFactory(SuperType.DOFUS, container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)),
                new WearableFactory(SuperType.CAPTURE_WEAPON, container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)),
                new PetFactory(container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)),
                new BuffItemFactory(SuperType.BOOST, container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)),
                new BuffItemFactory(SuperType.BLESSING, container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class)),
                new BuffItemFactory(SuperType.CURSE, container.get(EffectToCharacteristicMapping.class), container.get(EffectToSpecialMapping.class))
            )
        );

        configurator.persist(CriticalityStrategy.class, container -> new BaseCriticalityStrategy());

        configurator.persist(
            ArchmonsterService.class,
            container -> new ArchmonsterService(
                container.get(GameConfiguration.class).activity().archmonsterChance(),
                container.get(GameConfiguration.class).activity().archmonsterMinRespawnDelay(),
                container.get(GameConfiguration.class).activity().archmonsterMaxRespawnDelay()
            )
        );

        configurator.persist(
            MonsterGroupFactory.class,
            container -> new MonsterGroupFactory(
                new MonsterListGeneratorSwitch(
                    new RandomMonsterListGenerator(container.get(MonsterService.class), container.get(ArchmonsterService.class)),
                    new FixedMonsterListGenerator(container.get(MonsterService.class), container.get(ArchmonsterService.class))
                ),
                container.get(GameConfiguration.class).activity().monsterBonusPerHour(),
                container.get(GameConfiguration.class).activity().monsterMaxBonus(),
                container.get(GameConfiguration.class).activity().monsterWonFightBonusRate()
            )
        );

        configurator.persist(
            PvmType.class,
            container -> new PvmType(
                new PvmRewardsGenerator(
                    // Issue #192 (https://github.com/Arakne/Araknemu/issues/192) : Perform SynchronizeLife before AddExperience
                    // to ensure that level up (which trigger restore life) is performed after life synchronisation
                    Arrays.asList(new SynchronizeLife(), new AddExperience(() -> container.get(IncarnationService.class)), new AddGuildExperience(), new AddMountExperience(() -> container.get(MountService.class)), new CaptureMount(() -> container.get(MountService.class)), new CaptureSoul(() -> container.get(SoulStoneService.class)), new PetEatSouls(() -> container.get(PetService.class)), new AddKamas(), new AddItems(container.get(ItemService.class), container.get(Logger.class)), new OpenVillageDoor(() -> container.get(VillageAttackService.class))),
                    Arrays.asList(new SetDead(), new LoseEnergy(() -> container.get(EnergyService.class), LoseEnergy.PVM, container.get(GameConfiguration.class).energy().lossRate()), new PetLoseLife(() -> container.get(PetService.class)), new ReturnToSavePosition()),
                    Arrays.asList(
                        new PvmXpProvider(container.get(GameConfiguration.class).fight().xpRate(), container.get(TerritoryBonus.class)::fighterRate),
                        new PvmGuildXpProvider(),
                        new PvmMountXpProvider(),
                        new PvmKamasProvider(),
                        new PvmItemDropProvider(container.get(GameConfiguration.class).fight().dropRate(), container.get(ConditionParser.class), container.get(TerritoryBonus.class)::fighterRate),
                        new PvmHuntingDropProvider(container.get(GameConfiguration.class).fight().dropRate(), container.get(ConditionParser.class), container.get(TerritoryBonus.class)::fighterRate),
                        new PvmMountCaptureProvider(PvmMountCaptureProvider.WILD_MOUNTS, container.get(GameConfiguration.class).fight().captureRate()),
                        new PvmSoulCaptureProvider(),
                        new PvmEndFightActionProvider()
                    ),
                    Arrays.asList(
                        new TaxCollectorRewardProvider(
                            () -> container.get(TaxCollectorService.class),
                            new PvmXpProvider(container.get(GameConfiguration.class).fight().xpRate()),
                            container.get(ItemService.class),
                            container.get(GameConfiguration.class).guild(),
                            container.get(GameConfiguration.class).fight().dropRate()
                        )
                    )
                ),
                container.get(GameConfiguration.class).fight()
            )
        );

        configurator.persist(
            TaxCollectorType.class,
            container -> new TaxCollectorType(
                new TaxCollectorRewardsGenerator(
                    Arrays.asList(new SynchronizeLife(), new AddKamas(), new AddGuildExperience()),
                    Arrays.asList(new SetDead(), new LoseEnergy(() -> container.get(EnergyService.class), LoseEnergy.TAX_COLLECTOR, container.get(GameConfiguration.class).energy().lossRate()), new PetLoseLife(() -> container.get(PetService.class)), new ReturnToSavePosition()),
                    Collections.singletonList(new SynchronizeLife()),
                    Collections.singletonList(new SynchronizeLife()),
                    container.get(Logger.class)
                ),
                container.get(GameConfiguration.class).fight(),
                container.get(GameConfiguration.class).guild()
            )
        );

        configurator.persist(
            PrismType.class,
            container -> new PrismType(
                new PrismRewardsGenerator(
                    Arrays.asList(new SynchronizeLife(), new ApplyHonour()),
                    Arrays.asList(new SetDead(), new ApplyHonour(), new LoseFeatEnergy(() -> container.get(EnergyService.class)), new PetLoseLife(() -> container.get(PetService.class)), new Imprison(() -> container.get(PrisonService.class), PrisonService::prismFightPrison))
                ),
                container.get(GameConfiguration.class).fight(),
                container.get(GameConfiguration.class).conquest()
            )
        );

        configurator.persist(
            VillageAttackService.class,
            container -> new VillageAttackService(
                container.get(ConquestService.class),
                container.get(PlayerService.class),
                container.get(ExplorationMapService.class),
                ExecutorFactory.createSingleThread(),
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class)
            )
        );

        configurator.persist(
            PrisonService.class,
            container -> new PrisonService(
                container.get(PrisonerRepository.class),
                container.get(ExplorationMapService.class),
                container.get(ConquestService.class),
                Clock.systemDefaultZone()
            )
        );

        configurator.persist(
            PrismTravelService.class,
            container -> new PrismTravelService(
                container.get(ConquestService.class),
                container.get(AreaService.class),
                container.get(ExplorationMapService.class)
            )
        );

        configurator.persist(
            ConquestWorldViewers.class,
            container -> new ConquestWorldViewers(() -> container.get(ConquestService.class), () -> container.get(PrismAttackService.class), container.get(PlayerService.class))
        );

        configurator.persist(
            TerritoryBonus.class,
            container -> new TerritoryBonus(() -> container.get(ConquestService.class), () -> container.get(ExplorationMapService.class))
        );

        configurator.persist(
            PrismAttackService.class,
            container -> new PrismAttackService(
                container.get(ConquestService.class),
                container.get(FightService.class),
                container.get(FighterFactory.class),
                container.get(PlayerService.class),
                container.get(ExplorationMapService.class),
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class),
                container.get(GameConfiguration.class).conquest(),
                container.get(Logger.class),
                ExecutorFactory.createSingleThread()
            )
        );

        configurator.persist(
            TaxCollectorAttackService.class,
            container -> new TaxCollectorAttackService(
                container.get(TaxCollectorService.class),
                container.get(FightService.class),
                container.get(FighterFactory.class),
                container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class),
                container.get(GameConfiguration.class).guild(),
                container.get(Logger.class)
            )
        );

        configurator.persist(
            MarriageService.class,
            container -> new MarriageService(
                container.get(PlayerService.class),
                container.get(PlayerRepository.class)
            )
        );

        configurator.persist(
            SpouseJoinService.class,
            container -> new SpouseJoinService(
                container.get(MarriageService.class),
                container.get(PartyMemberLocator.class)
            )
        );

        configurator.persist(
            ChallengeType.class,
            container -> new ChallengeType(container.get(GameConfiguration.class).fight())
        );

        configurator.persist(
            PvpType.class,
            container -> new PvpType(
                new PvpRewardsGenerator(
                    Arrays.asList(new SynchronizeLife(), new ApplyHonour()),
                    // The losers return to their save position to avoid being aggressed again and again
                    Arrays.asList(new SetDead(), new ApplyHonour(), new LoseFeatEnergy(() -> container.get(EnergyService.class)), new PetLoseLife(() -> container.get(PetService.class)), new Imprison(() -> container.get(PrisonService.class), PrisonService::aggressionPrison))
                ),
                container.get(GameConfiguration.class).fight()
            )
        );

        configurator.persist(
            AiFactory.class,
            container -> new ChainAiFactory(
                container.get(AggregateAiFactory.class),
                container.get(DoubleAiFactory.class)
            )
        );

        // @todo Move to "FightModule"
        configurator.persist(Simulator.class, container -> {
            final Simulator simulator = new Simulator(container.get(CriticalityStrategy.class));

            simulator.register(91, new StealLifeSimulator(simulator, Element.WATER));
            simulator.register(92, new StealLifeSimulator(simulator, Element.EARTH));
            simulator.register(93, new StealLifeSimulator(simulator, Element.AIR));
            simulator.register(94, new StealLifeSimulator(simulator, Element.FIRE));
            simulator.register(95, new StealLifeSimulator(simulator, Element.NEUTRAL));

            simulator.register(96,  new DamageSimulator(simulator, Element.WATER));
            simulator.register(97,  new DamageSimulator(simulator, Element.EARTH));
            simulator.register(98,  new DamageSimulator(simulator, Element.AIR));
            simulator.register(99,  new DamageSimulator(simulator, Element.FIRE));
            simulator.register(100, new DamageSimulator(simulator, Element.NEUTRAL));

            simulator.register(85, new PercentLifeDamageSimulator(simulator, Element.WATER));
            simulator.register(86, new PercentLifeDamageSimulator(simulator, Element.EARTH));
            simulator.register(87, new PercentLifeDamageSimulator(simulator, Element.AIR));
            simulator.register(88, new PercentLifeDamageSimulator(simulator, Element.FIRE));
            simulator.register(89, new PercentLifeDamageSimulator(simulator, Element.NEUTRAL));
            simulator.register(671, new PercentLifeDamageSimulator(simulator, Element.NEUTRAL)); // The actual effect is applied as "indirect damage" but it works mostly like a simple percent life damage.

            simulator.register(276, new PercentLifeLostDamageSimulator(simulator, Element.EARTH));
            simulator.register(279, new PercentLifeLostDamageSimulator(simulator, Element.NEUTRAL));

            simulator.register(82, new FixedStealLifeSimulator());
            simulator.register(131, new DamageOnActionPointUseSimulator());
            simulator.register(144, new FixedDamageSimulator());
            simulator.register(672, new PunishmentSimulator());

            simulator.register(141, new KillSimulator());

            // AP
            simulator.register(111, new AlterActionPointsSimulator(200));
            simulator.register(120, new AlterActionPointsSimulator(200));
            simulator.register(168, new AlterActionPointsSimulator(-200));
            simulator.register(101, new RemovePointsSimulator(Characteristic.ACTION_POINT, Characteristic.RESISTANCE_ACTION_POINT, 200));

            // MP
            simulator.register(78,  new AlterCharacteristicSimulator(200));
            simulator.register(128, new AlterCharacteristicSimulator(200));
            simulator.register(169, new AlterCharacteristicSimulator(-200));
            simulator.register(127, new RemovePointsSimulator(Characteristic.MOVEMENT_POINT, Characteristic.RESISTANCE_MOVEMENT_POINT, 200));

            // Characteristics boost
            simulator.register(110, new AlterCharacteristicSimulator()); // vitality
            simulator.register(112, new AlterCharacteristicSimulator(10)); // damage
            simulator.register(115, new AlterCharacteristicSimulator(5)); // critical
            simulator.register(117, new AlterCharacteristicSimulator(5)); // sight
            simulator.register(118, new AlterCharacteristicSimulator()); // strength
            simulator.register(119, new AlterCharacteristicSimulator()); // agility
            simulator.register(122, new AlterCharacteristicSimulator(-5)); // Fail malus
            simulator.register(123, new AlterCharacteristicSimulator()); // luck
            simulator.register(124, new AlterCharacteristicSimulator()); // wisdom
            simulator.register(125, new AlterCharacteristicSimulator()); // vitality
            simulator.register(126, new AlterCharacteristicSimulator()); // intelligence
            simulator.register(138, new AlterCharacteristicSimulator(2)); // percent damage
            simulator.register(176, new AlterCharacteristicSimulator(20)); // discernment
            simulator.register(178, new AlterCharacteristicSimulator(8)); // heal
            simulator.register(182, new AddMaxSummonedCreatureSimulator(10)); // summoned creature
            simulator.register(210, new AlterCharacteristicSimulator(5)); // %res earth
            simulator.register(211, new AlterCharacteristicSimulator(5)); // %res water
            simulator.register(212, new AlterCharacteristicSimulator(5)); // %res air
            simulator.register(213, new AlterCharacteristicSimulator(5)); // %res fire
            simulator.register(214, new AlterCharacteristicSimulator(5)); // %res neutral
            simulator.register(606, new AlterCharacteristicSimulator()); // Wisdom not dispellable
            simulator.register(607, new AlterCharacteristicSimulator()); // Strength not dispellable
            simulator.register(608, new AlterCharacteristicSimulator()); // Luck not dispellable
            simulator.register(609, new AlterCharacteristicSimulator()); // Agility not dispellable
            simulator.register(610, new AlterCharacteristicSimulator()); // Vitality not dispellable
            simulator.register(611, new AlterCharacteristicSimulator()); // Intelligence not dispellable

            // Characteristics malus
            simulator.register(116, new AlterCharacteristicSimulator(-5)); // sight malus
            simulator.register(145, new AlterCharacteristicSimulator(-10)); // -damage
            simulator.register(152, new AlterCharacteristicSimulator(-1)); // -luck
            simulator.register(153, new AlterCharacteristicSimulator(-1)); // -vitality
            simulator.register(154, new AlterCharacteristicSimulator(-1)); // -agility
            simulator.register(155, new AlterCharacteristicSimulator(-1)); // -intelligence
            simulator.register(156, new AlterCharacteristicSimulator(-1)); // -wisdom
            simulator.register(157, new AlterCharacteristicSimulator(-1)); // -strength
            simulator.register(171, new AlterCharacteristicSimulator(-5)); // -critical
            simulator.register(179, new AlterCharacteristicSimulator(-8)); // -heal
            simulator.register(186, new AlterCharacteristicSimulator(-2)); // -percent damage
            simulator.register(215, new AlterCharacteristicSimulator(5)); // - %res earth
            simulator.register(216, new AlterCharacteristicSimulator(5)); // - %res water
            simulator.register(217, new AlterCharacteristicSimulator(5)); // - %res air
            simulator.register(218, new AlterCharacteristicSimulator(5)); // - %res fire
            simulator.register(219, new AlterCharacteristicSimulator(5)); // - %res neutral

            // Steal characteristics
            simulator.register(267, new StealCharacteristicSimulator()); // vitality
            simulator.register(268, new StealCharacteristicSimulator()); // agility
            simulator.register(269, new StealCharacteristicSimulator()); // intelligence
            simulator.register(271, new StealCharacteristicSimulator()); // strength
            simulator.register(320, new StealCharacteristicSimulator(5)); // sight

            // Armors
            simulator.registerEffectAndBuff(105, new ArmorSimulator());
            simulator.registerEffectAndBuff(106, new SpellReturnSimulator(20));
            simulator.registerEffectAndBuff(107, new ReflectDamageSimulator(5));
            simulator.registerEffectAndBuff(265, new ArmorSimulator());

            // Heal
            simulator.register(90, new GivePercentLifeSimulator());
            simulator.register(108, new HealSimulator());
            simulator.register(143, new FixedHealSimulator());

            // Misc
            simulator.register(950, new SetStateSimulator()
                .state(50, -500) // Altruiste
            );
            simulator.register(109, new FixedCasterDamage());
            simulator.register(114, new MultiplyDamageSimulator(300));
            simulator.register(180, new InvokeDoubleSimulator());
            simulator.register(181, new InvokeMonsterSimulator(container.get(MonsterService.class), simulator));
            simulator.register(405, new InvokeMonsterSimulator(container.get(MonsterService.class), simulator));
            simulator.register(5, new MoveBackSimulator());
            simulator.register(765, new SwitchPositionOnAttackSimulator());
            simulator.register(79, new HealOrMultiplyDamageSimulator(100));
            simulator.register(140, new SkipTurnSimulator(1000));
            simulator.register(150, new InvisibilitySimulator(100));
            simulator.register(788, new AddCharacteristicOnDamageSimulator(0.75));

            return simulator;
        });

        configurator.persist(
            ScriptingAiLoader.class,
            container -> {
                try {
                    return new ScriptingAiLoader(
                        container.get(GameConfiguration.class).fight().scriptsPath(),
                        container.instantiator(),
                        container.get(Logger.class), // @todo fight logger
                        container.get(GameConfiguration.class).fight().scriptsHotReload()
                    );
                } catch (MalformedURLException e) {
                    throw new ContainerException(e);
                }
            }
        );

        configurator.persist(
            ListAiFactoryLoader.class,
            container -> {
                final Simulator simulator = container.get(Simulator.class);

                return new ListAiFactoryLoader<>(
                    new Aggressive(simulator),
                    new Runaway(simulator),
                    new Support(simulator),
                    new Tactical(simulator),
                    new Fixed(simulator),
                    new Blocking(),
                    new Lunatic(simulator),
                    new Poutch()
                );
            }
        );

        configurator.persist(
            AggregateAiFactory.class,
            container -> {
                final Collection<AiFactoryLoader<PlayableFighter>> loaders = new ArrayList<>();
                loaders.add(container.get(ListAiFactoryLoader.class));

                if (container.get(GameConfiguration.class).fight().scriptsEnabled()) {
                    loaders.add(container.get(ScriptingAiLoader.class));
                }

                return new AggregateAiFactory<PlayableFighter>(
                    loaders,
                    new AiNameResolver(),
                    "AGGRESSIVE" // Fallback for the unknown AI types
                );
            }
        );

        configurator.persist(
            DoubleAiFactory.class,
            container -> new DoubleAiFactory(new Blocking())
        );

        configurator.persist(ExchangeFactory.class, container -> new DefaultExchangeFactory(
            new PlayerExchangeFactories(),
            new NpcExchangeFactories(),
            new TaxCollectorExchangeFactory(container.get(TaxCollectorService.class)),
            new MerchantExchangeFactory()
        ));

        configurator.persist(ShutdownService.class, container -> new ShutdownService(
            app,
            container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class),
            container.get(GameConfiguration.class)
        ));

        configurator.persist(SessionLogService.class, container -> new SessionLogService(
            container.get(ConnectionLogRepository.class)
        ));

        configurator.persist(SavingService.class, container -> new SavingService(
            container.get(PlayerService.class),
            container.get(GameConfiguration.class),
            container.get(fr.quatrevieux.araknemu.core.event.Dispatcher.class)
        ));
    }
}
