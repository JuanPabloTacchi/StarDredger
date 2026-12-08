package com.hhunter.stardredger.economy;

import com.hhunter.stardredger.StarDredger;
import com.hhunter.stardredger.registry.ModItems;
import com.hhunter.stardredger.registry.ModVillagers;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.function.Supplier;

/**
 * The Deep Angler's daily request: each villager asks for one aberrant fish per day and pays a
 * large reward for it. Sneak-right-click the villager to hear the request, or to hand the fish in
 * if it is in the main hand.
 *
 * Atributes:
 *     ATTACHMENT_TYPES: Deferred register of the economy's data attachments.
 *     LAST_FULFILLED_DAY: Villager attachment with the last day its request was fulfilled, or -1.
 */
public final class DeepAnglerRequests {
    private static final long TICKS_PER_DAY = 24000L;

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, StarDredger.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> LAST_FULFILLED_DAY =
            ATTACHMENT_TYPES.register("deep_angler_last_fulfilled_day",
                    () -> AttachmentType.builder(() -> -1L).serialize(Codec.LONG).build());

    private record Request(Supplier<? extends Item> fish, int emeralds, Supplier<? extends Item> bonus, int bonusCount) {
    }

    // Rarer fish, bigger rewards.
    private static final List<Request> REQUESTS = List.of(
            new Request(ModItems.THREE_EYED_COD, 6, ModItems.REINFORCED_PLANKS, 4),
            new Request(ModItems.HOLLOW_SALMON, 8, ModItems.REINFORCED_PLANKS, 6),
            new Request(ModItems.WEEPING_ANGELFISH, 12, ModItems.ABYSSAL_HULL_PLATING, 2),
            new Request(ModItems.GRINNING_PUFFERFISH, 16, ModItems.ABYSSAL_HULL_PLATING, 4),
            new Request(ModItems.LUMPY_SEA_BASS, 6, ModItems.REINFORCED_PLANKS, 4),
            new Request(ModItems.FANGED_HERRING, 6, ModItems.REINFORCED_PLANKS, 4),
            new Request(ModItems.BROOD_SNAPPER, 7, ModItems.REINFORCED_PLANKS, 5),
            new Request(ModItems.CYCLOPEAN_GLIMMERGILL, 7, ModItems.REINFORCED_PLANKS, 5),
            new Request(ModItems.RIDDLED_HERRING, 8, ModItems.REINFORCED_PLANKS, 6),
            new Request(ModItems.BLOODSKIN_TUNA, 8, ModItems.REINFORCED_PLANKS, 6),
            new Request(ModItems.BARBED_CRYOSPINE, 8, ModItems.REINFORCED_PLANKS, 6),
            new Request(ModItems.SHARDBACK_HERRING, 12, ModItems.ABYSSAL_HULL_PLATING, 2),
            new Request(ModItems.INVERTED_JELLY, 14, ModItems.ABYSSAL_HULL_PLATING, 3),
            new Request(ModItems.MANY_EYED_TUNA, 16, ModItems.ABYSSAL_HULL_PLATING, 4),
            new Request(ModItems.TENDRIL_CATFISH, 14, ModItems.ABYSSAL_HULL_PLATING, 3),
            new Request(ModItems.TWO_FACED_HALIBUT, 8, ModItems.REINFORCED_PLANKS, 6),
            new Request(ModItems.MOLAR_PIRANHA, 16, ModItems.ABYSSAL_HULL_PLATING, 4),
            new Request(ModItems.PETRIFIED_ARAPAIMA, 9, ModItems.REINFORCED_PLANKS, 6),
            new Request(ModItems.GAPING_SHARK, 16, ModItems.ABYSSAL_HULL_PLATING, 4),
            new Request(ModItems.BONE_STURGEON, 8, ModItems.REINFORCED_PLANKS, 6),
            new Request(ModItems.FALSE_LURE_ANGLERFISH, 8, ModItems.REINFORCED_PLANKS, 6),
            new Request(ModItems.CRACKED_MAGMA_MACKEREL, 7, ModItems.REINFORCED_PLANKS, 5),
            new Request(ModItems.ENDLESS_OARFISH, 16, ModItems.ABYSSAL_HULL_PLATING, 4),
            new Request(ModItems.ECLIPSED_SUNFISH, 14, ModItems.ABYSSAL_HULL_PLATING, 3),
            new Request(ModItems.NESTED_JAW_MORAY, 8, ModItems.REINFORCED_PLANKS, 6),
            new Request(ModItems.BLIND_BARRELEYE, 7, ModItems.REINFORCED_PLANKS, 5),
            new Request(ModItems.SEEING_SAILFIN, 12, ModItems.ABYSSAL_HULL_PLATING, 2),
            new Request(ModItems.SPLIT_DEMON_HERRING, 7, ModItems.REINFORCED_PLANKS, 5),
            new Request(ModItems.ROTTEN_PICKLEFISH, 6, ModItems.REINFORCED_PLANKS, 4),
            new Request(ModItems.CLEAVER_HATCHETFISH, 7, ModItems.REINFORCED_PLANKS, 5),
            new Request(ModItems.LIDLESS_EYEBALL_FISH, 14, ModItems.ABYSSAL_HULL_PLATING, 3),
            new Request(ModItems.ASHEN_SEARING_COD, 8, ModItems.REINFORCED_PLANKS, 6),
            new Request(ModItems.SCREAMING_SOULSUCKER, 16, ModItems.ABYSSAL_HULL_PLATING, 4),
            new Request(ModItems.BOILING_PUFFERFISH, 16, ModItems.ABYSSAL_HULL_PLATING, 4)
    );

