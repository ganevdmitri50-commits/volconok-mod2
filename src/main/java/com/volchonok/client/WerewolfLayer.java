package com.volchonok.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.volchonok.VolchonokMod;
import com.volchonok.data.ModCapabilities;
import com.volchonok.data.WerewolfData;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Слой отрисовки оборотня поверх модели игрока:
 * уши, морда и хвост (в волчьем облике), когти, светящиеся глаза.
 */
public class WerewolfLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(VolchonokMod.MODID, "werewolf_layer"), "main");

    private static final ResourceLocation FUR =
            new ResourceLocation(VolchonokMod.MODID, "textures/entity/werewolf_fur.png");
    private static final ResourceLocation EYES_GOLD =
            new ResourceLocation(VolchonokMod.MODID, "textures/entity/werewolf_eyes_gold.png");
    private static final ResourceLocation EYES_RED =
            new ResourceLocation(VolchonokMod.MODID, "textures/entity/werewolf_eyes_red.png");

    private final ModelPart furHead;
    private final ModelPart eyes;
    private final ModelPart rightClaws;
    private final ModelPart leftClaws;
    private final ModelPart tail;

    public WerewolfLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                         EntityModelSet models) {
        super(parent);
        ModelPart root = models.bakeLayer(LAYER);
        this.furHead = root.getChild("fur_head");
        this.eyes = root.getChild("eyes");
        this.rightClaws = root.getChild("right_claws");
        this.leftClaws = root.getChild("left_claws");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Уши и морда (привязаны к голове).
        root.addOrReplaceChild("fur_head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -11.0F, -1.0F, 2.0F, 3.0F, 1.0F)
                        .texOffs(0, 0).addBox(2.0F, -11.0F, -1.0F, 2.0F, 3.0F, 1.0F)
                        .texOffs(0, 8).addBox(-2.0F, -1.5F, -6.0F, 4.0F, 3.0F, 2.0F),
                PartPose.ZERO);

        // Светящиеся глаза: слегка увеличенный куб головы, текстура почти прозрачная.
        root.addOrReplaceChild("eyes", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.15F)),
                PartPose.ZERO);

        // Когти (по три на руку).
        root.addOrReplaceChild("right_claws", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-3.0F, 10.0F, -1.5F, 1.0F, 2.0F, 1.0F)
                        .texOffs(0, 16).addBox(-1.5F, 10.0F, -1.5F, 1.0F, 2.0F, 1.0F)
                        .texOffs(0, 16).addBox(0.0F, 10.0F, -1.5F, 1.0F, 2.0F, 1.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("left_claws", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-1.0F, 10.0F, -1.5F, 1.0F, 2.0F, 1.0F)
                        .texOffs(0, 16).addBox(0.5F, 10.0F, -1.5F, 1.0F, 2.0F, 1.0F)
                        .texOffs(0, 16).addBox(2.0F, 10.0F, -1.5F, 1.0F, 2.0F, 1.0F),
                PartPose.ZERO);

        // Хвост (рисуется в системе координат тела).
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 8.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 2.0F, 0.6F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible()) {
            return;
        }
        WerewolfData data = player.getCapability(ModCapabilities.WEREWOLF).resolve().orElse(null);
        if (data == null || !data.isWerewolf() || data.isSuppressed(player.level().getGameTime())) {
            return;
        }

        PlayerModel<AbstractClientPlayer> model = getParentModel();

        if (data.isTransformed() || data.isClaws()) {
            VertexConsumer fur = buffer.getBuffer(RenderType.entityCutoutNoCull(FUR));

            if (data.isTransformed()) {
                furHead.copyFrom(model.head);
                furHead.render(poseStack, fur, packedLight, OverlayTexture.NO_OVERLAY);

                tail.zRot = Mth.cos(limbSwing * 0.6662F) * 0.4F * limbSwingAmount
                        + Mth.cos(ageInTicks * 0.08F) * 0.05F;
                poseStack.pushPose();
                model.body.translateAndRotate(poseStack);
                tail.render(poseStack, fur, packedLight, OverlayTexture.NO_OVERLAY);
                poseStack.popPose();
            }

            if (data.isClaws()) {
                rightClaws.copyFrom(model.rightArm);
                rightClaws.render(poseStack, fur, packedLight, OverlayTexture.NO_OVERLAY);
                leftClaws.copyFrom(model.leftArm);
                leftClaws.render(poseStack, fur, packedLight, OverlayTexture.NO_OVERLAY);
            }
        }

        if (data.isTransformed() || data.isVision()) {
            ResourceLocation texture = data.getLevel() >= WerewolfData.MAX_LEVEL ? EYES_RED : EYES_GOLD;
            VertexConsumer glow = buffer.getBuffer(RenderType.eyes(texture));
            eyes.copyFrom(model.head);
            eyes.render(poseStack, glow, packedLight, OverlayTexture.NO_OVERLAY);
        }
    }
}
