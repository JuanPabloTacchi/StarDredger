package com.hhunter.stardredger.economy;

import com.hhunter.stardredger.registry.ModItems;
import com.hhunter.stardredger.registry.ModVillagers;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

import java.util.List;
import java.util.Optional;

/**
 * Trades of the Deep Angler: buys fish and aberrant fish, sells calming tea and reinforced ship
 * blocks, some of them paid with aberrant fish.
 */
public final class DeepAnglerTrades {
    private static final int NOVICE = 1;
    private static final int APPRENTICE = 2;
    private static final int JOURNEYMAN = 3;
    private static final int EXPERT = 4;
    private static final int MASTER = 5;
    private static final float PRICE_MULTIPLIER = 0.05F;

    private DeepAnglerTrades() {
    }

    /**
     * Adds the Deep Angler's trades, level by level.
     *
     * Args:
     *     event: Villager trades event, fired once per profession.
     */
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != ModVillagers.DEEP_ANGLER.get()) return;
        var trades = event.getTrades();

        add(trades.get(NOVICE),
                trade(new ItemCost(Items.COD, 6), Optional.empty(), new ItemStack(Items.EMERALD), 16, 2),
                trade(new ItemCost(Items.EMERALD, 2), Optional.empty(), new ItemStack(ModItems.CALMING_TEA.get()), 12, 1));
        add(trades.get(APPRENTICE),
                trade(new ItemCost(ModItems.THREE_EYED_COD.get()), Optional.empty(), new ItemStack(Items.EMERALD, 3), 12, 10),
                trade(new ItemCost(Items.EMERALD, 4), Optional.empty(), new ItemStack(ModItems.REINFORCED_PLANKS.get(), 4), 16, 5));
        add(trades.get(JOURNEYMAN),
                trade(new ItemCost(ModItems.HOLLOW_SALMON.get()), Optional.empty(), new ItemStack(Items.EMERALD, 4), 12, 15),
                trade(new ItemCost(ModItems.THREE_EYED_COD.get(), 2), cost(Items.EMERALD, 2),
                        new ItemStack(ModItems.REINFORCED_PLANKS.get(), 8), 12, 15));
        add(trades.get(EXPERT),
                trade(new ItemCost(ModItems.WEEPING_ANGELFISH.get()), Optional.empty(), new ItemStack(Items.EMERALD, 6), 12, 20),
                trade(new ItemCost(Items.EMERALD, 8), Optional.empty(), new ItemStack(ModItems.ABYSSAL_HULL_PLATING.get(), 2), 12, 20));
        add(trades.get(MASTER),
                trade(new ItemCost(ModItems.GRINNING_PUFFERFISH.get()), cost(Items.EMERALD, 4),
                        new ItemStack(ModItems.ABYSSAL_HULL_PLATING.get(), 4), 8, 30),
                trade(new ItemCost(ModItems.WEEPING_ANGELFISH.get()), Optional.empty(), new ItemStack(ModItems.CALMING_TEA.get(), 3), 8, 30));
    }

    private static void add(List<VillagerTrades.ItemListing> level, VillagerTrades.ItemListing... listings) {
        level.addAll(List.of(listings));
    }

    private static Optional<ItemCost> cost(ItemLike item, int count) {
        return Optional.of(new ItemCost(item, count));
    }

    private static VillagerTrades.ItemListing trade(ItemCost costA, Optional<ItemCost> costB, ItemStack result, int maxUses, int xp) {
        return (trader, random) -> new MerchantOffer(costA, costB, result.copy(), maxUses, xp, PRICE_MULTIPLIER);
    }
}
