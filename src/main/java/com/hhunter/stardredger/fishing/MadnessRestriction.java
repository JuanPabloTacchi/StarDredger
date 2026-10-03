package com.hhunter.stardredger.fishing;

import com.hhunter.stardredger.madness.Madness;
import com.hhunter.stardredger.registry.ModFishRestrictions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

/**
 * Starcatcher fish restriction "stardredger:madness": the fish needs a minimum madness and gets
 * likelier the more maddened the fisher is.
 *
 * Atributes:
 *     CODEC: Codec of the restriction in fish data files.
 *     minMadness: Madness below which the fish cannot be caught.
 *     chancePerMadness: Chance added per point of madness.
 */
public class MadnessRestriction extends AbstractFishRestriction {
    public static final MapCodec<MadnessRestriction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.FLOAT.optionalFieldOf("min_madness", 0.0F).forGetter(o -> o.minMadness),
            Codec.FLOAT.optionalFieldOf("chance_per_madness", 0.0F).forGetter(o -> o.chancePerMadness),
            Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
    ).apply(instance, MadnessRestriction::new));

    private final float minMadness;
    private final float chancePerMadness;

    /**
     * Creates the restriction.
     *
     * Args:
     *     minMadness: Madness below which the fish cannot be caught.
     *     chancePerMadness: Chance added per point of madness.
     *     translationOverride: Guide text replacing the default description, or empty.
     */
    public MadnessRestriction(float minMadness, float chancePerMadness, String translationOverride) {
        super(translationOverride);
        this.minMadness = minMadness;
        this.chancePerMadness = chancePerMadness;
    }

    @Override
    public MapCodec<? extends AbstractFishRestriction> codec() {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> getRegistryHolder() {
        return ModFishRestrictions.MADNESS;
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context) {
        // Area listings and radars show what could bite, regardless of the player's current state.
        if (context == Context.RADAR || context == Context.GUIDE_FISHES_IN_AREA) return 0;

        Player player = entity instanceof FishingBobEntity bob ? bob.player : entity instanceof Player p ? p : null;
        if (player == null) return 0;

        float madness = Madness.get(player);
        if (madness < minMadness) return -9999;
        // Starcatcher applies every restriction twice, so each pass adds half of the bonus.
        return Math.round(madness * chancePerMadness / 2.0F);
    }

    @Override
    public MutableComponent getDescriptionPrefix() {
        return Component.translatable("gui.stardredger.guide.madness");
    }

    @Override
    public MutableComponent getNonOverriddenDescription(Level level, FishProperties fp, @NotNull Player player, Context context) {
        return minMadness > 0
                ? Component.translatable("gui.stardredger.guide.madness.min", Math.round(minMadness))
                : Component.translatable("gui.stardredger.guide.madness.any");
    }
}
