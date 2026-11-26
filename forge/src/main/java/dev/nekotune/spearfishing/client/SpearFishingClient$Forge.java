package dev.nekotune.spearfishing.client;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client entry point, called by {@link SpearFishing$Forge} on the physical client only.
 */
public final class SpearFishingClient$Forge {

    public static void init(final IEventBus eventBus) {
        SpearFishingClient.init();

        eventBus.addListener((final EntityRenderersEvent.RegisterRenderers event) ->
                SpearFishingClient.registerEntityRenderers(event::registerEntityRenderer));

        eventBus.addListener((final FMLClientSetupEvent event) -> event.enqueueWork(
                () -> SpearFishingClient.registerItemProperties(ItemProperties::register)));
    }

    private SpearFishingClient$Forge() {
    }
}
