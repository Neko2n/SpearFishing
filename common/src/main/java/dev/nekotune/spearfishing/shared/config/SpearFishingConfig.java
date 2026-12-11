package dev.nekotune.spearfishing.shared.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Configs using NeoForge's config API
 */
public final class SpearFishingConfig {

    /** Registered as {@code ModConfig.Type.STARTUP} */
    public static final ModConfigSpec STARTUP_SPEC;

    /** Registered as {@code ModConfig.Type.COMMON} */
    public static final ModConfigSpec SPEC;

    // Startup
    public static final ModConfigSpec.IntValue WOODEN_SPEAR_DURABILITY;
    public static final ModConfigSpec.IntValue HARPOON_DURABILITY;

    // Common
    public static final ModConfigSpec.DoubleValue SPEAR_PREY_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue SPEAR_WATER_INERTIA;
    public static final ModConfigSpec.BooleanValue SPEAR_QUICK_PICKUP;
    public static final ModConfigSpec.BooleanValue FISHERMEN_SELL_SPEARS;
    public static final ModConfigSpec.BooleanValue HARPOON_PHYSICS;
    public static final ModConfigSpec.DoubleValue HARPOON_RETRACT_SPEED;
    public static final ModConfigSpec.DoubleValue MAX_HARPOON_DISTANCE;

    static {
        final ModConfigSpec.Builder startup = new ModConfigSpec.Builder();

        // Read when items are registered, which is before common configs load
        WOODEN_SPEAR_DURABILITY = startup
                .comment("Durability of pikes.")
                .translation("config.spearfishing.wooden_spear_durability")
                .gameRestart()
                .defineInRange("wooden_spear_durability", 64, 1, Integer.MAX_VALUE);

        HARPOON_DURABILITY = startup
                .comment("Durability of harpoons.")
                .translation("config.spearfishing.harpoon_durability")
                .gameRestart()
                .defineInRange("harpoon_durability", 250, 1, Integer.MAX_VALUE);

        STARTUP_SPEC = startup.build();
    }

    static {
        final ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        SPEAR_PREY_DAMAGE_MULTIPLIER = builder
                .comment("Multiplier applied to damage dealt to fish and squid.")
                .translation("config.spearfishing.spear_prey_damage_multiplier")
                .defineInRange("spear_prey_damage_multiplier", 3.0D, 1.0D, Double.MAX_VALUE);

        SPEAR_WATER_INERTIA = builder
                .comment("Relative speed of thrown spears underwater.",
                        "Lower values make spears slow down faster in water.",
                        "A value of 1 makes spears travel through water as if it were air; a value of 0 makes spears instantly stop in water.")
                .translation("config.spearfishing.spear_water_inertia")
                .defineInRange("spear_water_inertia", 0.9D, 0.0D, 1.0D);

        SPEAR_QUICK_PICKUP = builder
                .comment(
                        "Whether items dropped by mobs should be instantly added to the player's inventory when using a spear.")
                .translation("config.spearfishing.spear_quick_pickup")
                .define("spear_quick_pickup", true);

        FISHERMEN_SELL_SPEARS = builder
                .comment("Whether fisherman villagers offer spears as a trade.")
                .translation("config.spearfishing.fishermen_sell_spears")
                .define("fisherman_sells_spears", true);

        HARPOON_PHYSICS = builder
                .comment("Whether harpoons should collide with tiles while recalling.")
                .translation("config.spearfishing.harpoon_physics")
                .define("harpoon_physics", true);

        HARPOON_RETRACT_SPEED = builder
                .comment("How fast a harpoon should retract while crouching.",
                        "0 = no retraction, 1 = loyalty I, 2 = loyalty II, ...")
                .translation("config.spearfishing.harpoon_retract_speed")
                .defineInRange("harpoon_retract_speed", 2D, 0.0D, Float.MAX_VALUE);

        MAX_HARPOON_DISTANCE = builder
                .comment("How far away from its owner a harpoon should be able to travel, in blocks.",
                        "Set to 0 for no limit.")
                .translation("config.spearfishing.max_harpoon_distance")
                .defineInRange("max_harpoon_distance", 32D, 0.0D, Float.MAX_VALUE);

        SPEC = builder.build();
    }

    private SpearFishingConfig() {
    }
}
