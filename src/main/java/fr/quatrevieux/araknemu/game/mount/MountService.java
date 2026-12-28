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

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.data.living.repository.mount.MountItemRepository;
import fr.quatrevieux.araknemu.data.living.repository.mount.MountRepository;
import fr.quatrevieux.araknemu.game.listener.player.exchange.mount.SaveMountItems;
import fr.quatrevieux.araknemu.game.listener.player.exchange.mount.SendMountPods;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.mount.MountTemplate;
import fr.quatrevieux.araknemu.data.world.repository.item.ItemTemplateRepository;
import fr.quatrevieux.araknemu.data.world.repository.mount.MountTemplateRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.PreloadableService;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.effect.CharacteristicEffect;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.item.effect.mapping.EffectToCharacteristicMapping;
import fr.quatrevieux.araknemu.game.listener.player.mount.SendEquippedMount;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.incarnation.Incarnation;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.util.Asserter;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.Nullable;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.item.inventory.exception.ItemNotFoundException;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.PetSlot;
import fr.quatrevieux.araknemu.network.game.out.game.ReplaceSprite;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.mount.RidingState;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/**
 * Handle the mounts of the players
 */
public final class MountService implements PreloadableService, EventsSubscriber {
    /**
     * The minimal player level to ride a mount
     */
    public static final int MIN_RIDE_LEVEL = 60;

    private final MountTemplateRepository templateRepository;
    private final MountRepository repository;
    private final MountItemRepository itemRepository;
    private final ItemTemplateRepository itemTemplateRepository;
    private final ItemService itemService;
    private final EffectToCharacteristicMapping characteristicMapping;
    private final GameConfiguration configuration;
    private final RandomUtil random = new RandomUtil();

    private final Map<Integer, MountTemplate> templates = new HashMap<>();
    private final Map<Integer, List<CharacteristicEffect>> effects = new HashMap<>();

    public MountService(MountTemplateRepository templateRepository, MountRepository repository, MountItemRepository itemRepository, ItemTemplateRepository itemTemplateRepository, ItemService itemService, EffectToCharacteristicMapping characteristicMapping, GameConfiguration configuration) {
        this.templateRepository = templateRepository;
        this.repository = repository;
        this.itemRepository = itemRepository;
        this.itemTemplateRepository = itemTemplateRepository;
        this.itemService = itemService;
        this.characteristicMapping = characteristicMapping;
        this.configuration = configuration;
    }

    @Override
    public void preload(Logger logger) {
        logger.info("Loading mount templates...");

        for (MountTemplate template : templateRepository.all()) {
            templates.put(template.id(), template);
        }

        logger.info("{} mount templates loaded", templates.size());
    }

    @Override
    public String name() {
        return "mount";
    }

