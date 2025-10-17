package me.raja.mobhead.head;

import org.bukkit.entity.EntityType;

public enum HeadType {
    CHICKEN(EntityType.CHICKEN),
    SPIDER(EntityType.SPIDER),
    ENDERMAN(EntityType.ENDERMAN),
    ELDER_GUARDIAN(EntityType.ELDER_GUARDIAN),
    EVOKER(EntityType.EVOKER),
    ALLAY(EntityType.ALLAY),
    VILLAGER(EntityType.VILLAGER),
    HORSE(EntityType.HORSE),
    WOLF(EntityType.WOLF),
    AXOLOTL(EntityType.AXOLOTL),
    COW(EntityType.COW),
    FROG(EntityType.FROG),
    PIG(EntityType.PIG),
    SHEEP(EntityType.SHEEP),
    IRONMAN(null), // custom
    PUFFERFISH(EntityType.PUFFERFISH),
    TURTLE(EntityType.TURTLE),
    PIGLIN(EntityType.PIGLIN),
    ZOMBIE_VILLAGER(EntityType.ZOMBIE_VILLAGER),
    WITCH(EntityType.WITCH),
    TRADER(EntityType.WANDERING_TRADER),
    DROWNED(EntityType.DROWNED),
    GHAST(EntityType.GHAST),
    MAGMA_CUBE(EntityType.MAGMA_CUBE),
    BLAZE(EntityType.BLAZE),
    CAT(EntityType.CAT),
    CAMEL(EntityType.CAMEL),
    GOAT(EntityType.GOAT),
    ZOMBIE(EntityType.ZOMBIE),
    VEX(EntityType.VEX),
    CREEPER(EntityType.CREEPER),
    WITHER(EntityType.WITHER),
    WARDEN(EntityType.WARDEN),
    SKELETON(EntityType.SKELETON);

    private final EntityType entityType;

    HeadType(EntityType entityType) {
        this.entityType = entityType;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public static HeadType fromEntityType(EntityType type) {
        for (HeadType ht : values()) {
            if (ht.entityType == type) return ht;
        }
        return null;
    }
}
