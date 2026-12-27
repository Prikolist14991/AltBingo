package com.zou.altbingo.events;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.bingo.BingoCardType;
import com.zou.altbingo.network.BingoGameService;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;

@Mod.EventBusSubscriber(modid = AltBingo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ContainerItemAcquisitionHandler {
    private static final Map<AbstractContainerMenu, InventoryChangeListener> LISTENERS = new IdentityHashMap<>();

    private ContainerItemAcquisitionHandler() {
    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        removePlayerListeners(player);

        AbstractContainerMenu menu = event.getContainer();
        Inventory inventory = player.getInventory();
        boolean hasExternalInventory = menu.slots.stream().anyMatch(slot -> slot.container != inventory);
        if (!hasExternalInventory) {
            return;
        }

        InventoryChangeListener listener = new InventoryChangeListener(player, inventory);
        LISTENERS.put(menu, listener);
        menu.addSlotListener(listener);
    }

    @SubscribeEvent
    public static void onContainerClose(PlayerContainerEvent.Close event) {
        InventoryChangeListener listener = LISTENERS.remove(event.getContainer());
        if (listener != null) {
            event.getContainer().removeSlotListener(listener);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            removePlayerListeners(player);
        }
    }

    private static void removePlayerListeners(ServerPlayer player) {
        Iterator<Map.Entry<AbstractContainerMenu, InventoryChangeListener>> iterator = LISTENERS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<AbstractContainerMenu, InventoryChangeListener> entry = iterator.next();
            if (entry.getValue().player == player) {
                entry.getKey().removeSlotListener(entry.getValue());
                iterator.remove();
            }
        }
    }

    private static final class InventoryChangeListener implements ContainerListener {
        private final ServerPlayer player;
        private final Inventory inventory;
        private Map<ResourceLocation, Integer> itemCounts;

        private InventoryChangeListener(ServerPlayer player, Inventory inventory) {
            this.player = player;
            this.inventory = inventory;
            this.itemCounts = countItems();
        }

        @Override
        public void slotChanged(AbstractContainerMenu menu, int slotIndex, ItemStack stack) {
            Slot slot = menu.slots.get(slotIndex);
            if (slot.container != this.inventory) {
                return;
            }

            Map<ResourceLocation, Integer> currentCounts = countItems();
            for (Map.Entry<ResourceLocation, Integer> entry : currentCounts.entrySet()) {
                if (entry.getValue() > this.itemCounts.getOrDefault(entry.getKey(), 0)) {
                    BingoGameService.completeMatchingCards(this.player, BingoCardType.ITEM, entry.getKey());
                }
            }
            this.itemCounts = currentCounts;
        }

        @Override
        public void dataChanged(AbstractContainerMenu menu, int dataId, int value) {
        }

        private Map<ResourceLocation, Integer> countItems() {
            Registry<Item> items = this.player.serverLevel().registryAccess().registryOrThrow(Registries.ITEM);
            Map<ResourceLocation, Integer> counts = new HashMap<>();
            for (int slot = 0; slot < this.inventory.getContainerSize(); slot++) {
                ItemStack stack = this.inventory.getItem(slot);
                if (!stack.isEmpty()) {
                    ResourceLocation id = items.getKey(stack.getItem());
                    if (id != null) {
                        counts.merge(id, stack.getCount(), Integer::sum);
                    }
                }
            }
            return counts;
        }
    }
}
