package com.hhunter.stardredger.registry;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.fishing.MadnessRestriction;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Fish restriction types added to Starcatcher by StarDredger, usable in fish data files.
 *
 * Atributes:
 *     FISH_RESTRICTIONS: Deferred register into Starcatcher's fish restriction registry.
 *     MADNESS: "stardredger:madness", fish that need and favor madness.
 */
public final class ModFishRestrictions {
    public static final DeferredRegister<AbstractFishRestriction> FISH_RESTRICTIONS =
            DeferredRegister.create(Starcatcher.FISH_RESTRICTIONS_REGISTRY, StarDredger.MOD_ID);

    public static final DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> MADNESS =
            FISH_RESTRICTIONS.register("madness", () -> new MadnessRestriction(0.0F, 0.0F, ""));

    private ModFishRestrictions() {
    }
}
