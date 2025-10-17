package me.raja.mobhead;

import me.raja.mobhead.ability.AbilityManager;
import me.raja.mobhead.head.HeadRegistry;
import me.raja.mobhead.items.CreeperArrowItem;
import me.raja.mobhead.listeners.*;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class mobheadplugin extends JavaPlugin {
    private static mobheadplugin instance;

    private HeadRegistry headRegistry;
    private AbilityManager abilityManager;

    public static mobheadplugin getInstance() {
        return instance;
    }

    public HeadRegistry getHeadRegistry() {
        return headRegistry;
    }

    public AbilityManager getAbilityManager() {
        return abilityManager;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        saveResource("head-textures.yml", false);

        this.headRegistry = new HeadRegistry(this);
        this.abilityManager = new AbilityManager(this);

        // Listeners
        Bukkit.getPluginManager().registerEvents(new HeadWearListener(this), this);
        Bukkit.getPluginManager().registerEvents(new InteractListener(this), this);
        Bukkit.getPluginManager().registerEvents(new CombatListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ChargedCreeperListener(this), this);
        Bukkit.getPluginManager().registerEvents(new SkeletonHeadListener(this), this);

        // Items / Recipes
        new CreeperArrowItem(this).register();

        getLogger().info("Mobhead enabled.");
    }

    @Override
    public void onDisable() {
        if (abilityManager != null) {
            abilityManager.shutdown();
        }
        getLogger().info("Mobhead disabled.");
    }
}
