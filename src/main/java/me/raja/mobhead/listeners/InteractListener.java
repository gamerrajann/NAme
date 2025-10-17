package me.raja.mobhead.listeners;

import me.raja.mobhead.ability.AbilityManager;
import me.raja.mobhead.head.HeadType;
import me.raja.mobhead.mobheadplugin;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Objects;

public final class InteractListener implements Listener {
    private final mobheadplugin plugin;

    public InteractListener(mobheadplugin plugin) {
        this.plugin = plugin;
    }

    private int cooldown(String path, int def) {
        return plugin.getConfig().getInt("cooldowns." + path, plugin.getConfig().getInt("cooldowns.default", def));
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Player player = event.getPlayer();
        AbilityManager am = plugin.getAbilityManager();
        if (!am.isWearingHead(player)) return;
        HeadType type = am.getWornHead(player);
        if (type == null) return;

        Action action = event.getAction();
        boolean right = action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK;
        boolean left = action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK;

        int maxDist = plugin.getConfig().getInt("maxRayDistance", 25);
        RayTraceResult ray = player.rayTraceBlocks(maxDist);
        Location targetLoc = ray != null && ray.getHitPosition() != null
                ? ray.getHitPosition().toLocation(player.getWorld())
                : player.getLocation().add(player.getLocation().getDirection().multiply(5));

        switch (type) {
            case CHICKEN -> {
                if (right) {
                    String key = "chickenEgg";
                    if (am.isOnCooldown(player, key)) {
                        warnCooldown(player, am, key);
                        return;
                    }
                    Egg egg = player.launchProjectile(Egg.class);
                    egg.setCustomName("mobhead_chicken_egg");
                    am.setCooldown(player, key, cooldown(key, 5));
                }
            }
            case SPIDER -> {
                if (right) {
                    String key = "spiderCobweb";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    placeCobwebArea(targetLoc, 2);
                    am.setCooldown(player, key, cooldown(key, 20));
                }
            }
            case ENDERMAN -> {
                if (right) {
                    String key = "endermanTeleport";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    randomTeleport(player, 75, 100);
                    am.setCooldown(player, key, cooldown(key, 10));
                }
            }
            case ELDER_GUARDIAN -> {
                if (right) {
                    String key = "enderGuardianFatigue";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    for (Player p : player.getWorld().getPlayers()) {
                        if (p == player) continue;
                        if (p.getLocation().distanceSquared(player.getLocation()) <= 15 * 15) {
                            p.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 20 * 20, 2, true, false, false));
                        }
                    }
                    am.setCooldown(player, key, cooldown(key, 30));
                }
            }
            case EVOKER -> {
                if (right) {
                    String key = "evokerTotems";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    player.getInventory().addItem(new ItemStack(Material.TOTEM_OF_UNDYING, 5));
                    am.setCooldown(player, key, cooldown(key, 120));
                }
            }
            case COW -> {
                if (right) {
                    String key = "cowCleanse";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    for (PotionEffect eff : player.getActivePotionEffects()) {
                        player.removePotionEffect(eff.getType());
                    }
                    am.setCooldown(player, key, cooldown(key, 30));
                }
            }
            case SHEEP -> {
                if (right) {
                    player.getInventory().addItem(new ItemStack(Material.WHITE_WOOL, 64));
                }
            }
            case TURTLE -> {
                if (right) {
                    String key = "turtleSlowness";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    for (LivingEntity e : player.getLocation().getNearbyLivingEntities(10)) {
                        if (e instanceof Player p && p == player) continue;
                        e.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20 * 10, 2, true, false, false));
                    }
                    am.setCooldown(player, key, cooldown(key, 20));
                }
            }
            case PIGLIN -> {
                if (right) {
                    String key = "piglinBuff";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    player.getInventory().addItem(new ItemStack(Material.GOLD_INGOT, 64));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20 * 120, 1, true, false, false));
                    am.setCooldown(player, key, cooldown(key, 60));
                }
            }
            case ZOMBIE_VILLAGER -> {
                if (right) {
                    String key = "zombieVillagerApples";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    player.getInventory().addItem(new ItemStack(Material.GOLDEN_APPLE, 32));
                    for (LivingEntity e : player.getLocation().getNearbyLivingEntities(7)) {
                        if (e instanceof Player p && p == player) continue;
                        e.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 20 * 20, 3, true, false, false));
                    }
                    am.setCooldown(player, key, cooldown(key, 60));
                }
            }
            case WITCH -> {
                if (right) {
                    String key = "witchPoison";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    for (Player p : player.getWorld().getPlayers()) {
                        if (p == player) continue;
                        if (p.getLocation().distanceSquared(player.getLocation()) <= 10 * 10) {
                            p.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 20 * 10, 9, true, false, false));
                        }
                    }
                    am.setCooldown(player, key, cooldown(key, 30));
                }
            }
            case TRADER -> {
                if (right) {
                    String key = "traderLlamas";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    for (int i = 0; i < 2; i++) {
                        Llama llama = player.getWorld().spawn(player.getLocation(), Llama.class);
                        llama.setTamed(true);
                        llama.setOwner(player);
                    }
                    am.setCooldown(player, key, cooldown(key, 120));
                }
            }
            case DROWNED -> {
                if (right) {
                    String key = "drownedTrident";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    player.getInventory().addItem(new ItemStack(Material.TRIDENT, 1));
                    am.setCooldown(player, key, cooldown(key, 60));
                }
            }
            case GHAST -> {
                if (right) {
                    String key = "ghastFireball";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    LargeFireball fb = player.launchProjectile(LargeFireball.class);
                    fb.setYield(2);
                    am.setCooldown(player, key, cooldown(key, 5));
                }
            }
            case BLAZE -> {
                if (right) {
                    String key = "blazeRods";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    player.getInventory().addItem(new ItemStack(Material.BLAZE_ROD, 12));
                    am.setCooldown(player, key, cooldown(key, 60));
                }
            }
            case CAT -> {
                if (right) {
                    String key = "catSummon";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    for (int i = 0; i < 2; i++) {
                        Cat cat = player.getWorld().spawn(player.getLocation(), Cat.class);
                        cat.setTamed(true);
                        cat.setOwner(player);
                    }
                    am.setCooldown(player, key, cooldown(key, 60));
                }
            }
            case CAMEL -> {
                if (right) {
                    String key = "camelSummon";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    Camel camel = player.getWorld().spawn(player.getLocation(), Camel.class);
                    camel.setTamed(true);
                    camel.getInventory().setSaddle(new ItemStack(Material.SADDLE));
                    am.setCooldown(player, key, cooldown(key, 120));
                }
            }
            case CREEPER -> {
                if (right) {
                    String key = "creeperTnt";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    TNTPrimed tnt = player.getWorld().spawn(player.getLocation().add(player.getLocation().getDirection()), TNTPrimed.class);
                    tnt.setFuseTicks(1);
                    tnt.setSource(player);
                    am.setCooldown(player, key, cooldown(key, 10));
                }
            }
            case WITHER -> {
                if (right) {
                    String key = "witherSkulls";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    shootWitherSkulls(player);
                    am.setCooldown(player, key, cooldown(key, 10));
                }
            }
            case WARDEN -> {
                if (right) {
                    String key = "wardenSonic";
                    if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                    wardenSonic(player);
                    am.setCooldown(player, key, cooldown(key, 10));
                }
                if (left) {
                    // grant flight and huge resistance for 2 minutes or until head removed
                    player.setAllowFlight(true);
                    player.setFlying(true);
                    player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 20 * 60 * 5, 254, true, false, false));
                }
            }
            case SLIME -> {
                String key = "slimeSize";
                if (am.isOnCooldown(player, key)) { warnCooldown(player, am, key); return; }
                if (left) {
                    applyScaleSet(player, false);
                    Bukkit.getScheduler().runTaskLater(plugin, () -> resetScale(player), 20L * 3);
                    am.setCooldown(player, key, cooldown(key, 15));
                } else if (right) {
                    applyScaleSet(player, true);
                    Bukkit.getScheduler().runTaskLater(plugin, () -> resetScale(player), 20L * 3);
                    am.setCooldown(player, key, cooldown(key, 15));
                }
            }
            case VEX -> {
                if (right) {
                    boolean spectate = plugin.getConfig().getBoolean("vex.useSpectator", true);
                    int seconds = plugin.getConfig().getInt("vex.phaseSeconds", 5);
                    if (spectate) {
                        GameMode prev = player.getGameMode();
                        player.setGameMode(GameMode.SPECTATOR);
                        Bukkit.getScheduler().runTaskLater(plugin, () -> {
                            if (player.isOnline() && plugin.getAbilityManager().isWearingHead(player)) {
                                player.setGameMode(prev);
                            }
                        }, 20L * seconds);
                    }
                }
            }
            default -> {}
        }
    }

    private void warnCooldown(Player player, AbilityManager am, String key) {
        long ms = am.getCooldownRemainingMs(player, key);
        long sec = (ms + 999) / 1000;
        player.sendActionBar(Component.text("Ability on cooldown: " + sec + "s"));
    }

    private void placeCobwebArea(Location center, int radius) {
        World world = center.getWorld();
        if (world == null) return;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                Location l = center.clone().add(dx, 0, dz);
                Block b = world.getBlockAt(l);
                if (b.getType().isAir()) {
                    b.setType(Material.COBWEB);
                }
            }
        }
    }

    private void randomTeleport(Player player, int min, int max) {
        World w = player.getWorld();
        int tries = 20;
        while (tries-- > 0) {
            double dist = min + Math.random() * (max - min);
            Vector dir = new Vector(Math.random() - 0.5, 0, Math.random() - 0.5).normalize().multiply(dist);
            Location target = player.getLocation().add(dir);
            target.setY(w.getHighestBlockYAt(target));
            if (w.getBlockAt(target).getType().isSolid()) target.add(0, 1, 0);
            if (w.getBlockAt(target).getType().isSolid()) continue;
            player.teleport(target.add(0.5, 0, 0.5));
            break;
        }
    }

    private void shootWitherSkulls(Player player) {
        Vector dir = player.getLocation().getDirection().normalize();
        for (int i = -1; i <= 1; i++) {
            WitherSkull skull = player.launchProjectile(WitherSkull.class);
            Vector vel = dir.clone().add(new Vector(i * 0.1, 0, 0));
            skull.setVelocity(vel.multiply(1.2));
            skull.setCharged(true);
        }
    }

    private void wardenSonic(Player player) {
        World w = player.getWorld();
        Location start = player.getEyeLocation();
        Vector dir = start.getDirection().normalize();
        for (int i = 0; i < 30; i++) {
            Location p = start.clone().add(dir.clone().multiply(i));
            w.spawnParticle(Particle.SONIC_BOOM, p, 1, 0, 0, 0, 0);
            for (Entity e : w.getNearbyEntities(p, 1.0, 1.0, 1.0)) {
                if (e instanceof LivingEntity le && e != player) {
                    le.damage(20.0, player);
                    le.setVelocity(dir.clone().multiply(1.2));
                }
            }
        }
        w.playSound(player.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, 1.0f, 1.0f);
    }

    private void applyScaleSet(Player player, boolean enlarge) {
        double scaleMul = plugin.getConfig().getDouble(enlarge ? "slime.enlarge.scaleMultiplier" : "slime.shrink.scaleMultiplier", enlarge ? 1.5 : 0.5);
        double speedMul = plugin.getConfig().getDouble(enlarge ? "slime.enlarge.moveSpeedMultiplier" : "slime.shrink.moveSpeedMultiplier", enlarge ? 1.25 : 0.75);
        double entityRangeMul = plugin.getConfig().getDouble(enlarge ? "slime.enlarge.entityRangeMultiplier" : "slime.shrink.entityRangeMultiplier", enlarge ? 1.25 : 0.75);
        double blockRangeMul = plugin.getConfig().getDouble(enlarge ? "slime.enlarge.blockRangeMultiplier" : "slime.shrink.blockRangeMultiplier", enlarge ? 1.25 : 0.75);
        int jumpAmp = plugin.getConfig().getInt(enlarge ? "slime.enlarge.jumpBoostAmplifier" : "slime.shrink.jumpBoostAmplifier", enlarge ? 2 : -1);

        setAttributeMultiplier(player, Attribute.GENERIC_SCALE, scaleMul);
        setAttributeMultiplier(player, Attribute.GENERIC_MOVEMENT_SPEED, speedMul);
        setAttributeMultiplier(player, Attribute.PLAYER_ENTITY_INTERACTION_RANGE, entityRangeMul);
        setAttributeMultiplier(player, Attribute.PLAYER_BLOCK_INTERACTION_RANGE, blockRangeMul);

        if (jumpAmp >= 0) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 20 * 3, jumpAmp, true, false, false));
        }
    }

    private void resetScale(Player player) {
        resetAttribute(player, Attribute.GENERIC_SCALE);
        resetAttribute(player, Attribute.GENERIC_MOVEMENT_SPEED);
        resetAttribute(player, Attribute.PLAYER_ENTITY_INTERACTION_RANGE);
        resetAttribute(player, Attribute.PLAYER_BLOCK_INTERACTION_RANGE);
        player.removePotionEffect(PotionEffectType.JUMP_BOOST);
    }

    private void setAttributeMultiplier(Player player, Attribute attribute, double multiplier) {
        AttributeInstance inst = player.getAttribute(attribute);
        if (inst == null) return;
        double base = inst.getBaseValue();
        if (base <= 0) base = 1.0;
        inst.setBaseValue(base * multiplier);
    }

    private void resetAttribute(Player player, Attribute attribute) {
        AttributeInstance inst = player.getAttribute(attribute);
        if (inst == null) return;
        double def = switch (attribute) {
            case GENERIC_SCALE -> 1.0;
            case GENERIC_MOVEMENT_SPEED -> 0.1;
            case PLAYER_ENTITY_INTERACTION_RANGE -> 3.0;
            case PLAYER_BLOCK_INTERACTION_RANGE -> 4.5;
            default -> inst.getDefaultValue();
        };
        inst.setBaseValue(def);
    }
}
