package com.teamremastered.endrem.block;

import com.teamremastered.endrem.registry.CommonBlockRegistry;
import com.teamremastered.endrem.registry.CommonDataComponentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class EndPortalFrameBlockEntity extends BlockEntity {
    private ResourceLocation eye_id = ResourceLocation.withDefaultNamespace("empty");

    public EndPortalFrameBlockEntity(BlockPos pos, BlockState state) {
        super(CommonBlockRegistry.END_PORTAL_FRAME_BLOCK_ENTITY, pos, state);
    }

    public void updateEye(ItemStack newEye) {
        this.eye_id = newEye.get(CommonDataComponentRegistry.DATA_EYE_COMPONENT).id();
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("eye_inside", this.eye_id.toString());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.eye_id = ResourceLocation.tryParse(tag.getString("eye_inside"));

        if (this.eye_id == null) {
            this.eye_id = ResourceLocation.withDefaultNamespace("empty");
        }
    }

    // Sync With Client
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag nbt = super.getUpdateTag(registries);
        saveAdditional(nbt, registries);
        return nbt;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public ResourceLocation getEyeIdentificator() {
        return this.eye_id;
    }

    public boolean isValid() {
        String eyePath = this.eye_id.getPath();
        return !eyePath.equals("empty") && !eyePath.isEmpty() && this.getBlockState().getValue(BlockStateProperties.EYE);
    }
}