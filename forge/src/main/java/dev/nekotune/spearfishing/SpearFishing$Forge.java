package dev.nekotune.spearfishing;

import dev.nekotune.spearfishing.client.SpearFishingClient$Forge;
import dev.nekotune.spearfishing.shared.logic.BuildCreativeTabs;
import dev.nekotune.spearfishing.platform.Services;
import dev.nekotune.spearfishing.shared.config.SpearFishingConfig;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(SpearFishing.MOD_ID)
public class SpearFishing$Forge {

    public SpearFishing$Forge(final FMLJavaModLoadingContext context) {
        final IEventBus eventBus = context.getModEventBus();

        Services.init(this.getClass().getClassLoader());
        context.registerConfig(ModConfig.Type.COMMON, SpearFishingConfig.SPEC);
        SpearFishing.init();

        eventBus.addListener((final BuildCreativeModeTabContentsEvent event) ->
                BuildCreativeTabs.addItems(event.getTabKey(), event));

        if (FMLEnvironment.dist.isClient()) {
            SpearFishingClient$Forge.init(eventBus);
        }
    }
}
