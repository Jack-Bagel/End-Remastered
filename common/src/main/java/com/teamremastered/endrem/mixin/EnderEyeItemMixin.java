package com.teamremastered.endrem.mixin;

import com.teamremastered.endrem.block.EndPortalFrameBlockEntity;
import com.teamremastered.endrem.component.EyeDataComponent;
import com.teamremastered.endrem.config.ConfigHandler;
import com.teamremastered.endrem.registry.CommonDataComponentRegistry;
import com.teamremastered.endrem.util.DetectPortalFrames;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(value = EnderEyeItem.class, priority = 500)
public class EnderEyeItemMixin {

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void canUseCustomEyeCheck(UseOnContext itemUseContext, CallbackInfoReturnable<InteractionResult> cir) {
        Level level = itemUseContext.getLevel();
        BlockPos blockPos = itemUseContext.getClickedPos();
        BlockState blockState = level.getBlockState(blockPos);

        if(!endrem$canUseEnderEyes(itemUseContext, blockState)) {
            cir.setReturnValue(InteractionResult.PASS);
            return;
        }

        if(!endrem$portalHasUniqueEye(itemUseContext, blockPos, blockState, level)) {
            cir.setReturnValue(InteractionResult.PASS);
            return;
        }

        if (level.isClientSide()) {
            cir.setReturnValue(InteractionResult.SUCCESS);
        }

        endrem$updatePortalFrameBlockEntity(itemUseContext, blockPos, level);
    }

    @Unique
    private boolean endrem$canUseEnderEyes(UseOnContext itemUse, BlockState blockState) {
        Player player = itemUse.getPlayer();
        if (player == null) {
            return false;
        }

        if (!player.level().isClientSide() && !ConfigHandler.USE_EYE_OF_ENDER && itemUse.getItemInHand().getItem() == Items.ENDER_EYE && blockState.is(Blocks.END_PORTAL_FRAME)) {
            player.displayClientMessage(Component.translatable("block.endrem.ender_eye.warning"), true);
            return false;
        }

        return true;
    }

    @Unique
    private boolean endrem$portalHasUniqueEye(UseOnContext itemUse, BlockPos blockpos, BlockState blockState, Level level) {
        if (blockState.is(Blocks.END_PORTAL_FRAME) && !(Boolean)blockState.getValue(EndPortalFrameBlock.HAS_EYE)) {
            ItemStack usedEye = itemUse.getItemInHand();
            Optional<EyeDataComponent> component = Optional.ofNullable(usedEye.get(CommonDataComponentRegistry.DATA_EYE_COMPONENT));
            ResourceLocation componentID;

            if (component.isPresent()) {
                componentID = component.get().id();
            } else if (usedEye.getItem().equals(Items.ENDER_EYE)) {
                componentID = BuiltInRegistries.ITEM.getKey(usedEye.getItem());
            } else {
                return false;
            }

            if (!DetectPortalFrames.isFrameAbsent(level, componentID, blockpos)) {
                BlockPattern.BlockPatternMatch isPortalWellBuilt = DetectPortalFrames.getCompletedPortalShape().find(level, blockpos);
                Optional<Player> player = Optional.ofNullable(itemUse.getPlayer());
                if (isPortalWellBuilt == null) {
                    player.ifPresent(p -> p.displayClientMessage(Component.translatable("block.endrem.custom_eye.portal_not_built_well"), true));
                } else {
                    player.ifPresent(p -> p.displayClientMessage(Component.translatable("block.endrem.custom_eye.place"), true));
                }
                return false;
            }

            return true;
        }
        return false;
    }

    @Unique
    private void endrem$updatePortalFrameBlockEntity(UseOnContext itemUse, BlockPos pos, Level level)
    {
        if (!(level.getBlockEntity(pos) instanceof EndPortalFrameBlockEntity frame)) {
            return;
        }

        ItemStack stack = itemUse.getItemInHand();
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());

        if (stack.has(CommonDataComponentRegistry.DATA_EYE_COMPONENT)) {
            frame.updateEye(stack);
        }

        else if (ConfigHandler.USE_EYE_OF_ENDER && id.equals(ResourceLocation.withDefaultNamespace("ender_eye"))) {
            ItemStack enderEyeStack = stack.copy();
            enderEyeStack.set(CommonDataComponentRegistry.DATA_EYE_COMPONENT, new EyeDataComponent(ResourceLocation.withDefaultNamespace("ender_eye")));

            frame.updateEye(enderEyeStack);
        }
    }

    @Inject(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;startUsingItem(Lnet/minecraft/world/InteractionHand;)V", shift = At.Shift.BEFORE), cancellable = true)
    private void disableThrowingEnderEyes(Level level, Player player, InteractionHand interactionHand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (!player.level().isClientSide() && !ConfigHandler.THROW_EYE_OF_ENDER && itemStack.getItem() == Items.ENDER_EYE) {
            cir.setReturnValue(InteractionResultHolder.pass(itemStack));
            player.displayClientMessage(Component.translatable("block.endrem.ender_eye.warning"), true);
        }
    }
}