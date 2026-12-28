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

package fr.quatrevieux.araknemu.game.exploration.merchant;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.living.entity.player.Merchant;
import fr.quatrevieux.araknemu.data.living.repository.player.MerchantRepository;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.account.event.PlayerDeleted;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.listener.player.merchant.StopMerchantMode;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.alignment.DishonorSanction;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.sprite.SpriteInfo;
import fr.quatrevieux.araknemu.game.player.store.PlayerStore;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handle the merchant mode : the character of a disconnected player stays on the map to sell the items of its store
 */
public final class MerchantService implements EventsSubscriber {
    private final MerchantRepository repository;
    private final PlayerStoreService storeService;
    private final GameConfiguration configuration;

    /**
     * Merchants displayed on loaded maps, indexed by player id
     */
    private final Map<Integer, GameMerchant> merchants = new ConcurrentHashMap<>();

    public MerchantService(MerchantRepository repository, PlayerStoreService storeService, GameConfiguration configuration) {
        this.repository = repository;
        this.storeService = storeService;
        this.configuration = configuration;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<MapLoaded>() {
                @Override
                public void on(MapLoaded event) {
                    load(event.map());
                }

                @Override
                public Class<MapLoaded> event() {
                    return MapLoaded.class;
                }
            },
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    event.player().dispatcher().add(new StopMerchantMode(MerchantService.this, event.player()));
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
            new Listener<PlayerDeleted>() {
                @Override
                public void on(PlayerDeleted event) {
                    removeDeletedCharacter(event.character().id());
                }

                @Override
                public Class<PlayerDeleted> event() {
                    return PlayerDeleted.class;
                }
            },
        };
    }

    /**
     * Get the merchant of the player displayed on a loaded map
     *
     * @return The merchant, or null if the player is not a merchant, or if its map is not loaded
     */
    public @Nullable GameMerchant get(int playerId) {
        return merchants.get(playerId);
    }

    /**
     * Get the maximum number of merchants on a map
     */
    public int maxMerchantsPerMap() {
        return configuration.economy().maxMerchantsPerMap();
    }

    /**
     * Compute the tax to pay to start the merchant mode
     */
    public @NonNegative long tax(PlayerStore store) {
        return Asserter.castNonNegative(Math.max(0L, (long) Math.ceil(store.totalPrice() * configuration.economy().merchantTaxRate())));
    }

    /**
     * Check if the player can start the merchant mode, and load its store
     *
     * @return The store of the player
     *
     * @throws MerchantModeException When the merchant mode cannot be started
     */
    public PlayerStore prepare(ExplorationPlayer player) {
        final ExplorationMap map = player.map();

        if (map == null || !player.player().restrictions().canBeMerchant() || repository.has(new Merchant(player.id()))) {
            throw new MerchantModeException(MerchantModeException.Reason.NOT_ALLOWED);
        }

        if (player.player().properties().alignment().sanctioned(DishonorSanction.MERCHANT_MODE)) {
            throw new MerchantModeException(MerchantModeException.Reason.DISHONORED);
        }

        final PlayerStore store = storeService.load(player.id());

        if (store.isEmpty()) {
            throw new MerchantModeException(MerchantModeException.Reason.EMPTY_STORE);
        }

        int count = 0;

        for (ExplorationCreature creature : map.creatures()) {
            if (creature instanceof GameMerchant) {
                ++count;

                if (creature.cell().id() == player.cell().id()) {
                    throw new MerchantModeException(MerchantModeException.Reason.NOT_ALLOWED);
                }
            }
        }

        if (count >= maxMerchantsPerMap()) {
            throw new MerchantModeException(MerchantModeException.Reason.TOO_MANY_MERCHANTS);
        }

        if (tax(store) > player.inventory().kamas()) {
            throw new MerchantModeException(MerchantModeException.Reason.NOT_ENOUGH_KAMAS);
        }

        return store;
    }

    /**
     * Start the merchant mode : the tax is payed, and the merchant is displayed on the map
     * The session of the player must be closed after this call
     *
     * @return The payed tax
     *
     * @throws MerchantModeException When the merchant mode cannot be started
     */
    public synchronized @NonNegative long start(ExplorationPlayer player) {
        final PlayerStore store = prepare(player);
        final ExplorationMap map = player.map();
        final long tax = tax(store);

        if (map == null) {
            throw new MerchantModeException(MerchantModeException.Reason.NOT_ALLOWED);
        }

        // Save the merchant before paying the tax : nothing is payed if the merchant cannot be saved
        final Merchant entity = repository.add(createEntity(player));

        if (tax > 0) {
            player.inventory().removeKamas(tax);
        }

        player.player().save();

        final GameMerchant merchant = new GameMerchant(this, repository, entity, store);

        merchants.put(entity.playerId(), merchant);
        merchant.join(map);

        return tax;
    }

    /**
     * Stop the merchant mode of the player, if enabled
     * The merchant is removed from the map, and the earned kamas are given to the player
     *
     * @param player The connected player
     */
    public void stop(GamePlayer player) {
        final GameMerchant active = merchants.remove(player.id());
        final Merchant entity;

        if (active != null) {
            entity = active.close();
        } else {
            final Merchant key = new Merchant(player.id());

            if (!repository.has(key)) {
                return;
            }

            entity = repository.get(key);
        }

        repository.delete(entity);

        final long earnedKamas = entity.earnedKamas();

        if (earnedKamas > 0) {
            player.inventory().addKamas(earnedKamas);
            player.save();
            player.send(Information.kamasEarned(earnedKamas));
        }
    }

    /**
     * Stop the merchant mode of a deleted character
     * The merchant is removed from the map, but the store items are kept, like the inventory items
     *
     * @param playerId The deleted character id
     */
    public void removeDeletedCharacter(int playerId) {
        final GameMerchant active = merchants.remove(playerId);

        if (active != null) {
            active.close();
        }

        repository.delete(new Merchant(playerId));
    }

    /**
     * Remove a merchant from the map, keeping its earned kamas until the next login
     */
    void remove(GameMerchant merchant) {
        merchants.remove(merchant.playerId(), merchant);
        merchant.close();
    }

    /**
     * Display the merchants of the map
     */
    private void load(ExplorationMap map) {
        for (Merchant entity : repository.byMap(configuration.id(), map.id())) {
            if (merchants.containsKey(entity.playerId())) {
                continue;
            }

            final PlayerStore store = storeService.load(entity.playerId());

            if (store.isEmpty()) {
                continue;
            }

            final GameMerchant merchant = new GameMerchant(this, repository, entity, store);

            merchants.put(entity.playerId(), merchant);
            merchant.join(map);
        }
    }

    /**
     * Save the sprite properties of the player
     */
    private Merchant createEntity(ExplorationPlayer player) {
        final SpriteInfo spriteInfo = player.player().spriteInfo();
        final GameGuildMember guildMember = player.player().guildMember();
        String guildName = "";
        String guildEmblem = "";

        if (guildMember != null) {
            final GameGuild guild = guildMember.guild();
            final GuildEmblem emblem = guild.emblem();

            guildName = guild.name();
            guildEmblem = Integer.toString(emblem.backgroundId(), 36) + ","
                + Integer.toString(emblem.backgroundColor(), 36) + ","
                + Integer.toString(emblem.symbolId(), 36) + ","
                + Integer.toString(emblem.symbolColor(), 36)
            ;
        }

        return new Merchant(
            player.id(),
            configuration.id(),
            player.position(),
            player.orientation(),
            spriteInfo.name(),
            spriteInfo.gfxId(),
            spriteInfo.size().toString(),
            spriteInfo.colors(),
            spriteInfo.accessories().toString(),
            guildName,
            guildEmblem,
            0
        );
    }
}
