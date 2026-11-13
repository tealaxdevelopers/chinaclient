 
















package net.minecraft.client.gui.render.pip;

import a.Li;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;

public class GuiEntityRenderer
extends PictureInPictureRenderer<GuiEntityRenderState> {
    private final EntityRenderDispatcher entityRenderDispatcher;

    public GuiEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        this.entityRenderDispatcher = entityRenderDispatcher;
    }

    public Class<GuiEntityRenderState> getRenderStateClass() {
        return GuiEntityRenderState.class;
    }

    protected void renderToTexture(GuiEntityRenderState guiEntityRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        Vector3fc vector3fc = guiEntityRenderState.translation();
        poseStack.translate(vector3fc.x(), vector3fc.y(), vector3fc.z());
        poseStack.mulPose(guiEntityRenderState.rotation());
        Quaternionfc quaternionfc = guiEntityRenderState.overrideCameraAngle();
        CameraRenderState cameraRenderState = new CameraRenderState();
        if (quaternionfc != null) {
            cameraRenderState.orientation = quaternionfc.conjugate(new Quaternionf()).rotateY((float)Math.PI);
        }
        SubmitNodeCollector submitNodeCollector2 = submitNodeCollector;
        PoseStack poseStack2 = poseStack;
        double d = 0.0;
        double d2 = 0.0;
        double d3 = 0.0;
        CameraRenderState cameraRenderState2 = cameraRenderState;
        EntityRenderState entityRenderState = guiEntityRenderState.renderState();
        EntityRenderDispatcher entityRenderDispatcher = this.entityRenderDispatcher;
        Li.I(entityRenderDispatcher, entityRenderState, cameraRenderState2, d3, d2, d, poseStack2, submitNodeCollector2);
    }

    protected float getTranslateY(int n, int n2) {
        return (float)n / 2.0f;
    }

    protected String getTextureLabel() {
        return "entity";
    }
}
