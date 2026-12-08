package com.hhunter.stardredger.registry;

import java.util.List;

/**
 * Table of the aberrant fish based on other fishing mods' fish: one per fish of Aquaculture, Tide,
 * Hybrid Aquatic, Unusual Fish Mod and Nether Depths Upgrade. Their catch data lives in
 * data/stardredger/starcatcher/fish and only loads when the base fish's mod is present.
 *
 * Atributes:
 *     ENTRIES: Every modded aberrant fish, grouped by mod.
 */
public final class ModdedAberrantFish {
    /**
     * Reward tier of a fish's Deep Angler request.
     *
     * Atributes:
     *     emeralds: Emeralds paid for the fish.
     *     plating: True to pay the bonus in abyssal hull plating, false in reinforced planks.
     *     bonusCount: Number of bonus blocks paid.
     */
    public enum Tier {
        RARE(8, false, 6),
        EPIC(14, true, 3),
        LEGENDARY(18, true, 5);

        public final int emeralds;
        public final boolean plating;
        public final int bonusCount;

        Tier(int emeralds, boolean plating, int bonusCount) {
            this.emeralds = emeralds;
            this.plating = plating;
            this.bonusCount = bonusCount;
        }
    }

    /**
     * One modded aberrant fish.
     *
     * Atributes:
     *     name: Item id path.
     *     requiredModId: Id of the mod whose fish it is based on.
     *     tier: Reward tier of its Deep Angler request.
     */
    public record Entry(String name, String requiredModId, Tier tier) {
    }

