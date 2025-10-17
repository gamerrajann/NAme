package me.raja.mobhead.ability;

import me.raja.mobhead.head.HeadRegistry;
import me.raja.mobhead.head.HeadType;
import me.raja.mobhead.mobheadplugin;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class AbilityManager {
    private final mobheadplugin plugin;
    private final Map<UUID, Map<String, Long>> cooldowns = new ConcurrentHashMap<>();

    public AbilityManager(mobheadplugin plugin) {
        this.plugin = plugin;
        // Periodic tick for continuous effects
        Bukkit.getScheduler().runTaskTimer(plugin, this::tickContinuousEffects, 20L, 20L);
    }

    public void shutdown() {
        cooldowns.clear();
    }

    public boolean isWearingHead(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet == null) return false;
        ItemMeta meta = helmet.getItemMeta();
        if (meta == null) return false;
        // We rely on display name to identify; more robust: PersistentDataContainer
        String name = meta.getDisplayName();
        return name != null && name.toLowerCase().contains("head");
    }

    public HeadType getWornHead(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet == null) return null;
        String dn = helmet.getItemMeta() != null ? helmet.getItemMeta().getDisplayName() : null;
        if (dn == null) return null;
        for (HeadType t : HeadType.values()) {
            if (dn.toUpperCase().startsWith(t.name())) return t;
        }
        return null;
    }

    public boolean isOnCooldown(Player player, String key) {
        Map<String, Long> map = cooldowns.getOrDefault(player.getUniqueId(), Collections.emptyMap());
        long now = System.currentTimeMillis();
        Long until = map.get(key);
        return until != null && until > now;
    }

    public long getCooldownRemainingMs(Player player, String key) {
        Map<String, Long> map = cooldowns.getOrDefault(player.getUniqueId(), Collections.emptyMap());
        long now = System.currentTimeMillis();
        Long until = map.get(key);
        return until == null ? 0L : Math.max(0L, until - now);
    }

    public void setCooldown(Player player, String key, int seconds) {
        cooldowns.computeIfAbsent(player.getUniqueId(), k -> new ConcurrentHashMap<>())
                .put(key, System.currentTimeMillis() + seconds * 1000L);
    }

    private void tickContinuousEffects() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!isWearingHead(player)) continue;
            HeadType type = getWornHead(player);
            if (type == null) continue;
            switch (type) {
                case HORSE -> applyHiddenEffect(player, PotionEffectType.SPEED, 20 * 3, 7);
                case AXOLOTL -> applyHiddenEffect(player, PotionEffectType.LUCK, 20 * 3, 9);
                case FROG -> applyHiddenEffect(player, PotionEffectType.JUMP_BOOST, 20 * 3, 14);
                case PIG -> applyHiddenEffect(player, PotionEffectType.DAMAGE_RESISTANCE, 20 * 3, 1);
                case IRONMAN -> applyHiddenEffect(player, PotionEffectType.INCREASE_DAMAGE, 20 * 3, 9);
                case PUFFERFISH -> applyHiddenEffect(player, PotionEffectType.WATER_BREATHING, 20 * 3, 9);
                case MAGMA_CUBE -> applyHiddenEffect(player, PotionEffectType.FIRE_RESISTANCE, 20 * 3, 9);
                case GOAT -> applyHiddenEffect(player, PotionEffectType.LEVITATION, 40, 9);
                case ZOMBIE -> {
                    // Nothing continuous, but targeting handled elsewhere
                }
                default -> {}
            }
        }
    }

    private void applyHiddenEffect(Player player, PotionEffectType type, int durationTicks, int amplifier) {
        PotionEffect effect = new PotionEffect(type, durationTicks, amplifier, true, false, false);
        player.addPotionEffect(effect);
    }
}
