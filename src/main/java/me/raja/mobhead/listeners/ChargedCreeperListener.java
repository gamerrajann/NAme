package me.raja.mobhead.listeners;

import me.raja.mobhead.head.HeadType;
import me.raja.mobhead.mobheadplugin;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class ChargedCreeperListener implements Listener {
    private final mobheadplugin plugin;
    private final Map<UUID, Long> recentlyDamagedByChargedCreeper = new ConcurrentHashMap<>();

    public ChargedCreeperListener(mobheadplugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onExplosionPrime(ExplosionPrimeEvent event) {
        Entity entity = event.getEntity();
        if (entity.getType() != EntityType.CREEPER) return;
        org.bukkit.entity.Creeper creeper = (org.bukkit.entity.Creeper) entity;
        if (!creeper.isPowered()) return;
        // mark nearby entities for potential head drop
        double radius = plugin.getConfig().getDouble("chargedCreeper.extraDamageRadius", 6.0);
        for (Entity e : entity.getNearbyEntities(radius, radius, radius)) {
            if (e instanceof LivingEntity le) {
                recentlyDamagedByChargedCreeper.put(le.getUniqueId(), System.currentTimeMillis() + 5000);
            }
        }
    }

    @EventHandler
    public void onExplode(EntityExplodeEvent event) {
        Entity entity = event.getEntity();
        if (entity.getType() != EntityType.CREEPER) return;
        org.bukkit.entity.Creeper creeper = (org.bukkit.entity.Creeper) entity;
        if (!creeper.isPowered()) return;
        if (plugin.getConfig().getBoolean("chargedCreeper.ensure20HeartsDamage", true)) {
            double radius = plugin.getConfig().getDouble("chargedCreeper.extraDamageRadius", 6.0);
            for (Entity e : entity.getNearbyEntities(radius, radius, radius)) {
                if (e instanceof LivingEntity le) {
                    le.damage(40.0, creeper); // ensure 20 hearts
                }
            }
        }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Long until = recentlyDamagedByChargedCreeper.get(entity.getUniqueId());
        if (until == null || until < System.currentTimeMillis()) return;
        HeadType ht = HeadType.fromEntityType(entity.getType());
        if (ht == null) return;
        ItemStack head = plugin.getHeadRegistry().createHead(ht).clone();
        entity.getWorld().dropItemNaturally(entity.getLocation(), head);
    }
}
