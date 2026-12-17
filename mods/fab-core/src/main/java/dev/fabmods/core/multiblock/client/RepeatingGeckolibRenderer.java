package dev.fabmods.core.multiblock.client;

import com.lowdragmc.lowdraglib2.configurator.annotation.Configurable;
import com.lowdragmc.lowdraglib2.registry.annotation.LDLRegisterClient;
import com.lowdragmc.lowdraglib2.syncdata.annotation.Persisted;
import com.lowdragmc.mbd2.api.machine.IMachine;
import com.lowdragmc.mbd2.common.machine.MBDMachine;
import com.lowdragmc.mbd2.integration.geckolib.GeckolibRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.fabmods.core.multiblock.RepeatedColumns;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.EasingType;
import software.bernie.geckolib.animation.keyframe.AnimationPoint;
import software.bernie.geckolib.animation.keyframe.BoneAnimation;
import software.bernie.geckolib.animation.keyframe.Keyframe;
import software.bernie.geckolib.animation.keyframe.KeyframeStack;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.loading.math.MathValue;
import software.bernie.geckolib.loading.math.value.Constant;
import software.bernie.geckolib.loading.object.BakedAnimations;

/**
 * MBD2's GeckoLib renderer, for multiblocks with a repeated column (see {@link RepeatedColumns}). It has all fields of
 * the "Geckolib Model" renderer in the MBD2 editor and a few more:
 *
 * <ul>
 *   <li>The bone {@code repeatBone} is drawn once per repeated column. The step from one copy to the next is the
 *       distance from the pivot of {@code anchorBone} to the pivot of {@code repeatBone}, so the model shows the
 *       smallest machine with one column next to the controller's part.</li>
 *   <li>The bone {@code tailBone} (the part at the far end) moves along with the last copy.</li>
 *   <li>The animation {@code drivenAnimation} describes one turn of the machine. It is not played by time but by the
 *       rotation speed in the controller's custom data (Create's RPM, 0.3 degrees per tick per RPM, like Create's
 *       shafts). Copy i is a fraction i / columns of a turn ahead of copy 0, so with a cam shaft the stamps fall one
 *       after another at equal intervals.</li>
 * </ul>
 * Bones that the driven animation moves should not also be moved by the machine state animations.
 */
@LDLRegisterClient(name = "fabcore_repeating_geckolib_model", registry = "ldlib2:renderer", group = "renderer",
        modID = "geckolib")
@OnlyIn(Dist.CLIENT)
public class RepeatingGeckolibRenderer extends GeckolibRenderer {
    @Persisted
    @Configurable(name = "Repeated bone", tips = "The bone drawn once per repeated column, e.g. stamp")
    protected String repeatBone = "stamp";
    @Persisted
    @Configurable(name = "Anchor bone",
            tips = "The bone next to the first copy, e.g. frame_controller: the step between copies is the distance from its pivot to the repeated bone's pivot")
    protected String anchorBone = "frame_controller";
    @Persisted
    @Configurable(name = "Tail bone", tips = "The bone at the far end, moved along with the last copy, e.g. frame_input")
    protected String tailBone = "frame_input";
    @Persisted
    @Configurable(name = "Driven animation",
            tips = "One turn of the machine, played at the rotation speed, e.g. animation.stamp_mill.working; empty for none")
    protected String drivenAnimation = "";

    /** Values of the block being drawn, set in render(). */
    private int columns = 1;
    private double turn;
    /** The phase of the copy being drawn, as a fraction of a turn. */
    private double phase;
    @Nullable
    private Animation animation;
    private final Map<Animation, Map<String, BoneAnimation>> boneAnimations = new HashMap<>();

    @Override
    public void render(BlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource,
                       int packedLight, int combinedOverlay) {
        columns = 1;
        float rpm = 0;
        if (IMachine.ofMachine(blockEntity).orElse(null) instanceof MBDMachine machine) {
            columns = RepeatedColumns.columns(machine);
            rpm = RepeatedColumns.rpm(machine);
        }
        double ticks = blockEntity.getLevel() == null ? 0 : blockEntity.getLevel().getGameTime() + partialTicks;
        turn = ticks * rpm * 0.3 / 360.0;
        animation = findAnimation();
        phase = 0;
        super.render(blockEntity, partialTicks, poseStack, bufferSource, packedLight, combinedOverlay);
    }