    public static final List<Entry> ENTRIES = List.of(
            // Aquaculture.
            new Entry("tendril_catfish", "aquaculture", Tier.EPIC),
            new Entry("two_faced_halibut", "aquaculture", Tier.RARE),
            new Entry("molar_piranha", "aquaculture", Tier.EPIC),
            new Entry("petrified_arapaima", "aquaculture", Tier.RARE),
            new Entry("withered_smallmouth_bass", "aquaculture", Tier.RARE),
            new Entry("skinless_bluegill", "aquaculture", Tier.RARE),
            new Entry("hollow_brown_trout", "aquaculture", Tier.RARE),
            new Entry("split_carp", "aquaculture", Tier.RARE),
            new Entry("fanged_gar", "aquaculture", Tier.RARE),
            new Entry("bleached_minnow", "aquaculture", Tier.RARE),
            new Entry("many_eyed_muskellunge", "aquaculture", Tier.RARE),
            new Entry("staring_perch", "aquaculture", Tier.RARE),
            new Entry("weeping_bayad", "aquaculture", Tier.RARE),
            new Entry("skinless_boulti", "aquaculture", Tier.RARE),
            new Entry("cracked_capitaine", "aquaculture", Tier.RARE),
            new Entry("cracked_synodontis", "aquaculture", Tier.EPIC),
            new Entry("tendriled_atlantic_cod", "aquaculture", Tier.RARE),
            new Entry("barbed_blackfish", "aquaculture", Tier.RARE),
            new Entry("bleached_pacific_halibut", "aquaculture", Tier.RARE),
            new Entry("rotting_atlantic_herring", "aquaculture", Tier.RARE),
            new Entry("staring_pink_salmon", "aquaculture", Tier.EPIC),
            new Entry("skinless_pollock", "aquaculture", Tier.RARE),
            new Entry("grinning_rainbow_trout", "aquaculture", Tier.RARE),
            new Entry("barbed_jellyfish", "aquaculture", Tier.RARE),
            new Entry("tendriled_red_grouper", "aquaculture", Tier.RARE),
            new Entry("cracked_tuna", "aquaculture", Tier.RARE),
            new Entry("veined_tambaqui", "aquaculture", Tier.RARE),
            new Entry("weeping_goldfish", "aquaculture", Tier.RARE),
            // Tide.
            new Entry("gaping_shark", "tide", Tier.EPIC),
            new Entry("bone_sturgeon", "tide", Tier.RARE),
            new Entry("false_lure_anglerfish", "tide", Tier.RARE),
            new Entry("cracked_magma_mackerel", "tide", Tier.RARE),
            new Entry("split_yellow_perch", "tide", Tier.RARE),
            new Entry("weeping_largemouth_bass", "tide", Tier.RARE),
            new Entry("bleached_smallmouth_bass", "tide", Tier.RARE),
            new Entry("staring_pike", "tide", Tier.RARE),
            new Entry("barbed_brook_trout", "tide", Tier.RARE),
            new Entry("bloated_white_crappie", "tide", Tier.RARE),
            new Entry("skinless_black_crappie", "tide", Tier.RARE),
            new Entry("barbed_carp", "tide", Tier.RARE),
            new Entry("grinning_walleye", "tide", Tier.RARE),
            new Entry("barbed_rainbow_trout", "tide", Tier.RARE),
            new Entry("weeping_frostbite_flounder", "tide", Tier.RARE),
            new Entry("split_bluegill", "tide", Tier.RARE),
            new Entry("hollow_guppy", "tide", Tier.RARE),
            new Entry("barbed_catfish", "tide", Tier.RARE),
            new Entry("weeping_blossom_bass", "tide", Tier.RARE),
            new Entry("staring_arapaima", "tide", Tier.RARE),
            new Entry("cracked_mirage_catfish", "tide", Tier.EPIC),
            new Entry("rotting_sand_tiger_shark", "tide", Tier.RARE),
            new Entry("riddled_slimy_salmon", "tide", Tier.RARE),
            new Entry("glowing_mooneye", "tide", Tier.EPIC),
            new Entry("grinning_bull_shark", "tide", Tier.EPIC),
            new Entry("bleached_mackerel", "tide", Tier.RARE),
            new Entry("split_ocean_perch", "tide", Tier.RARE),
            new Entry("withered_tuna", "tide", Tier.RARE),
            new Entry("staring_red_snapper", "tide", Tier.RARE),
            new Entry("many_eyed_snook", "tide", Tier.RARE),
            new Entry("hollow_anchovy", "tide", Tier.RARE),
            new Entry("barbed_flounder", "tide", Tier.RARE),
            new Entry("riddled_angelfish", "tide", Tier.RARE),
            new Entry("tendriled_mahi_mahi", "tide", Tier.RARE),
            new Entry("cracked_sailfish", "tide", Tier.RARE),
            new Entry("cracked_swordfish", "tide", Tier.RARE),
            new Entry("grinning_spore_stalker", "tide", Tier.RARE),
            new Entry("weeping_manta_ray", "tide", Tier.RARE),
            new Entry("fanged_aquathorn", "tide", Tier.EPIC),
            new Entry("barbed_neptune_koi", "tide", Tier.EPIC),
            new Entry("staring_pluto_snail", "tide", Tier.EPIC),
            new Entry("bleached_sun_emblem", "tide", Tier.EPIC),
            new Entry("weeping_saturn_cuttlefish", "tide", Tier.EPIC),
            new Entry("bleached_marstilus", "tide", Tier.EPIC),
            new Entry("rotting_uranias_pisces", "tide", Tier.EPIC),
            new Entry("bleached_shooting_starfish", "tide", Tier.LEGENDARY),
            new Entry("fanged_coelacanth", "tide", Tier.LEGENDARY),
            new Entry("staring_cave_eel", "tide", Tier.RARE),
            new Entry("many_eyed_deep_grouper", "tide", Tier.RARE),
            new Entry("riddled_cave_crawler", "tide", Tier.RARE),
            new Entry("weeping_glowfish", "tide", Tier.RARE),
            new Entry("weeping_iron_tetra", "tide", Tier.RARE),
            new Entry("many_eyed_gilded_minnow", "tide", Tier.RARE),
            new Entry("riddled_windbass", "tide", Tier.EPIC),
            new Entry("riddled_devils_hole_pupfish", "tide", Tier.LEGENDARY),
            new Entry("weeping_dripstone_darter", "tide", Tier.RARE),
            new Entry("staring_bedrock_tetra", "tide", Tier.RARE),
            new Entry("hollow_luminescent_jellyfish", "tide", Tier.RARE),
            new Entry("bloated_crystalline_carp", "tide", Tier.RARE),
            new Entry("bloated_shadow_snapper", "tide", Tier.RARE),
            new Entry("veined_abyss_angler", "tide", Tier.RARE),
            new Entry("tendriled_lapis_lanternfish", "tide", Tier.RARE),
            new Entry("veined_crystal_shrimp", "tide", Tier.RARE),
            new Entry("staring_midas_fish", "tide", Tier.LEGENDARY),
            new Entry("withered_chasm_eel", "tide", Tier.EPIC),
            new Entry("cracked_echo_snapper", "tide", Tier.EPIC),
            new Entry("fanged_ember_koi", "tide", Tier.RARE),
            new Entry("grinning_ash_perch", "tide", Tier.RARE),
            new Entry("many_eyed_obsidian_pike", "tide", Tier.RARE),
            new Entry("bleached_volcano_tuna", "tide", Tier.RARE),
            new Entry("riddled_crimson_fangjaw", "tide", Tier.RARE),
            new Entry("bleached_warped_guppy", "tide", Tier.RARE),
            new Entry("veined_soulscale", "tide", Tier.RARE),
            new Entry("tendriled_witherfin", "tide", Tier.RARE),
            new Entry("split_inferno_guppy", "tide", Tier.RARE),
            new Entry("riddled_blazing_swordfish", "tide", Tier.EPIC),
            new Entry("riddled_amber_rockfish", "tide", Tier.RARE),
            new Entry("cracked_pale_clubfish", "tide", Tier.RARE),
            new Entry("staring_enderfin", "tide", Tier.RARE),
            new Entry("fanged_incandescent_larva", "tide", Tier.RARE),
            new Entry("withered_bedrock_bug", "tide", Tier.RARE),
            new Entry("many_eyed_sleepy_carp", "tide", Tier.RARE),
            new Entry("fanged_chorus_cod", "tide", Tier.RARE),
            new Entry("rotting_ender_glider", "tide", Tier.RARE),
            new Entry("fanged_endergazer", "tide", Tier.RARE),
            new Entry("riddled_blue_neonfish", "tide", Tier.RARE),
            new Entry("tendriled_judgment_fish", "tide", Tier.RARE),
            new Entry("bleached_deep_blue", "tide", Tier.RARE),
            new Entry("bloated_violet_carp", "tide", Tier.RARE),
            new Entry("veined_nephrosilu", "tide", Tier.RARE),
            new Entry("riddled_red_40", "tide", Tier.RARE),
            new Entry("glowing_dutchman_sock", "tide", Tier.RARE),
            new Entry("hollow_vengeance", "tide", Tier.RARE),
            new Entry("split_pentapus", "tide", Tier.RARE),
            new Entry("bloated_elytrout", "tide", Tier.RARE),
            new Entry("split_mantyvern", "tide", Tier.EPIC),
            new Entry("fanged_snatcher_squid", "tide", Tier.EPIC),
            new Entry("bloated_darkness_eater", "tide", Tier.EPIC),
            new Entry("tendriled_shadow_shark", "tide", Tier.EPIC),
            new Entry("many_eyed_voidseeker", "tide", Tier.LEGENDARY),
            new Entry("bloated_alpha_fish", "tide", Tier.LEGENDARY),
            new Entry("veined_dragon_fish", "tide", Tier.LEGENDARY),
            // Hybrid Aquatic.
            new Entry("endless_oarfish", "hybrid_aquatic", Tier.EPIC),
            new Entry("eclipsed_sunfish", "hybrid_aquatic", Tier.EPIC),
            new Entry("nested_jaw_moray", "hybrid_aquatic", Tier.RARE),
            new Entry("blind_barreleye", "hybrid_aquatic", Tier.RARE),
            new Entry("grinning_clownfish", "hybrid_aquatic", Tier.RARE),
            new Entry("tendriled_surgeonfish", "hybrid_aquatic", Tier.RARE),
            new Entry("hollow_blowfish", "hybrid_aquatic", Tier.RARE),
            new Entry("glowing_boxfish", "hybrid_aquatic", Tier.RARE),
            new Entry("cracked_damselfish", "hybrid_aquatic", Tier.RARE),
            new Entry("bloated_blue_spotted_stingray", "hybrid_aquatic", Tier.RARE),
            new Entry("weeping_spotted_eagle_ray", "hybrid_aquatic", Tier.RARE),
            new Entry("bloated_lionfish", "hybrid_aquatic", Tier.RARE),
            new Entry("rotting_needlefish", "hybrid_aquatic", Tier.RARE),
            new Entry("withered_stonefish", "hybrid_aquatic", Tier.RARE),
            new Entry("barbed_parrotfish", "hybrid_aquatic", Tier.RARE),
            new Entry("bleached_seahorse", "hybrid_aquatic", Tier.RARE),
            new Entry("barbed_triggerfish", "hybrid_aquatic", Tier.RARE),
            new Entry("veined_flying_fish", "hybrid_aquatic", Tier.RARE),
            new Entry("cracked_anglerfish", "hybrid_aquatic", Tier.RARE),
            new Entry("withered_dragonfish", "hybrid_aquatic", Tier.RARE),
            new Entry("barbed_coelacanth", "hybrid_aquatic", Tier.RARE),
            new Entry("many_eyed_ratfish", "hybrid_aquatic", Tier.RARE),
            new Entry("bloated_snailfish", "hybrid_aquatic", Tier.RARE),
            new Entry("withered_john_dory", "hybrid_aquatic", Tier.RARE),
            new Entry("rotting_flashlight_fish", "hybrid_aquatic", Tier.RARE),
            new Entry("tendriled_squirrelfish", "hybrid_aquatic", Tier.RARE),
            new Entry("glowing_tuna", "hybrid_aquatic", Tier.RARE),
            new Entry("bleached_mahi", "hybrid_aquatic", Tier.RARE),
            new Entry("weeping_mackerel", "hybrid_aquatic", Tier.RARE),
            new Entry("veined_herring", "hybrid_aquatic", Tier.RARE),
            new Entry("rotting_sea_bass", "hybrid_aquatic", Tier.RARE),
            new Entry("fanged_sheepshead_wrasse", "hybrid_aquatic", Tier.RARE),
            new Entry("withered_pearlfish", "hybrid_aquatic", Tier.RARE),
            new Entry("barbed_rockfish", "hybrid_aquatic", Tier.RARE),
            new Entry("tendriled_opah", "hybrid_aquatic", Tier.RARE),
            new Entry("split_goldfish", "hybrid_aquatic", Tier.RARE),
            new Entry("fanged_carp", "hybrid_aquatic", Tier.RARE),
            new Entry("veined_golden_dorado", "hybrid_aquatic", Tier.RARE),
            new Entry("weeping_oscar", "hybrid_aquatic", Tier.RARE),
            new Entry("rotting_neon_tetra", "hybrid_aquatic", Tier.RARE),
            new Entry("glowing_tiger_barb", "hybrid_aquatic", Tier.RARE),
            new Entry("staring_betta", "hybrid_aquatic", Tier.RARE),
            new Entry("bloated_danio", "hybrid_aquatic", Tier.RARE),
            new Entry("glowing_gourami", "hybrid_aquatic", Tier.RARE),
            new Entry("tendriled_discus", "hybrid_aquatic", Tier.RARE),
            new Entry("bloated_pleco", "hybrid_aquatic", Tier.RARE),
            // Unusual Fish Mod.
            new Entry("seeing_sailfin", "unusualfishmod", Tier.EPIC),
            new Entry("split_demon_herring", "unusualfishmod", Tier.RARE),
            new Entry("rotten_picklefish", "unusualfishmod", Tier.RARE),
            new Entry("cleaver_hatchetfish", "unusualfishmod", Tier.RARE),
            new Entry("cracked_aero_mono", "unusualfishmod", Tier.RARE),
            new Entry("riddled_beaked_herring", "unusualfishmod", Tier.RARE),
            new Entry("cracked_frosty_fin", "unusualfishmod", Tier.EPIC),
            new Entry("riddled_circus_fish", "unusualfishmod", Tier.RARE),
            new Entry("tendriled_copperflame_anthias", "unusualfishmod", Tier.RARE),
            new Entry("hollow_forkfish", "unusualfishmod", Tier.RARE),
            new Entry("withered_amber_goby", "unusualfishmod", Tier.RARE),
            new Entry("split_sneep_snorp", "unusualfishmod", Tier.RARE),
            new Entry("many_eyed_duality_damselfish", "unusualfishmod", Tier.RARE),
            new Entry("riddled_spindlefish", "unusualfishmod", Tier.LEGENDARY),
            new Entry("staring_triple_twirl_pleco", "unusualfishmod", Tier.RARE),
            new Entry("hollow_bark_angelfish", "unusualfishmod", Tier.RARE),
            new Entry("bloated_drooping_gourami", "unusualfishmod", Tier.RARE),
            new Entry("fanged_sailor_barb", "unusualfishmod", Tier.RARE),
            new Entry("withered_eyelash", "unusualfishmod", Tier.RARE),
            // Nether Depths Upgrade.
            new Entry("lidless_eyeball_fish", "netherdepthsupgrade", Tier.EPIC),
            new Entry("ashen_searing_cod", "netherdepthsupgrade", Tier.RARE),
            new Entry("screaming_soulsucker", "netherdepthsupgrade", Tier.EPIC),
            new Entry("boiling_pufferfish", "netherdepthsupgrade", Tier.EPIC),
            new Entry("many_eyed_bonefish", "netherdepthsupgrade", Tier.RARE),
            new Entry("many_eyed_blazefish", "netherdepthsupgrade", Tier.LEGENDARY),
            new Entry("staring_glowdine", "netherdepthsupgrade", Tier.RARE),
            new Entry("hollow_magmacubefish", "netherdepthsupgrade", Tier.RARE),
            new Entry("bleached_obsidianfish", "netherdepthsupgrade", Tier.RARE),
            new Entry("tendriled_wither_bonefish", "netherdepthsupgrade", Tier.EPIC)
    );

    private ModdedAberrantFish() {
    }
}
