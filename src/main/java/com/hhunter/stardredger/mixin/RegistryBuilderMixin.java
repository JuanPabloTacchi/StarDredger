package com.hhunter.stardredger.mixin;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegistryBuilder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Raises the id cap of Starcatcher's datapack fish registry so StarDredger's aberrant fish fit
 * alongside Starcatcher's own fish and its compat packs.
 *
 * Atributes:
 *     FISH_REGISTRY: Id of Starcatcher's fish registry, compared by name so Starcatcher's classes are not loaded early.
 *     FISH_REGISTRY_MAX_ID: Lowest id cap allowed for Starcatcher's fish registry.
 */
@Mixin(value = RegistryBuilder.class, remap = false)
public abstract class RegistryBuilderMixin<T> {
    private static final ResourceLocation FISH_REGISTRY = ResourceLocation.fromNamespaceAndPath("starcatcher", "fish");
    private static final int FISH_REGISTRY_MAX_ID = 4096;

    @Shadow
    @Final
    private ResourceKey<? extends Registry<T>> registryKey;

    /**
     * Raises the requested id cap when the builder is Starcatcher's fish registry.
     *
     * Args:
     *     maxId: Id cap requested by the registry's owner.
     *
     * Returns:
     *     The requested cap, or FISH_REGISTRY_MAX_ID if that is higher and this is the fish registry.
     */
    @ModifyVariable(method = "maxId", at = @At("HEAD"), argsOnly = true)
    private int stardredger$raiseFishRegistryMaxId(int maxId) {
        if (FISH_REGISTRY.equals(registryKey.location())) return Math.max(maxId, FISH_REGISTRY_MAX_ID);
        return maxId;
    }
}
