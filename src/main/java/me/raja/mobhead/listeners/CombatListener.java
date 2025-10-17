package me.raja.mobhead.listeners;

import me.raja.mobhead.ability.AbilityManager;
import me.raja.mobhead.head.HeadType;
import me.raja.mobhead.mobheadplugin;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.player.PlayerEggThrowEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class CombatListener implements Listener {
    private final mobheadplugin plugin;

    public CombatListener(mobheadplugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEgg(PlayerEggThrowEvent event) {
        Egg egg = event.getEgg();
        if (egg.getCustomName() == null || !egg.getCustomName().equals("mobhead_chicken_egg")) return;
        event.setHatching(false);
        // On hit is handled by EntityDamageByEntityEvent below; this just prevents chicks
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();
        Entity victim = event.getEntity();

        // Chicken egg damage
        if (damager instanceof Egg egg && "mobhead_chicken_egg".equals(egg.getCustomName())) {
            event.setDamage(12.0); // 6 hearts
            if (victim instanceof LivingEntity le && egg.getShooter() instanceof Player p) {
                Vector kb = victim.getLocation().toVector().subtract(p.getLocation().toVector()).normalize().multiply(2.2).setY(0.5);
                le.setVelocity(kb);
            }
            return;
        }

        // On-hit reactive abilities
        if (victim instanceof Player player) {
            AbilityManager am = plugin.getAbilityManager();
            if (!am.isWearingHead(player)) return;
            HeadType type = am.getWornHead(player);
            if (type == null) return;
            switch (type) {
                case ALLAY -> player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20 * 60 * 3, 2, true, false, false));
                case VILLAGER -> {
                    if (damager instanceof LivingEntity le) {
                        IronGolem golem = player.getWorld().spawn(player.getLocation(), IronGolem.class);
                        golem.setPlayerCreated(true);
                        golem.setTarget(le);
                        Bukkit.getScheduler().runTaskLater(plugin, golem::remove, 20L * 30);
                    }
                }
                case WOLF -> {
                    if (damager instanceof LivingEntity le) {
                        for (int i = 0; i < 2; i++) {
                            Wolf wolf = player.getWorld().spawn(player.getLocation(), Wolf.class);
                            wolf.setOwner(player);
                            wolf.setTarget(le);
                            Bukkit.getScheduler().runTaskLater(plugin, wolf::remove, 20L * 30);
                        }
                    }
                }
                default -> {}
            }
        }
    }

    @EventHandler
    public void onTarget(EntityTargetLivingEntityEvent event) {
        LivingEntity target = event.getTarget();
        if (!(target instanceof Player player)) return;
        AbilityManager am = plugin.getAbilityManager();
        if (!am.isWearingHead(player)) return;
        HeadType type = am.getWornHead(player);
        if (type == HeadType.ZOMBIE) {
            Entity entity = event.getEntity();
            if (entity.getType() == EntityType.ZOMBIE || entity.getType() == EntityType.HUSK || entity.getType() == EntityType.DROWNED) {
                event.setCancelled(true);
            }
        }
    }
}
