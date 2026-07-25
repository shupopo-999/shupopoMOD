package com.example;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ElytraSwapHooks {
    private static final int FIRST_INVENTORY_SLOT = 0;
    private static final int LAST_INVENTORY_SLOT = 35;

    private ElytraSwapHooks() {
    }

    public static void initialize() {
    }

    public static void tick(Minecraft client) {
        if (client.player == null || client.gameMode == null || client.screen != null) {
            return;
        }

        if (ShupopoKeyBindings.consumeFeatureClick(client, ShupopoFeature.ELYTRA_SWAP)) {
            swapChestEquipment(client, client.player);
        }
    }

    private static void swapChestEquipment(Minecraft client, LocalPlayer player) {
        InventoryMenu menu = player.inventoryMenu;
        if (player.containerMenu != menu || !menu.getCarried().isEmpty()) {
            showMessage(player, "message.shupopo_mod.elytra_swap.busy");
            return;
        }

        Inventory inventory = player.getInventory();
        int chestInventorySlot = EquipmentSlot.CHEST.getIndex(36);
        ItemStack equipped = inventory.getItem(chestInventorySlot);
        int replacementInventorySlot;

        if (equipped.is(Items.ELYTRA)) {
            replacementInventorySlot = findInventorySlot(inventory, ElytraSwapHooks::isChestplate);
            if (replacementInventorySlot < 0) {
                replacementInventorySlot = inventory.getFreeSlot();
            }
        } else {
            replacementInventorySlot = findInventorySlot(inventory, stack -> stack.is(Items.ELYTRA));
        }

        if (replacementInventorySlot < 0) {
            showMessage(player, equipped.is(Items.ELYTRA)
                    ? "message.shupopo_mod.elytra_swap.no_space"
                    : "message.shupopo_mod.elytra_swap.no_elytra");
            return;
        }

        int chestMenuSlot = findMenuSlot(menu, inventory, chestInventorySlot);
        int replacementMenuSlot = findMenuSlot(menu, inventory, replacementInventorySlot);
        if (chestMenuSlot < 0 || replacementMenuSlot < 0) {
            return;
        }

        client.gameMode.handleInventoryMouseClick(menu.containerId, replacementMenuSlot, 0, ClickType.PICKUP, player);
        client.gameMode.handleInventoryMouseClick(menu.containerId, chestMenuSlot, 0, ClickType.PICKUP, player);
        client.gameMode.handleInventoryMouseClick(menu.containerId, replacementMenuSlot, 0, ClickType.PICKUP, player);
    }

    private static int findInventorySlot(Inventory inventory, java.util.function.Predicate<ItemStack> predicate) {
        for (int slot = FIRST_INVENTORY_SLOT; slot <= LAST_INVENTORY_SLOT; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && predicate.test(stack)) {
                return slot;
            }
        }
        return -1;
    }

    private static int findMenuSlot(InventoryMenu menu, Inventory inventory, int inventorySlot) {
        for (int menuSlot = 0; menuSlot < menu.slots.size(); menuSlot++) {
            Slot slot = menu.slots.get(menuSlot);
            if (slot.container == inventory && slot.getContainerSlot() == inventorySlot) {
                return menuSlot;
            }
        }
        return -1;
    }

    private static boolean isChestplate(ItemStack stack) {
        return stack.is(ItemTags.CHEST_ARMOR)
                && !stack.is(Items.ELYTRA)
                && stack.get(DataComponents.EQUIPPABLE) != null;
    }

    private static void showMessage(LocalPlayer player, String translationKey) {
        player.displayClientMessage(Component.translatable(translationKey), true);
    }
}