    @Override
    public void renderRecursively(PoseStack poseStack, GeoAnimatable animatable, GeoBone bone, RenderType renderType,
                                  MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                                  float partialTick, int packedLight, int packedOverlay, int colour) {
        if (bone.getName().equals(repeatBone)) {
            float[] step = step(bone);
            for (int i = 0; i < columns; i++) {
                poseStack.pushPose();
                poseStack.translate(i * step[0] / 16f, i * step[1] / 16f, i * step[2] / 16f);
                phase = (double) i / columns;
                drive(bone);
                super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender,
                        partialTick, packedLight, packedOverlay, colour);
                poseStack.popPose();
            }
            phase = 0;
        } else if (bone.getName().equals(tailBone)) {
            float[] step = step(getGeoModel().getBone(repeatBone).orElse(null));
            int n = columns - 1;
            poseStack.pushPose();
            poseStack.translate(n * step[0] / 16f, n * step[1] / 16f, n * step[2] / 16f);
            drive(bone);
            super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender,
                    partialTick, packedLight, packedOverlay, colour);
            poseStack.popPose();
        } else {
            drive(bone);
            super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender,
                    partialTick, packedLight, packedOverlay, colour);
        }
    }

    /** The step from one copy of the repeated bone to the next, in pixels. */
    private float[] step(@Nullable GeoBone repeat) {
        GeoBone anchor = getGeoModel().getBone(anchorBone).orElse(null);
        if (repeat == null || anchor == null) {
            return new float[3];
        }
        return new float[]{repeat.getPivotX() - anchor.getPivotX(), repeat.getPivotY() - anchor.getPivotY(),
                repeat.getPivotZ() - anchor.getPivotZ()};
    }

    @Nullable
    private Animation findAnimation() {
        if (drivenAnimation == null || drivenAnimation.isEmpty() || animationPath == null) {
            return null;
        }
        BakedAnimations baked = GeckoLibCache.getBakedAnimations().get(animationPath);
        return baked == null ? null : baked.getAnimation(drivenAnimation);
    }

    /** Sets the bone to the driven animation at the current turn plus the phase of the copy being drawn. */
    private void drive(GeoBone bone) {
        if (animation == null || animation.length() <= 0) {
            return;
        }
        BoneAnimation boneAnimation = boneAnimations
                .computeIfAbsent(animation, RepeatingGeckolibRenderer::byBone)
                .get(bone.getName());
        if (boneAnimation == null) {
            return;
        }
        double fraction = turn + phase;
        double tick = (fraction - Math.floor(fraction)) * animation.length();
        var initial = bone.getInitialSnapshot();
        KeyframeStack<Keyframe<MathValue>> rotation = boneAnimation.rotationKeyFrames();
        if (!rotation.xKeyframes().isEmpty()) {
            bone.setRotX((float) value(rotation.xKeyframes(), tick, true, true) + initial.getRotX());
            bone.setRotY((float) value(rotation.yKeyframes(), tick, true, true) + initial.getRotY());
            bone.setRotZ((float) value(rotation.zKeyframes(), tick, true, false) + initial.getRotZ());
        }
        KeyframeStack<Keyframe<MathValue>> position = boneAnimation.positionKeyFrames();
        if (!position.xKeyframes().isEmpty()) {
            bone.setPosX((float) value(position.xKeyframes(), tick, false, false));
            bone.setPosY((float) value(position.yKeyframes(), tick, false, false));
            bone.setPosZ((float) value(position.zKeyframes(), tick, false, false));
        }
        KeyframeStack<Keyframe<MathValue>> scale = boneAnimation.scaleKeyFrames();
        if (!scale.xKeyframes().isEmpty()) {
            bone.setScaleX((float) value(scale.xKeyframes(), tick, false, false));
            bone.setScaleY((float) value(scale.yKeyframes(), tick, false, false));
            bone.setScaleZ((float) value(scale.zKeyframes(), tick, false, false));
        }
    }

    private static Map<String, BoneAnimation> byBone(Animation animation) {
        Map<String, BoneAnimation> map = new HashMap<>();
        for (BoneAnimation boneAnimation : animation.boneAnimations()) {
            map.put(boneAnimation.boneName(), boneAnimation);
        }
        return map;
    }

    /**
     * The value of one channel at a tick, the way GeckoLib's AnimationController computes it: rotations that are not
     * constants are in degrees and turned into radians, and their x and y are negated.
     */
    private static double value(List<Keyframe<MathValue>> frames, double tick, boolean rotation, boolean negate) {
        if (frames.isEmpty()) {
            return 0;
        }
        Keyframe<MathValue> frame = frames.getLast();
        double tickInFrame = tick;
        double total = 0;
        for (Keyframe<MathValue> f : frames) {
            total += f.length();
            if (total > tick) {
                frame = f;
                tickInFrame = tick - (total - f.length());
                break;
            }
        }
        double start = frame.startValue().get();
        double end = frame.endValue().get();
        if (rotation) {
            if (!(frame.startValue() instanceof Constant)) {
                start = Math.toRadians(start) * (negate ? -1 : 1);
            }
            if (!(frame.endValue() instanceof Constant)) {
                end = Math.toRadians(end) * (negate ? -1 : 1);
            }
        }
        return EasingType.lerpWithOverride(new AnimationPoint(frame, tickInFrame, frame.length(), start, end), null);
    }
}
