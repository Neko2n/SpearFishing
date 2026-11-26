package dev.nekotune.spearfishing.shared.registry;

import dev.nekotune.spearfishing.shared.registry.content.ModEntityTypes;
import dev.nekotune.spearfishing.shared.registry.content.ModItems;

public final class ModRegistries {

    public static void init() {
        ModItems.init();
        ModEntityTypes.init();
        ModSoundEvents.init();
    }

    private ModRegistries() {
    }
}
