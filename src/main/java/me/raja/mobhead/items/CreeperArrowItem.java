package me.raja.mobhead.items;

import me.raja.mobhead.mobheadplugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public final class CreeperArrowItem implements Listener {
    private final mobheadplugin plugin;
    private final NamespacedKey key = new NamespacedKey(mobheadplugin.getInstance(), "creeper_arrow");

    public CreeperArrowItem(mobheadplugin plugin) {
        this.plugin = plugin;
    }

    public void register() {
        Bukkit.getPluginManager().registerEvents(this, plugin);
        ItemStack result = new ItemStack(Material.ARROW);
        ItemMeta meta = result.getItemMeta();
        meta.displayName(Component.text("Creeper Arrow").color(NamedTextColor.DARK_GREEN));
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte)1);
        result.setItemMeta(meta);

        ShapelessRecipe recipe = new ShapelessRecipe(new NamespacedKey(plugin, "creeper_arrow"), result.clone());
        recipe.addIngredient(Material.CREEPER_HEAD);
        recipe.addIngredient(Material.ARROW);
        Bukkit.addRecipe(recipe);
    }

    private boolean isCreeperArrow(ItemStack item) {
        if (item == null || item.getType() != Material.ARROW) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        Byte b = meta.getPersistentDataContainer().get(key, PersistentDataType.BYTE);
        return b != null && b == (byte)1;
    }

    @EventHandler
    public void onLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Arrow arrow)) return;
        if (!(arrow.getShooter() instanceof Player player)) return;
        ItemStack inHand = player.getInventory().getItemInMainHand();
        if (!isCreeperArrow(inHand)) return;
        arrow.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte)1);
    }

    @EventHandler
    public void onHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Arrow arrow)) return;
        Byte b = arrow.getPersistentDataContainer().get(key, PersistentDataType.BYTE);
        if (b == null || b != (byte)1) return;
        Location l = arrow.getLocation();
        TNTPrimed tnt = l.getWorld().spawn(l, TNTPrimed.class);
        tnt.setFuseTicks(1);
        if (arrow.getShooter() instanceof Entity e) tnt.setSource(e);
        arrow.remove();
    }
}
