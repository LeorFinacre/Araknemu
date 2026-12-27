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

package fr.quatrevieux.araknemu.data.living.repository.implementation.sql;

import fr.quatrevieux.araknemu.core.dbal.ConnectionPool;
import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.executor.LoggedQueryExecutor;
import fr.quatrevieux.araknemu.core.dbal.executor.QueryExecutor;
import fr.quatrevieux.araknemu.core.di.ContainerConfigurator;
import fr.quatrevieux.araknemu.core.di.ContainerModule;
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
import fr.quatrevieux.araknemu.data.living.repository.conquest.PrisonerRepository;
import fr.quatrevieux.araknemu.data.living.repository.conquest.PrismRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.GuildMemberRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.GuildRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.MountParkOwnerRepository;
import fr.quatrevieux.araknemu.data.living.repository.mountpark.MountParkItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.mount.MountItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.mount.MountRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.guild.TaxCollectorRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.MerchantRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerJobRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerQuestRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerSpellRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerWaypointRepository;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerStoreItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.marketplace.MarketplaceItemRepository;
import fr.quatrevieux.araknemu.data.living.transformer.ChannelsTransformer;
import fr.quatrevieux.araknemu.data.living.transformer.GuildEmblemTransformer;
import fr.quatrevieux.araknemu.data.living.transformer.GuildSpellsTransformer;
import fr.quatrevieux.araknemu.data.living.transformer.InstantTransformer;
import fr.quatrevieux.araknemu.data.living.transformer.IpAddressTransformer;
import fr.quatrevieux.araknemu.data.living.transformer.PermissionsTransformer;
import fr.quatrevieux.araknemu.data.transformer.MutableCharacteristicsTransformer;
import fr.quatrevieux.araknemu.data.world.transformer.ItemEffectsTransformer;
import org.apache.logging.log4j.LogManager;

/**
 * DI module for living repositories
 */
public final class SqlLivingRepositoriesModule implements ContainerModule {
    private final QueryExecutor executor;

    public SqlLivingRepositoriesModule(ConnectionPool connection) {
        this.executor = new LoggedQueryExecutor(
            new ConnectionPoolExecutor(connection),
            LogManager.getLogger(SqlLivingRepositoriesModule.class)
        );
    }

