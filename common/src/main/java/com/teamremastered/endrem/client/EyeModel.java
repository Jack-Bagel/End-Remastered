package com.teamremastered.endrem.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import java.util.Set;

public class EyeModel extends Model {
    private final ModelPart eye;
    public EyeModel(ModelPart root) {
        super(RenderType::entitySolid);
        eye = root.getChild("eye");
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int combinedLight, int combinedOverlay, int color) {
        this.render(poseStack, vertexConsumer, combinedLight, combinedOverlay, color);
    }

    public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int combinedLight, int combinedOverlay, int color) {
        this.eye.render(poseStack, vertexConsumer, combinedLight, combinedOverlay, color);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("eye", CubeListBuilder.create()
                        //Top
                        .texOffs(-4, 4).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 3.0F, 8.0F, Set.of(Direction.DOWN))
                        //Sides
                        .texOffs(4, -8).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 3.0F, 8.0F, Set.of(Direction.WEST))
                        .texOffs(-4, -8).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 3.0F, 8.0F, Set.of(Direction.NORTH))
                        .texOffs(-12, -8).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 3.0F, 8.0F, Set.of(Direction.EAST))
                        .texOffs(-20, -8).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 3.0F, 8.0F, Set.of(Direction.SOUTH)),
                PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, Mth.PI));
        return LayerDefinition.create(meshdefinition, 16, 16);
    }
}