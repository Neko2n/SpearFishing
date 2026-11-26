package dev.nekotune.spearfishing.shared.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Configs using Forge's config API (Forge Config API Port on Fabric)
 */
public final class SpearFishingConfig {

    /** Registered as {@code ModConfig.Type.COMMON} */
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue SPEAR_PREY_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue SPEAR_WATER_INERTIA;
    public static final ForgeConfigSpec.BooleanValue SPEAR_QUICK_PICKUP;
    public static final ForgeConfigSpec.BooleanValue FISHERMEN_SELL_SPEARS;

    static {
        final ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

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

        SPEC = builder.build();
    }

    private SpearFishingConfig() {
    }
}
