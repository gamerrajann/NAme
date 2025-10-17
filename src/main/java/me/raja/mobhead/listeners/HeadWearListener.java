package me.raja.mobhead.listeners;

import me.raja.mobhead.ability.AbilityManager;
import me.raja.mobhead.head.HeadType;
import me.raja.mobhead.mobheadplugin;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public final class HeadWearListener implements Listener {
    private final mobheadplugin plugin;

    public HeadWearListener(mobheadplugin plugin) {
        this.plugin = plugin;
    }

    private void onHelmetUpdate(Player player) {
        AbilityManager am = plugin.getAbilityManager();
        boolean wearing = am.isWearingHead(player);
        if (!wearing) {
            // Cleanup: remove flight from WARDEN, reset slime changes
            player.setAllowFlight(false);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getSlotType() == org.bukkit.event.inventory.InventoryType.SlotType.ARMOR
                || event.getSlot() == player.getInventory().getHeldItemSlot()
                || event.getSlot() == player.getInventory().getHelmetSlot()) {
            Bukkit.getScheduler().runTask(plugin, () -> onHelmetUpdate(player));
        }
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
        Bukkit.getScheduler().runTask(plugin, () -> onHelmetUpdate(event.getPlayer()));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        onHelmetUpdate(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        // Future: remove any spawned entities tracked for this player
    }
}
