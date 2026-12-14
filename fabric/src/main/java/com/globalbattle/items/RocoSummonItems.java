package com.globalbattle.items;

import com.globalbattle.SkillStones;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

public final class RocoSummonItems {
    public static final Item LIGHT_STAR = register("light_star", "dimo");
    public static final Item ADMISSION_FORM = register("admission_form", "xueyuanguagua");

    private static Item register(String id, String species) {
        return Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath("rocomon", id),
                new SummonItem(new Item.Properties(), species));
    }

    public static void init() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("rocomon","world"),
                FabricItemGroup.builder().title(Component.translatable("itemGroup.rocomon.world"))
                .icon(() -> {
                    ItemStack icon = new ItemStack(LIGHT_STAR);
                    icon.set(DataComponents.CUSTOM_MODEL_DATA,new CustomModelData(73126));
                    return icon;
                }).displayItems((parameters,entries) -> {
                    for (Item item : BuiltInRegistries.ITEM) {
                        if (item instanceof SkillStones) continue;
                        if (BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("rocomon")) entries.accept(item);
                    }
                }).build());
    }

    private static final class SummonItem extends Item {
        private final String species;

        private SummonItem(Properties properties, String species) {
            super(properties.stacksTo(64));
            this.species = species;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide && player instanceof ServerPlayer sp && sp.getServer() != null) {
                HitResult hit = sp.pick(8.0D, 0.0F, false);
                BlockPos pos = hit instanceof BlockHitResult bhr
                        ? bhr.getBlockPos().relative(bhr.getDirection()) : sp.blockPosition();
                double x = pos.getX() + 0.5D;
                double y = pos.getY();
                double z = pos.getZ() + 0.5D;
                String command = "execute positioned " + x + " " + y + " " + z
                        + " run spawnpokemon " + sp.getName().getString() + " " + species;
                sp.getServer().getCommands().performPrefixedCommand(sp.createCommandSourceStack(), command);
                if (!sp.getAbilities().instabuild) stack.shrink(1);
                sp.displayClientMessage(Component.translatable(getDescriptionId(stack)), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }
}
