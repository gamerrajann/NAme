package me.raja.mobhead.listeners;

import me.raja.mobhead.mobheadplugin;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Skull;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class SkeletonHeadListener implements Listener {
    private final mobheadplugin plugin;
    private final Map<UUID, List<ArmorStand>> clones = new ConcurrentHashMap<>();

    public SkeletonHeadListener(mobheadplugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inv = event.getInventory();
        ItemStack first = inv.getFirstItem();
        if (first == null) return;
        if (first.getType() != Material.SKELETON_SKULL) return;
        String rename = inv.getRenameText();
        if (rename == null || rename.isBlank()) return;
        OfflinePlayer off = Bukkit.getOfflinePlayerIfCached(rename);
        if (off == null) off = Bukkit.getOfflinePlayer(rename);
        if (off == null) return;
        ItemStack result = first.clone();
        SkullMeta meta = (SkullMeta) result.getItemMeta();
        meta.setOwningPlayer(off);
        result.setItemMeta(meta);
        event.setResult(result);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack inHand = event.getItemInHand();
        if (inHand.getType() != Material.SKELETON_SKULL) return;
        if (!(inHand.getItemMeta() instanceof SkullMeta meta)) return;
        if (meta.getOwningPlayer() == null) return;
        Player owner = meta.getOwningPlayer().getPlayer();
        if (owner == null) return;

        // Spawn a simple clone armor stand with the owner's head skin
        ArmorStand stand = event.getBlockPlaced().getWorld().spawn(event.getBlockPlaced().getLocation().add(0.5, 0, 0.5), ArmorStand.class);
        stand.setArms(true);
        stand.setBasePlate(false);
        stand.getEquipment().setHelmet(new ItemStack(Material.PLAYER_HEAD) {{
            SkullMeta m = (SkullMeta) getItemMeta();
            m.setOwningPlayer(owner);
            setItemMeta(m);
        }});
        stand.customName(Component.text(owner.getName() + " Clone"));
        stand.setCustomNameVisible(true);
        stand.setInvisible(false);
        stand.setGravity(true);

        clones.computeIfAbsent(owner.getUniqueId(), k -> new ArrayList<>()).add(stand);

        // Simple wandering behavior
        Bukkit.getScheduler().runTaskTimer(plugin, task -> {
            if (stand.isDead() || !stand.isValid()) { task.cancel(); return; }
            stand.teleport(stand.getLocation().add((Math.random()-0.5)*0.5, 0, (Math.random()-0.5)*0.5));
        }, 20L, 20L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        List<ArmorStand> list = clones.remove(event.getPlayer().getUniqueId());
        if (list != null) list.forEach(Entity::remove);
    }
}
