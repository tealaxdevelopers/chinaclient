 
















package net.minecraft.client.renderer.entity;

import a.V3;
import a._P;
import a.u_;
import b.b;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;

public class FishingHookRenderer
extends EntityRenderer<FishingHook, FishingHookRenderState> {
    private static final Identifier TEXTURE_LOCATION = Identifier.withDefaultNamespace((String)"textures/entity/fishing/fishing_hook.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutoutCull((Identifier)TEXTURE_LOCATION);
    private static final double VIEW_BOBBING_SCALE = 960.0;

    public FishingHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static float fraction(int n, int n2) {
        return (float)n / (float)n2;
    }

    @Override
    public void submit(FishingHookRenderState fishingHookRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        poseStack.pushPose();
        poseStack.pushPose();
        poseStack.scale(0.5f, 0.5f, 0.5f);
        poseStack.mulPose((Quaternionfc)cameraRenderState.orientation);
        submitNodeCollector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, vertexConsumer) -> {
            FishingHookRenderer.vertex(vertexConsumer, pose, fishingHookRenderState.lightCoords, 0.0f, 0, 0, 1);
            FishingHookRenderer.vertex(vertexConsumer, pose, fishingHookRenderState.lightCoords, 1.0f, 0, 1, 1);
            FishingHookRenderer.vertex(vertexConsumer, pose, fishingHookRenderState.lightCoords, 1.0f, 1, 1, 0);
            FishingHookRenderer.vertex(vertexConsumer, pose, fishingHookRenderState.lightCoords, 0.0f, 1, 0, 0);
        });
        poseStack.popPose();
        float f = (float)fishingHookRenderState.lineOriginOffset.x;
        float f2 = (float)fishingHookRenderState.lineOriginOffset.y;
        float f3 = (float)fishingHookRenderState.lineOriginOffset.z;
        float f4 = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, vertexConsumer) -> {
            int n = 16;
            for (int i = 0; i < 16; ++i) {
                float f5 = FishingHookRenderer.fraction(i, 16);
                float f6 = FishingHookRenderer.fraction(i + 1, 16);
                FishingHookRenderer.stringVertex(f, f2, f3, vertexConsumer, pose, f5, f6, f4);
                FishingHookRenderer.stringVertex(f, f2, f3, vertexConsumer, pose, f6, f5, f4);
            }
        });
        poseStack.popPose();
        super.submit(fishingHookRenderState, poseStack, submitNodeCollector, cameraRenderState);
    }

    @Override
    protected boolean affectedByCulling(FishingHook fishingHook) {
        return false;
    }

    private static void vertex(VertexConsumer vertexConsumer, PoseStack.Pose pose, int n, float f, int n2, int n3, int n4) {
        vertexConsumer.addVertex(pose, f - 0.5f, (float)n2 - 0.5f, 0.0f).setColor(-1).setUv((float)n3, (float)n4).setOverlay(OverlayTexture.NO_OVERLAY).setLight(n).setNormal(pose, 0.0f, 1.0f, 0.0f);
    }

    @Override
    public boolean shouldRender(FishingHook fishingHook, Frustum frustum, double d, double d2, double d3) {
        u_ u_2;
        b b2 = new b(true);
        if (V3.p.player != null && fishingHook.getHookedIn() == V3.p.player && (u_2 = (u_)_P.H(u_.class)) != null && u_2.L() && u_2.P().P()) {
            b2.d((Object)false);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        return super.shouldRender(fishingHook, frustum, d, d2, d3) && fishingHook.getPlayerOwner() != null;
    }

    @Override
    public void extractRenderState(FishingHook fishingHook, FishingHookRenderState fishingHookRenderState, float f) {
        super.extractRenderState(fishingHook, fishingHookRenderState, f);
        Player player = fishingHook.getPlayerOwner();
        if (player == null) {
            fishingHookRenderState.lineOriginOffset = Vec3.ZERO;
            return;
        }
        float f2 = player.getAttackAnim(f);
        float f3 = Mth.sin((double)(Mth.sqrt((float)f2) * (float)Math.PI));
        Vec3 vec3 = this.getPlayerHandPos(player, f3, f);
        Vec3 vec32 = fishingHook.getPosition(f).add(0.0, 0.25, 0.0);
        fishingHookRenderState.lineOriginOffset = vec3.subtract(vec32);
    }

    @Override
    public FishingHookRenderState createRenderState() {
        return new FishingHookRenderState();
    }

    public static HumanoidArm getHoldingArm(Player player) {
        return player.getMainHandItem().getItem() instanceof FishingRodItem ? player.getMainArm() : player.getMainArm().getOpposite();
    }

    private static void stringVertex(float f, float f2, float f3, VertexConsumer vertexConsumer, PoseStack.Pose pose, float f4, float f5, float f6) {
        float f7 = f * f4;
        float f8 = f2 * (f4 * f4 + f4) * 0.5f + 0.25f;
        float f9 = f3 * f4;
        float f10 = f * f5 - f7;
        float f11 = f2 * (f5 * f5 + f5) * 0.5f + 0.25f - f8;
        float f12 = f3 * f5 - f9;
        float f13 = Mth.sqrt((float)(f10 * f10 + f11 * f11 + f12 * f12));
        vertexConsumer.addVertex(pose, f7, f8, f9).setColor(-16777216).setNormal(pose, f10 /= f13, f11 /= f13, f12 /= f13).setLineWidth(f6);
    }

    private Vec3 getPlayerHandPos(Player player, float f, float f2) {
        int n;
        int n2 = n = FishingHookRenderer.getHoldingArm(player) == HumanoidArm.RIGHT ? 1 : -1;
        if (!this.entityRenderDispatcher.options.getCameraType().isFirstPerson() || player != Minecraft.getInstance().player) {
            float f3 = Mth.lerp((float)f2, (float)player.yBodyRotO, (float)player.yBodyRot) * ((float)Math.PI / 180);
            double d = Mth.sin((double)f3);
            double d2 = Mth.cos((double)f3);
            float f4 = player.getScale();
            double d3 = (double)n * 0.35 * (double)f4;
            double d4 = 0.8 * (double)f4;
            float f5 = player.isCrouching() ? -0.1875f : 0.0f;
            return player.getEyePosition(f2).add(-d2 * d3 - d * d4, (double)f5 - 0.45 * (double)f4, -d * d3 + d2 * d4);
        }
        float f6 = ((Integer)this.entityRenderDispatcher.options.fov().get()).intValue();
        double d = 960.0 / (double)f6;
        Vec3 vec3 = this.entityRenderDispatcher.camera.getNearPlane(f6).getPointOnPlane((float)n * 0.525f, -0.1f).scale(d).yRot(f * 0.5f).xRot(-f * 0.7f);
        return player.getEyePosition(f2).add(vec3);
    }
}