    @Override
    public void configure(ContainerConfigurator configurator) {
        configurator.persist(
            AccountRepository.class,
            container -> new SqlAccountRepository(
                executor,
                container.get(PermissionsTransformer.class)
            )
        );

        configurator.persist(
            PlayerRepository.class,
            container -> new SqlPlayerRepository(
                executor,
                container.get(MutableCharacteristicsTransformer.class),
                container.get(ChannelsTransformer.class),
                container.get(InstantTransformer.class)
            )
        );

        configurator.persist(
            PlayerItemRepository.class,
            container -> new SqlPlayerItemRepository(
                executor,
                container.get(ItemEffectsTransformer.class)
            )
        );

        configurator.persist(
            PlayerSpellRepository.class,
            container -> new SqlPlayerSpellRepository(executor)
        );

        configurator.persist(
            PlayerJobRepository.class,
            container -> new SqlPlayerJobRepository(executor)
        );

        configurator.persist(
            PlayerQuestRepository.class,
            container -> new SqlPlayerQuestRepository(executor, container.get(InstantTransformer.class))
        );

        configurator.persist(
            PlayerWaypointRepository.class,
            container -> new SqlPlayerWaypointRepository(executor)
        );

        configurator.persist(
            HouseOwnerRepository.class,
            container -> new SqlHouseOwnerRepository(executor)
        );

        configurator.persist(
            HouseChestStorageRepository.class,
            container -> new SqlHouseChestStorageRepository(executor)
        );

        configurator.persist(
            HouseChestItemRepository.class,
            container -> new SqlHouseChestItemRepository(
                executor,
                container.get(ItemEffectsTransformer.class)
            )
        );

        configurator.persist(
            MountParkOwnerRepository.class,
            container -> new SqlMountParkOwnerRepository(executor)
        );

        configurator.persist(
            MountParkItemRepository.class,
            container -> new SqlMountParkItemRepository(executor)
        );

        configurator.persist(
            MountRepository.class,
            container -> new SqlMountRepository(executor)
        );

        configurator.persist(
            MountItemRepository.class,
            container -> new SqlMountItemRepository(
                executor,
                container.get(ItemEffectsTransformer.class)
            )
        );

        configurator.persist(
            AccountBankRepository.class,
            container -> new SqlAccountBankRepository(executor)
        );

        configurator.persist(
            GuildRepository.class,
            container -> new SqlGuildRepository(
                executor,
                container.get(GuildEmblemTransformer.class),
                container.get(GuildSpellsTransformer.class),
                container.get(InstantTransformer.class)
            )
        );

        configurator.persist(
            GuildMemberRepository.class,
            container -> new SqlGuildMemberRepository(executor)
        );

        configurator.persist(
            TaxCollectorRepository.class,
            container -> new SqlTaxCollectorRepository(
                executor,
                container.get(InstantTransformer.class)
            )
        );

        configurator.persist(
            PrismRepository.class,
            container -> new SqlPrismRepository(
                executor,
                container.get(InstantTransformer.class)
            )
        );

        configurator.persist(
            PrisonerRepository.class,
            container -> new SqlPrisonerRepository(
                executor,
                container.get(InstantTransformer.class)
            )
        );

        configurator.persist(
            ConquestVillageOwnerRepository.class,
            container -> new SqlConquestVillageOwnerRepository(
                executor,
                container.get(InstantTransformer.class)
            )
        );

        configurator.persist(
            TaxCollectorItemRepository.class,
            container -> new SqlTaxCollectorItemRepository(
                executor,
                container.get(ItemEffectsTransformer.class)
            )
        );

        configurator.persist(
            AccountContactRepository.class,
            container -> new SqlAccountContactRepository(executor)
        );

        configurator.persist(
            BankItemRepository.class,
            container -> new SqlBankItemRepository(
                executor,
                container.get(ItemEffectsTransformer.class)
            )
        );

        configurator.persist(
            ConnectionLogRepository.class,
            container -> new SqlConnectionLogRepository(
                executor,
                container.get(InstantTransformer.class)
            )
        );

        configurator.persist(
            BanishmentRepository.class,
            container -> new SqlBanishmentRepository(
                executor,
                container.get(InstantTransformer.class)
            )
        );

        configurator.persist(
         BanIpRepository.class,
            container -> new SqlBanIpRepository(
                executor,
                container.get(IpAddressTransformer.class),
                container.get(InstantTransformer.class)
            )
        );

        configurator.persist(
            MarketplaceItemRepository.class,
            container -> new SqlMarketplaceItemRepository(
                executor,
                container.get(ItemEffectsTransformer.class),
                container.get(InstantTransformer.class)
            )
        );

        configurator.persist(
            PlayerStoreItemRepository.class,
            container -> new SqlPlayerStoreItemRepository(
                executor,
                container.get(ItemEffectsTransformer.class)
            )
        );

        configurator.persist(
            MerchantRepository.class,
            container -> new SqlMerchantRepository(executor)
        );

        configurator.persist(
            MutableCharacteristicsTransformer.class,
            container -> new MutableCharacteristicsTransformer()
        );

        configurator.persist(
            PermissionsTransformer.class,
            container -> new PermissionsTransformer()
        );

        configurator.persist(
            ChannelsTransformer.class,
            container -> new ChannelsTransformer()
        );

        configurator.persist(
            GuildEmblemTransformer.class,
            container -> new GuildEmblemTransformer()
        );

        configurator.persist(
            GuildSpellsTransformer.class,
            container -> new GuildSpellsTransformer()
        );

        configurator.persist(
            ItemEffectsTransformer.class,
            container -> new ItemEffectsTransformer()
        );

        configurator.persist(InstantTransformer.class, container -> new InstantTransformer());
        configurator.persist(IpAddressTransformer.class, container -> new IpAddressTransformer());
    }
}
