package com.fende.obesecat.client.model;

import com.fende.obesecat.ObeseCatMod;
import com.fende.obesecat.entity.TheCarver;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Custom hierarchical Diablo 1 Butcher–inspired model for The Carver (256x128 sheet, 32 zero-overlap UV boxes).
 * Uses HierarchicalModel (same architecture as WardenModel) so every joint pivot stays locked cleanly.
 */
public class TheCarverModel extends HierarchicalModel<TheCarver> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ObeseCatMod.MOD_ID, "the_carver"),
            "main"
    );

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart belly;
    private final ModelPart apron;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart leftChain;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public TheCarverModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.belly = this.body.getChild("belly");
        this.apron = this.body.getChild("apron");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.leftChain = this.leftArm.getChild("left_chain");
        this.rightLeg = this.root.getChild("right_leg");
        this.leftLeg = this.root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition meshRoot = mesh.getRoot();
        CubeDeformation none = CubeDeformation.NONE;

        PartDefinition root = meshRoot.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        // 1. Torso / Barrel Chest / Traps Hump / Pelvis
        PartDefinition body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-9.0F, -2.0F, -6.0F, 18.0F, 6.0F, 12.0F, none)
                        .texOffs(62, 22).addBox(-10.0F, -17.0F, -6.5F, 20.0F, 16.0F, 13.0F, none)
                        .texOffs(130, 27).addBox(-8.0F, -21.0F, -4.0F, 16.0F, 5.0F, 10.0F, none),
                PartPose.offset(0.0F, -14.0F, 0.0F)
        );

        // Bloated scarred butcher belly & lower gut fold
        body.addOrReplaceChild(
                "belly",
                CubeListBuilder.create()
                        .texOffs(184, 22).addBox(-8.5F, -5.0F, -4.0F, 17.0F, 11.0F, 6.0F, none)
                        .texOffs(184, 41).addBox(-7.5F, 4.0F, -3.0F, 15.0F, 4.0F, 4.0F, none),
                PartPose.offset(0.0F, -7.0F, -6.0F)
        );

        // Blood-soaked leather butcher apron hanging over thighs
        body.addOrReplaceChild(
                "apron",
                CubeListBuilder.create()
                        .texOffs(130, 44).addBox(-7.0F, 0.0F, -0.5F, 14.0F, 11.0F, 2.0F, none),
                PartPose.offset(0.0F, -1.0F, -9.5F)
        );

        // 2. Demon Head, Brow, Snarling Jaw, Tusks & Curved Horns
        PartDefinition head = body.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -8.0F, -5.5F, 10.0F, 9.0F, 10.0F, none)
                        .texOffs(42, 0).addBox(-5.5F, -7.5F, -6.5F, 11.0F, 2.0F, 2.0F, none),
                PartPose.offset(0.0F, -19.0F, -4.5F)
        );

        head.addOrReplaceChild(
                "jaw",
                CubeListBuilder.create()
                        .texOffs(42, 6).addBox(-4.5F, -1.0F, -2.0F, 9.0F, 4.0F, 4.0F, none)
                        .texOffs(70, 0).addBox(-3.8F, -3.5F, -1.8F, 2.0F, 3.0F, 2.0F, none)
                        .texOffs(80, 0).addBox(1.8F, -3.5F, -1.8F, 2.0F, 3.0F, 2.0F, none),
                PartPose.offset(0.0F, -1.5F, -4.5F)
        );

        PartDefinition rightHorn = head.addOrReplaceChild(
                "right_horn",
                CubeListBuilder.create()
                        .texOffs(70, 7).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, none),
                PartPose.offsetAndRotation(-5.0F, -6.5F, -1.0F, 0.25F, 0.0F, -0.55F)
        );
        rightHorn.addOrReplaceChild(
                "right_horn_tip",
                CubeListBuilder.create()
                        .texOffs(84, 7).addBox(-4.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F, none),
                PartPose.offsetAndRotation(-2.8F, 0.0F, 0.0F, 0.35F, 0.0F, -0.75F)
        );

        PartDefinition leftHorn = head.addOrReplaceChild(
                "left_horn",
                CubeListBuilder.create()
                        .texOffs(98, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, none),
                PartPose.offsetAndRotation(5.0F, -6.5F, -1.0F, 0.25F, 0.0F, 0.55F)
        );
        leftHorn.addOrReplaceChild(
                "left_horn_tip",
                CubeListBuilder.create()
                        .texOffs(112, 0).addBox(0.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F, none),
                PartPose.offsetAndRotation(2.8F, 0.0F, 0.0F, 0.35F, 0.0F, 0.75F)
        );

        // 3. Right Arm + Colossal 3D Forged-Steel Meat Cleaver
        PartDefinition rightArm = body.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                        .texOffs(0, 54).addBox(-5.5F, -3.5F, -4.0F, 7.0F, 7.0F, 8.0F, none)
                        .texOffs(32, 54).addBox(-5.0F, 2.5F, -3.5F, 6.0F, 9.0F, 7.0F, none)
                        .texOffs(60, 54).addBox(-5.2F, 10.5F, -3.8F, 7.0F, 9.0F, 8.0F, none)
                        .texOffs(92, 54).addBox(-5.7F, 15.0F, -4.3F, 8.0F, 3.0F, 9.0F, none),
                PartPose.offset(-10.5F, -16.5F, -0.5F)
        );

        rightArm.addOrReplaceChild(
                "cleaver",
                CubeListBuilder.create()
                        .texOffs(198, 0).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 9.0F, none)
                        .texOffs(222, 0).addBox(-1.0F, -3.5F, -7.0F, 2.0F, 6.0F, 3.0F, none)
                        .texOffs(128, 0).addBox(-0.5F, -5.5F, -21.5F, 1.0F, 10.0F, 15.0F, none)
                        .texOffs(162, 0).addBox(-1.0F, -6.0F, -21.5F, 2.0F, 2.0F, 15.0F, none),
                PartPose.offset(-2.0F, 18.0F, -2.0F)
        );

        // 4. Left Arm + Iron Shackle + Hanging Chain
        PartDefinition leftArm = body.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 72).addBox(-1.5F, -3.5F, -4.0F, 7.0F, 7.0F, 8.0F, none)
                        .texOffs(32, 72).addBox(-1.0F, 2.5F, -3.5F, 6.0F, 9.0F, 7.0F, none)
                        .texOffs(60, 72).addBox(-1.8F, 10.5F, -3.8F, 7.0F, 9.0F, 8.0F, none)
                        .texOffs(92, 72).addBox(-2.3F, 15.0F, -4.3F, 8.0F, 3.0F, 9.0F, none),
                PartPose.offset(10.5F, -16.5F, -0.5F)
        );

        leftArm.addOrReplaceChild(
                "left_chain",
                CubeListBuilder.create()
                        .texOffs(130, 60).addBox(0.7F, 18.0F, -1.0F, 2.0F, 6.0F, 2.0F, none),
                PartPose.ZERO
        );

        // 5. Heavy Pillar Legs with Iron-Cuffed Butcher Boots (flush with root ground plane y=0)
        root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 92).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 13.0F, 7.0F, none)
                        .texOffs(30, 92).addBox(-4.0F, 8.0F, -4.5F, 8.0F, 5.0F, 9.0F, none),
                PartPose.offset(-5.0F, -13.0F, 0.0F)
        );

        root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                        .texOffs(68, 92).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 13.0F, 7.0F, none)
                        .texOffs(98, 92).addBox(-4.0F, 8.0F, -4.5F, 8.0F, 5.0F, 9.0F, none),
                PartPose.offset(5.0F, -13.0F, 0.0F)
        );

        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(TheCarver carver, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        // Head tracking
        this.head.yRot = Mth.clamp(netHeadYaw, -45.0F, 45.0F) * Mth.DEG_TO_RAD;
        this.head.xRot = Mth.clamp(headPitch, -25.0F, 30.0F) * Mth.DEG_TO_RAD;

        // Heavy stomping gait & corpulent waddle
        float walkAmp = Math.min(limbSwingAmount, 1.0F);
        float stride = Mth.cos(limbSwing * 0.52F) * 0.72F * walkAmp;
        this.rightLeg.xRot = stride;
        this.leftLeg.xRot = -stride;

        this.body.xRot = 0.14F + Mth.cos(ageInTicks * 0.09F) * 0.025F;
        this.body.zRot = Mth.sin(limbSwing * 0.52F) * 0.075F * walkAmp;
        this.body.y += Math.abs(Mth.sin(limbSwing * 0.52F)) * 1.1F * walkAmp;

        // Breathing belly & swaying butcher apron / hanging chain
        float breath = Mth.sin(ageInTicks * 0.11F);
        this.belly.xScale = 1.0F + breath * 0.03F;
        this.belly.zScale = 1.0F + breath * 0.045F;
        this.apron.xRot = -0.06F - Math.abs(stride) * 0.25F + breath * 0.02F;
        this.leftChain.xRot = 0.12F + stride * 0.22F;
        this.leftChain.zRot = Mth.sin(ageInTicks * 0.14F) * 0.08F;

        // Idle jaw snarling
        float enragedBoost = carver.isEnraged() ? 0.16F : 0.0F;
        this.jaw.xRot = 0.08F + Math.max(0.0F, breath * 0.08F) + enragedBoost;

        // Arm swing — aggressive cleaver poise when chasing
        this.leftArm.xRot = stride * 0.65F - (carver.isAggressive() ? 0.22F : 0.0F);
        this.rightArm.xRot = -stride * 0.45F - (carver.isAggressive() ? 0.52F : 0.10F);
        this.rightArm.zRot = -0.10F;

        // Dramatic overhead wind-up -> brutal downward cleave
        if (this.attackTime > 0.0F) {
            float swing = Mth.sin(this.attackTime * Mth.PI);
            float windup = Mth.sin(Mth.sqrt(this.attackTime) * Mth.PI);
            this.rightArm.xRot = -0.35F - windup * 1.95F;
            this.rightArm.yRot = -0.18F * swing;
            this.body.xRot += swing * 0.28F;
            this.body.yRot = -swing * 0.32F;
            this.jaw.xRot += swing * 0.42F;
            this.leftArm.xRot -= swing * 0.35F;
        }
    }
}
