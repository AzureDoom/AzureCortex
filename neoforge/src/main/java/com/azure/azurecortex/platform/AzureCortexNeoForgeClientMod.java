package com.azure.azurecortex.platform;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Objects;

import com.azure.azurecortex.AzureCortex;
import com.azure.azurecortex.example.ExampleRegistry;

@EventBusSubscriber(modid = AzureCortex.MOD_ID, value = Dist.CLIENT)
public class AzureCortexNeoForgeClientMod {

    @SubscribeEvent
    public static void registerRenderers(final RegisterEvent event) {
        if (event.getRegistryKey().equals(ClientRegistries.ENTITY_RENDERER)) {
            registerEntityRenderer(ExampleRegistry.CORTEX_SKELETON.get(), SkeletonRenderer::new);
            registerEntityRenderer(ExampleRegistry.CORTEX_ZOMBIE.get(), ZombieRenderer::new);
            registerEntityRenderer(ExampleRegistry.CORTEX_SPIDER.get(), SpiderRenderer::new);
        }
    }

    private static <T extends Entity> void registerEntityRenderer(
        EntityType<? extends T> type,
        EntityRendererProvider<T> provider
    ) {
        Registry.register(
            BuiltInClientRegistries.ENTITY_RENDERER,
            Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.getKey(type)),
            (EntityRendererProvider<T>) provider::create
        );
    }
}
