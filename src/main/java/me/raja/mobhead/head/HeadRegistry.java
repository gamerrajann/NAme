package me.raja.mobhead.head;

import com.google.common.collect.ImmutableMap;
import me.raja.mobhead.mobheadplugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.io.File;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class HeadRegistry {
    private final mobheadplugin plugin;
    private final Map<HeadType, String> textures = new ConcurrentHashMap<>();
    private final Map<HeadType, ItemStack> cachedHeads = new ConcurrentHashMap<>();

    public static final NamespacedKey KEY_HEAD_TYPE = new NamespacedKey(mobheadplugin.getInstance(), "mobhead_type");

    public HeadRegistry(mobheadplugin plugin) {
        this.plugin = plugin;
        loadTextures();
    }

    private void loadTextures() {
        File file = new File(plugin.getDataFolder(), "head-textures.yml");
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        for (HeadType type : HeadType.values()) {
            String b64 = cfg.getString("textures." + type.name(), "");
            textures.put(type, b64 == null ? "" : b64.trim());
        }
    }

    public ItemStack createHead(HeadType type) {
        return cachedHeads.computeIfAbsent(type, t -> buildHead(t));
    }

    private ItemStack buildHead(HeadType type) {
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        meta.displayName(Component.text(type.name() + " Head").color(NamedTextColor.DARK_PURPLE));
        meta.addItemFlags(ItemFlag.HIDE_POTION_EFFECTS, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES);

        String base64 = textures.getOrDefault(type, "");
        if (base64 != null && !base64.isEmpty()) {
            try {
                java.util.UUID uuid = new java.util.UUID(base64.hashCode(), base64.hashCode());
                com.mojang.authlib.GameProfile profile = new com.mojang.authlib.GameProfile(uuid, "");
                profile.getProperties().put("textures", new com.mojang.authlib.properties.Property("textures", base64));
                Field profileField = meta.getClass().getDeclaredField("profile");
                profileField.setAccessible(true);
                profileField.set(meta, profile);
            } catch (Throwable ignored) {}
        }

        skull.setItemMeta(meta);
        return skull;
    }
}
