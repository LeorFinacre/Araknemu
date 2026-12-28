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

import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.network.game.out.mount.MountData;

import fr.quatrevieux.araknemu.core.di.ContainerException;
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.data.living.entity.mount.MountItem;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.entity.mount.MountTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.inventory.ItemEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.PetSlot;
import fr.quatrevieux.araknemu.game.world.creature.accessory.AccessoryType;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class MountServiceTest extends GameBaseCase {
    private MountService service;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushMountParks()
            .pushItemTemplates()
            .pushExperience()
            .use(Mount.class)
            .use(MountItem.class)
        ;

        dataSet.pushMountTemplates();

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        service = container.get(MountService.class);
        service.preload(container.get(Logger.class));
        player = explorationPlayer();
        requestStack.clear();
    }

    private void levelUp(int level) {
        player.player().properties().experience().add(
            container.get(PlayerExperienceService.class).byLevel(level).experience() - player.player().properties().experience().current()
        );
    }

    private GameMount equipped(int level) {
        GameMount mount = service.create(player.player(), 18, false);

        if (level > 1) {
            service.addExperience(mount, MountExperience.min(level));
        }

        service.equip(player.player(), mount);

        return mount;
    }

    @Test
    void name() {
        assertEquals("mount", service.name());
    }

    @Test
    void template() {
        assertEquals("Dragodinde Dorée", service.template(18).name());
        assertEquals(7817, service.template(18).certificateId());
        assertThrows(NoSuchElementException.class, () -> service.template(404));
    }

    @Test
    void create() {
        GameMount mount = service.create(player.player(), 18, false);

        assertTrue(mount.id() > 0);
        assertEquals(18, mount.template().id());
        assertEquals(1, mount.level());
        assertEquals(0, mount.experience());
        assertEquals(player.player().id(), mount.entity().ownerId());
        assertEquals(Mount.LOCATION_CERTIFICATE, mount.entity().location());
        assertFalse(mount.entity().wild());
        assertFalse(mount.riding());
        assertTrue(mount.mountable());
        assertEquals("", mount.entity().name());
        assertEquals("SansNom", mount.name());

        GameMount wild = service.create(player.player(), 1, true);

        assertTrue(wild.entity().wild());
        assertEquals(0, wild.entity().maturity());
        assertFalse(wild.mountable());

        assertThrows(NoSuchElementException.class, () -> service.create(player.player(), 404, false));
    }

    @Test
    void find() {
        GameMount mount = service.create(player.player(), 18, false);

        assertEquals(mount.id(), service.find(mount.id()).id());
        assertNull(service.find(404));
    }

    @Test
    void characteristics() {
        GameMount mount = service.create(player.player(), 18, false);

        assertTrue(mount.characteristics().isEmpty());

        service.addExperience(mount, MountExperience.min(50));

        assertEquals(50, mount.level());
        assertEquals(2, mount.characteristics().size());
        assertEquals(25, mount.characteristics().get(0).value());
        assertEquals(20, mount.characteristics().get(1).value());
        assertEquals(350, mount.pods());

        service.addExperience(mount, MountExperience.max());
        assertEquals(100, mount.level());
        assertEquals(50, mount.characteristics().get(0).value());
        assertEquals(40, mount.characteristics().get(1).value());

        assertEquals(100, service.find(mount.id()).level());
    }

    @Test
    void addExperienceShouldReturnTrueOnLevelUp() {
        GameMount mount = service.create(player.player(), 18, false);

        assertFalse(mount.addExperience(10));
        assertTrue(mount.addExperience(MountExperience.min(5)));
        assertEquals(5, mount.level());
    }

    @Test
    void certificate() {
        GameMount mount = service.create(player.player(), 18, false);
        Item certificate = service.certificate(mount, player.player());

        assertEquals(7817, certificate.template().id());
        assertEquals(mount.id(), MountService.certificateMountId(certificate));
        assertEquals(-1, MountService.certificateMountId(container.get(ItemService.class).create(39)));
    }

    @Test
    void fromCertificateAndToCertificate() {
        GameMount mount = service.create(player.player(), 18, false);
        InventoryEntry entry = player.inventory().add(service.certificate(mount, player.player()));

        assertNull(service.fromCertificate(player.player(), 404));

        GameMount inShed = service.fromCertificate(player.player(), entry.id());

        assertEquals(mount.id(), inShed.id());
        assertEquals(Mount.LOCATION_SHED, service.find(mount.id()).entity().location());
        assertFalse(player.inventory().stream().anyMatch(e -> e.templateId() == 7817));
        assertEquals(1, service.byLocation(player.player(), Mount.LOCATION_SHED).size());

        service.toCertificate(player.player(), inShed);

        assertEquals(Mount.LOCATION_CERTIFICATE, service.find(mount.id()).entity().location());
        assertTrue(player.inventory().stream().anyMatch(e -> e.templateId() == 7817));
        assertEquals(0, service.byLocation(player.player(), Mount.LOCATION_SHED).size());
    }

    @Test
    void fromCertificateShouldTransferTheOwnership() throws Exception {
        GameMount mount = service.create(makeOtherPlayer(), 18, false);
        InventoryEntry entry = player.inventory().add(service.certificate(mount, player.player()));

        assertNotNull(service.fromCertificate(player.player(), entry.id()));
        assertEquals(player.player().id(), service.find(mount.id()).entity().ownerId());
    }

    @Test
    void fromCertificateWithMountNotInCertificate() {
        GameMount mount = service.create(player.player(), 18, false);
        InventoryEntry entry = player.inventory().add(service.certificate(mount, player.player()));

        mount.entity().setLocation(Mount.LOCATION_SHED);
        service.save(mount);

        assertNull(service.fromCertificate(player.player(), entry.id()));
        assertEquals(1, entry.quantity());
    }

    @Test
    void equipAndUnequip() {
        GameMount mount = service.create(player.player(), 18, false);

        assertNull(service.unequip(player.player()));
        assertTrue(service.equip(player.player(), mount));
        assertSame(mount, player.player().mount());
        assertEquals(Mount.LOCATION_EQUIPPED, service.find(mount.id()).entity().location());
        assertFalse(service.equip(player.player(), service.create(player.player(), 18, false)));

        assertSame(mount, service.unequip(player.player()));
        assertNull(player.player().mount());
        assertEquals(Mount.LOCATION_SHED, service.find(mount.id()).entity().location());
    }

    @Test
    void rideTooLowLevel() {
        equipped(1);

        assertFalse(service.ride(player.player(), true));
        assertFalse(player.player().riding());
    }

    @Test
    void rideWithoutMount() {
        assertFalse(service.ride(player.player(), true));
    }

    @Test
    void rideWildMount() {
        levelUp(60);
        GameMount mount = service.create(player.player(), 1, true);
        service.equip(player.player(), mount);

        assertFalse(service.ride(player.player(), true));
    }

    @Test
    void equipIncarnationWeaponDismount() throws Exception {
        dataSet.pushIncarnationSpells();
        dataSet.pushItemTemplate(new fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate(10126, 6, "Epée du bandit fine-lame", 30, java.util.Collections.singletonList(
            new fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry(fr.quatrevieux.araknemu.data.constant.Effect.INFLICT_DAMAGE_FIRE, 1, 5, 0, "1d5+0")
        ), 10, "", 0, "5;1;1;40;40;5;1", 3000));

        levelUp(60);
        GameMount mount = equipped(50);
        assertTrue(service.ride(player.player(), true));
        requestStack.clear();

        player.player().inventory().add(container.get(fr.quatrevieux.araknemu.game.item.ItemService.class).create(10126), 1, 1);

        assertFalse(player.player().riding());
        assertFalse(service.find(mount.id()).entity().riding());
        assertEquals(8035, player.sprite().gfxId());
        requestStack.assertOne(new fr.quatrevieux.araknemu.network.game.out.game.ReplaceSprite(player.sprite()));

        // Cannot ride while transformed
        assertFalse(service.ride(player.player(), true));
        assertFalse(player.player().riding());
        assertFalse(service.find(mount.id()).entity().riding());

        // Can ride again after unequipping the weapon
        player.player().inventory().bySlot(1).get().unequip();
        assertTrue(service.ride(player.player(), true));
        assertTrue(player.player().riding());
    }

    @Test
    void rideAndDismount() {
        levelUp(60);
        GameMount mount = equipped(50);
        int vitality = player.player().properties().characteristics().get(Characteristic.VITALITY);
        requestStack.clear();

        assertTrue(service.ride(player.player(), true));
        assertTrue(player.player().riding());
        assertTrue(service.find(mount.id()).entity().riding());
        assertEquals(vitality + 25, player.player().properties().characteristics().get(Characteristic.VITALITY));
        assertTrue(player.sprite().toString().endsWith(";18"));
        requestStack.assertOne(new fr.quatrevieux.araknemu.network.game.out.game.ReplaceSprite(player.sprite()));
        requestStack.assertOne("Rr+");

        assertTrue(service.ride(player.player(), true));

        assertTrue(service.ride(player.player(), false));
        assertFalse(player.player().riding());
        assertEquals(vitality, player.player().properties().characteristics().get(Characteristic.VITALITY));
        requestStack.assertOne("Rr-");
    }

    @Test
    void rideWithAPetShouldUnequipIt() throws Exception {
        dataSet.pushPets();
        levelUp(60);
        equipped(50);
        InventoryEntry pet = player.player().inventory().add(container.get(ItemService.class).create(7414), 1, PetSlot.SLOT_ID);
        assertNotEquals(0, player.player().spriteInfo().accessories().get(AccessoryType.PET).appearance());
        requestStack.clear();

        assertTrue(service.ride(player.player(), true));
        requestStack.assertOne(Error.petCannotFollowOnMount());
        assertEquals(ItemEntry.DEFAULT_POSITION, pet.position());
        assertFalse(player.player().inventory().bySlot(PetSlot.SLOT_ID).isPresent());
        assertEquals(0, player.player().spriteInfo().accessories().get(AccessoryType.PET).appearance());

        // The pet stays in the inventory after dismounting
        assertTrue(service.ride(player.player(), false));
        assertEquals(ItemEntry.DEFAULT_POSITION, pet.position());
        assertEquals(0, player.player().spriteInfo().accessories().get(AccessoryType.PET).appearance());
    }

    @Test
    void rideWithoutPetShouldNotSendTheError() {
        levelUp(60);
        equipped(50);
        requestStack.clear();

        assertTrue(service.ride(player.player(), true));
        requestStack.assertNotContains(Error.class);
    }

    @Test
    void unequipShouldDismount() {
        levelUp(60);
        GameMount mount = equipped(50);
        service.ride(player.player(), true);

        service.unequip(player.player());

        assertFalse(service.find(mount.id()).entity().riding());
        assertNull(player.player().mount());
    }

    @Test
    void free() {
        assertFalse(service.free(player.player()));

        GameMount mount = equipped(1);

        assertTrue(service.free(player.player()));
        assertNull(player.player().mount());
        assertNull(service.find(mount.id()));
    }

    @Test
    void inventory() {
        assertFalse(service.openInventory(player));

        GameMount mount = equipped(1);

        assertFalse(service.hasItems(mount));
        assertTrue(service.openInventory(player));
        requestStack.assertOne("ECK15");
        requestStack.assertLast("Ew0;105");

        ExchangeDialog dialog = player.interactions().get(ExchangeDialog.class);
        InventoryEntry entry = player.inventory().add(container.get(ItemService.class).create(39), 2);

        dialog.item(entry.id(), 2);
        requestStack.assertOne("Ew" + (2 * entry.item().template().weight()) + ";105");

        assertTrue(service.hasItems(mount));
        assertFalse(player.inventory().stream().anyMatch(e -> e.templateId() == 39));

        dialog.kamas(100);
        requestStack.assertLast("EsE");

        dialog.leave();

        service.openInventory(player);

        assertEquals(1, player.interactions().get(ExchangeDialog.class).party().getClass() == MountExchangeParty.class ? 1 : 0);
        MountInventory inventory = new MountInventory(mount, i -> Collections.emptyList());
        assertEquals(0, inventory.kamas());
        assertEquals(0, inventory.weight());
        assertThrows(IllegalArgumentException.class, () -> inventory.addKamas(10));
        assertThrows(IllegalArgumentException.class, () -> inventory.removeKamas(10));
        assertThrows(InventoryException.class, () -> inventory.add(container.get(ItemService.class).create(39), 1000));
    }

    @Test
    void playerLoadedShouldLoadTheEquippedMountAndSendItOnGameJoined() throws Exception {
        levelUp(60);
        GameMount mount = equipped(50);
        mount.entity().setXpPercent(30);
        service.save(mount);
        service.ride(player.player(), true);
        player.player().setMount(null);
        requestStack.clear();

        ((fr.quatrevieux.araknemu.core.event.Listener<PlayerLoaded>) service.listeners()[0]).on(new PlayerLoaded(player.player()));

        assertEquals(mount.id(), player.player().mount().id());
        assertTrue(player.player().riding());

        player.player().dispatch(new GameJoined());

        requestStack.assertContains(fr.quatrevieux.araknemu.network.game.out.mount.MountEquipped.class);
        requestStack.assertOne("Rx30");
        requestStack.assertOne("Rr+");
    }

    @Test
    void mountData() {
        GameMount mount = service.create(player.player(), 18, false);
        service.addExperience(mount, MountExperience.min(50));
        mount.entity().setName("Rapide");

        assertEquals(
            mount.id() + ":18:,,,,,,,,,,,,,::Rapide:" + mount.entity().gender() + ":319000,319000,331750:50:1:350:0:0,10000:1000,1000:1000,1000:0,-10000,10000:0,10000:-1:0:7d#19#0#0#0d0+25,7c#14#0#0#0d0+20:0,240:0,20",
            MountData.serialize(mount)
        );

        mount.entity().setCastrated(true);
        assertTrue(MountData.serialize(mount).endsWith(":-1,20"));
    }
}