    private DeepAnglerRequests() {
    }

    /**
     * Handles sneak-right-clicks on Deep Anglers instead of opening their trades.
     *
     * Args:
     *     event: Entity interaction event, fired on both sides.
     */
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Villager villager)) return;
        if (villager.getVillagerData().getProfession() != ModVillagers.DEEP_ANGLER.get()) return;
        Player player = event.getEntity();
        if (!player.isShiftKeyDown() || event.getHand() != InteractionHand.MAIN_HAND) return;

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (villager.level() instanceof ServerLevel level) handleRequest(level, villager, player);
    }

    private static void handleRequest(ServerLevel level, Villager villager, Player player) {
        long day = level.getDayTime() / TICKS_PER_DAY;
        Request request = todaysRequest(villager, day);
        Component fishName = request.fish().get().getDescription();
        Component bonusName = request.bonus().get().getDescription();

        if (villager.getData(LAST_FULFILLED_DAY) == day) {
            player.sendSystemMessage(Component.translatable("message.stardredger.deep_angler.done"));
            return;
        }

        ItemStack held = player.getMainHandItem();
        if (!held.is(request.fish().get())) {
            player.sendSystemMessage(Component.translatable("message.stardredger.deep_angler.request",
                    fishName, request.emeralds(), request.bonusCount(), bonusName));
            return;
        }

        held.consume(1, player);
        give(player, new ItemStack(Items.EMERALD, request.emeralds()));
        give(player, new ItemStack(request.bonus().get(), request.bonusCount()));
        villager.setData(LAST_FULFILLED_DAY, day);

        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, villager.getX(), villager.getEyeY(), villager.getZ(), 8, 0.4, 0.4, 0.4, 0.0);
        villager.playSound(SoundEvents.VILLAGER_YES, 1.0F, 0.6F);
        player.sendSystemMessage(Component.translatable("message.stardredger.deep_angler.thanks", fishName));
    }

    // Each villager has its own rotation, so neighbouring anglers usually ask for different fish.
    private static Request todaysRequest(Villager villager, long day) {
        List<Request> available = REQUESTS.stream().filter(r -> ModItems.isAvailable(r.fish().get())).toList();
        long seed = villager.getUUID().getLeastSignificantBits() + day;
        return available.get((int) Math.floorMod(seed, (long) available.size()));
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
}
