package com.teamremastered.endrem.client;

import com.teamremastered.endrem.Constants;
import com.teamremastered.endrem.component.EyeDataComponent;
import com.teamremastered.endrem.registry.CommonDataComponentRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class EyeItemOverridesHelper extends ItemOverrides {
    private final BakedModel originalModel;
    private final Function<ResourceLocation, BakedModel> modelResolver;
    private static final Set<ResourceLocation> MISSING_MODEL = ConcurrentHashMap.newKeySet();

    public EyeItemOverridesHelper(BakedModel originalModel, Function<ResourceLocation, BakedModel> modelResolver) {
        super();
        this.originalModel = originalModel;
        this.modelResolver = modelResolver;
    }

    @Override
    public @Nullable BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
        // Read custom data component here
        EyeDataComponent component = stack.get(CommonDataComponentRegistry.DATA_EYE_COMPONENT);

        if (component != null) {
            ResourceLocation rawId = component.id();
            ResourceLocation targetId = ResourceLocation.fromNamespaceAndPath(rawId.getNamespace(),"eye/" + rawId.getPath());
            BakedModel dynamicMesh = modelResolver.apply(targetId);
            if (dynamicMesh != null) {
                return dynamicMesh;
            }

            // Will fire only once when a model is missing.
            if (MISSING_MODEL.add(targetId)) {
                Constants.LOGGER.error("The eye texture " + targetId + " was not found. Make sure it is added for the eye to render correctly");
            }
        }
        return originalModel;
    }
}