    /**
     * Check if the player can ride its mount
     * An incarnation cannot ride
     */
    private boolean canRide(GamePlayer player, GameMount mount) {
        return mount.mountable()
            && player.properties().experience().level() >= MIN_RIDE_LEVEL
            && !Incarnation.equipped(player.inventory()).isPresent()
        ;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    final GamePlayer player = event.player();

                    player.setMount(equipped(player));
                    player.properties().characteristics().rebuildStuffStats();
                    player.dispatcher().add(new SendEquippedMount(player));
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
        };
    }

    /**
     * Get a mount model
     *
     * @throws NoSuchElementException When the model is not found
     */
    public MountTemplate template(int modelId) {
        if (templates.isEmpty()) {
            for (MountTemplate template : templateRepository.all()) {
                templates.put(template.id(), template);
            }
        }

        final MountTemplate template = templates.get(modelId);

        if (template == null) {
            throw new NoSuchElementException("Mount template " + modelId + " is not found");
        }

        return template;
    }

    /**
     * Create a new mount for the player
     * The mount is created in the certificate location
     *
     * @param owner The owner
     * @param modelId The mount model
     * @param wild Is the mount wild (i.e. captured) ? A wild mount is not mature, and cannot be ridden
     *
     * @throws NoSuchElementException When the model is not found
     */
    public GameMount create(GamePlayer owner, int modelId, boolean wild) {
        final MountTemplate template = template(modelId);

        final Mount entity = repository.add(new Mount(
            -1,
            configuration.id(),
            owner.id(),
            template.id(),
            "",
            random.rand(0, 1),
            1,
            0,
            "",
            wild,
            false,
            Mount.LOCATION_CERTIFICATE,
            false,
            0,
            GameMount.MAX_ENERGY,
            wild ? 0 : GameMount.MAX_MATURITY,
            0,
            0,
            0,
            0,
            0,
            ",,,,,,,,,,,,,"
        ));

        return create(entity, template);
    }

    /**
     * Create a baby mount, born into the shed of the owner
     *
     * @param owner The owner of the mother
     * @param modelId The model of the baby
     * @param ancestors The ancestors of the baby
     * @param capacities The capacities of the baby
     */
    public GameMount breed(GamePlayer owner, int modelId, String ancestors, String capacities) {
        final MountTemplate template = template(modelId);

        final Mount entity = repository.add(new Mount(
            -1,
            configuration.id(),
            owner.id(),
            template.id(),
            "",
            random.rand(0, 1),
            1,
            0,
            capacities,
            false,
            false,
            Mount.LOCATION_SHED,
            false,
            0,
            0,
            0,
            random.rand(0, GameMount.MAX_SERENITY - GameMount.MIN_SERENITY) + GameMount.MIN_SERENITY,
            0,
            0,
            0,
            0,
            ancestors
        ));

        return create(entity, template);
    }

    /**
     * Get a mount of the player
     *
     * @return The mount, or null if not found or not owned by the player
     */
    public @Nullable GameMount get(GamePlayer owner, int mountId) {
        final Mount entity;

        try {
            entity = repository.get(new Mount(mountId, configuration.id(), 0, 0, "", 0, 1, 0, "", false, false, 0, false, 0, 0, 0, 0, 0, 0, 0, 0, ""));
        } catch (EntityNotFoundException e) {
            return null;
        }

        if (entity.ownerId() != owner.id()) {
            return null;
        }

        return create(entity, template(entity.modelId()));
    }

    /**
     * Get a mount, whatever its owner
     *
     * @return The mount, or null if not found
     */
    public @Nullable GameMount find(int mountId) {
        try {
            final Mount entity = repository.get(new Mount(mountId, configuration.id(), 0, 0, "", 0, 1, 0, "", false, false, 0, false, 0, 0, 0, 0, 0, 0, 0, 0, ""));

            return create(entity, template(entity.modelId()));
        } catch (EntityNotFoundException | NoSuchElementException e) {
            return null;
        }
    }

    /**
     * Put a mount from its certificate into the shed
     * The certificate is consumed, and the player becomes the owner of the mount
     *
     * @param player The player
     * @param itemEntryId The certificate inventory entry id
     *
     * @return The mount, or null if the item is not a valid certificate
     */
    public @Nullable GameMount fromCertificate(GamePlayer player, int itemEntryId) {
        final InventoryEntry entry;

        try {
            entry = player.inventory().get(itemEntryId);
        } catch (ItemNotFoundException e) {
            return null;
        }

        final GameMount mount = find(certificateMountId(entry.item()));

        if (mount == null || mount.entity().location() != Mount.LOCATION_CERTIFICATE) {
            return null;
        }

        entry.remove(1);
        mount.entity().setOwnerId(player.id());
        mount.entity().setLocation(Mount.LOCATION_SHED);
        save(mount);

        return mount;
    }

    /**
     * Put a mount of the shed into a certificate, added to the player inventory
     */
    public void toCertificate(GamePlayer player, GameMount mount) {
        mount.entity().setLocation(Mount.LOCATION_CERTIFICATE);
        save(mount);
        player.inventory().add(certificate(mount, player));
    }

    /**
     * Equip a mount of the shed
     *
     * @return false if the player has already an equipped mount
     */
    public boolean equip(GamePlayer player, GameMount mount) {
        if (player.mount() != null) {
            return false;
        }

        mount.entity().setLocation(Mount.LOCATION_EQUIPPED);
        mount.entity().setRiding(false);
        save(mount);
        player.setMount(mount);

        return true;
    }

    /**
     * Open the inventory of the equipped mount
     *
     * @return false if the player has no equipped mount
     */
    public boolean openInventory(ExplorationPlayer player) {
        final GameMount mount = player.player().mount();

        if (mount == null) {
            return false;
        }

        final MountInventory inventory = new MountInventory(mount, this::loadItems);

        final SendMountPods pods = new SendMountPods(player.player(), inventory);

        inventory.dispatcher().register(new SaveMountItems(itemRepository));
        inventory.dispatcher().register(pods);
        player.interactions().start(new MountExchangeParty(player, inventory).dialog());
        pods.send();

        return true;
    }

    /**
     * Check if the inventory of the mount contains items
     */
    public boolean hasItems(GameMount mount) {
        return !itemRepository.byMount(mount.entity()).isEmpty();
    }

    /**
     * Put the equipped mount into the shed
     * If the player rides the mount, it will dismount
     *
     * @return The unequipped mount, or null if the player has no mount
     */
    public @Nullable GameMount unequip(GamePlayer player) {
        final GameMount mount = player.mount();

        if (mount == null) {
            return null;
        }

        ride(player, false);
        mount.entity().setLocation(Mount.LOCATION_SHED);
        save(mount);
        player.setMount(null);

        return mount;
    }

    /**
     * Free the equipped mount : the mount is deleted
     *
     * @return false if the player has no mount
     */
    public boolean free(GamePlayer player) {
        final GameMount mount = unequip(player);

        if (mount == null) {
            return false;
        }

        delete(mount);

        return true;
    }

    /**
     * Ride or dismount the equipped mount
     * The riding state, and the new sprite are sent on success
     *
     * @param player The player
     * @param riding true to ride the mount, false to dismount
     *
     * @return false if the player cannot ride the mount (ex: too low level, or transformed by an incarnation)
     */
    public boolean ride(GamePlayer player, boolean riding) {
        final GameMount mount = player.mount();

        if (mount == null) {
            return false;
        }

        if (mount.riding() == riding) {
            return true;
        }

        if (riding && !canRide(player, mount)) {
            return false;
        }

        // The pet cannot follow its master on a mount : it is unequipped
        if (riding) {
            player.inventory().bySlot(PetSlot.SLOT_ID).ifPresent(pet -> {
                pet.unequip();
                player.send(Error.petCannotFollowOnMount());
            });
        }

        mount.entity().setRiding(riding);
        save(mount);
        player.properties().characteristics().rebuildStuffStats();
        player.send(new RidingState(riding));

        if (player.isExploring()) {
            final ExplorationPlayer exploration = player.exploration();
            final ExplorationMap map = exploration.map();

            if (map != null) {
                // The client plays the transition effect (smoke and sound) when a character is replaced
                map.send(new ReplaceSprite(exploration.sprite()));
            }
        }

        return true;
    }

    /**
     * Add experience to the mount
     */
    public void addExperience(GameMount mount, @NonNegative long experience) {
        mount.addExperience(experience);
        save(mount);
    }

    /**
     * Get the mounts of the player at the given location
     *
     * @param owner The owner
     * @param location The location. Use constants Mount.LOCATION_*
     */
    public Collection<GameMount> byLocation(GamePlayer owner, int location) {
        return repository.byOwner(configuration.id(), owner.id()).stream()
            .filter(mount -> mount.location() == location)
            .map(mount -> create(mount, template(mount.modelId())))
            .collect(Collectors.toList())
        ;
    }

    /**
     * Save the mount
     */
    public void save(GameMount mount) {
        repository.save(mount.entity());
    }

    /**
     * Delete the mount
     */
    public void delete(GameMount mount) {
        repository.delete(mount.entity());
    }

    /**
     * Create the certificate of the mount
     */
    public Item certificate(GameMount mount, GamePlayer owner) {
        return itemService.retrieve(
            mount.template().certificateId(),
            Arrays.asList(
                new ItemTemplateEffectEntry(Effect.MOUNT_CERTIFICATE, Asserter.castNonNegative(mount.id()), 0, 0, ""),
                new ItemTemplateEffectEntry(Effect.MOUNT_OWNER, 0, 0, 0, owner.name()),
                new ItemTemplateEffectEntry(Effect.MOUNT_NAME, 0, 0, 0, mount.name())
            )
        );
    }

    /**
     * Get the mount id of a certificate
     *
     * @return The mount id, or -1 if the item is not a certificate
     */
    public static int certificateMountId(Item item) {
        for (SpecialEffect effect : item.specials()) {
            if (effect.effect() == Effect.MOUNT_CERTIFICATE) {
                return effect.arguments()[0];
            }
        }

        return -1;
    }

    private Collection<MountInventoryEntry> loadItems(MountInventory inventory) {
        return itemRepository.byMount(inventory.mount().entity()).stream()
            .map(entity -> new MountInventoryEntry(inventory, entity, itemService.retrieve(entity.itemTemplateId(), entity.effects())))
            .collect(Collectors.toList())
        ;
    }

    private @Nullable GameMount equipped(GamePlayer player) {
        return byLocation(player, Mount.LOCATION_EQUIPPED).stream().findFirst().orElse(null);
    }

    private GameMount create(Mount entity, MountTemplate template) {
        return new GameMount(entity, template, effects.computeIfAbsent(template.id(), id -> loadEffects(template)), configuration.mount().gestationRate());
    }

    private List<CharacteristicEffect> loadEffects(MountTemplate template) {
        final List<CharacteristicEffect> list = new ArrayList<>();

        try {
            for (ItemTemplateEffectEntry entry : itemTemplateRepository.get(template.certificateId()).effects()) {
                try {
                    list.add(characteristicMapping.createMaximize(entry));
                } catch (NoSuchElementException e) {
                    // Not a characteristic effect
                }
            }
        } catch (EntityNotFoundException e) {
            // No certificate
        }

        return list;
    }
}
