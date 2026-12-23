package com.teamremastered.endrem.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.teamremastered.endrem.config.ConfigHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EyeOfEnder.class)
public class EyeOfEnderMixin {

    @Shadow
    private boolean surviveAfterDeath;
    @Unique
    final RandomSource endrem$random = RandomSource.create();

    @Inject(method = "signalTo", at = @At("TAIL"))
    private void modifyEyeDeathProbability(BlockPos pos, CallbackInfo ci) {
        int randomValue = endrem$random.nextInt(100);

        this.surviveAfterDeath = randomValue >= ConfigHandler.EYE_BREAK_PROBABILITY;
    }

    // based on vanilla effect 2003
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;levelEvent(ILnet/minecraft/core/BlockPos;I)V"))
    private void eyeBreakParticles(Level level, int event, BlockPos blockPos, int data, Operation<Void> original) {
        EyeOfEnder eyeEntity = (EyeOfEnder) (Object) this;
        ItemStack eye = eyeEntity.getItem();

        // Safe because the levelEvent method runs only on the server side.
        ServerLevel serverLevel = (ServerLevel) level;

        double x = eyeEntity.getX();
        double y = eyeEntity.getY(0.5);
        double z = eyeEntity.getZ();

        ItemParticleOption pieces = new ItemParticleOption(ParticleTypes.ITEM, eye);
        for (int i = 0; i < 8; i++) {
            serverLevel.sendParticles(pieces, x, y, z, 0, endrem$random.nextGaussian() * 0.15, endrem$random.nextDouble() * 0.2, endrem$random.nextGaussian() * 0.15, 1);
        }

        for (double g = 0.0; g < Math.PI * 2; g += Math.PI / 20) {
            serverLevel.sendParticles(ParticleTypes.PORTAL, x + Math.cos(g) * 5.0, y - 0.4, z + Math.sin(g) * 5.0, 0, Math.cos(g) * -5.0, 0.0, Math.sin(g) * -5.0, 1);
            serverLevel.sendParticles(ParticleTypes.PORTAL, x + Math.cos(g) * 5.0, y - 0.4, z + Math.sin(g) * 5.0, 0, Math.cos(g) * -7.0, 0.0, Math.sin(g) * -7.0, 1);
        }
    }
}