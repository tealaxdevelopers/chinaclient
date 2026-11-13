 
















package net.minecraft.client.renderer.blockentity;

import a.C03;
import a.JQ;
import b.b;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public interface BlockEntityRenderer<T extends BlockEntity, S extends BlockEntityRenderState> {
    public void submit(S var1, PoseStack var2, SubmitNodeCollector var3, CameraRenderState var4);

    default public int getViewDistance() {
        return 64;
    }

    default public boolean shouldRender(T object, Vec3 vec3) {
        b b2 = new b(true);
        object = (BlockEntity)object;
        JQ jQ = new JQ(C03.s(object));
        jQ.R();
        if (jQ.w()) {
            b2.d((Object)false);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        return Vec3.atCenterOf((Vec3i)object.getBlockPos()).closerThan((Position)vec3, (double)this.getViewDistance());
    }

    default public void extractRenderState(T t, S s, float f, Vec3 vec3, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(t, s, (ModelFeatureRenderer.CrumblingOverlay)crumblingOverlay);
    }

    public S createRenderState();

    default public boolean shouldRenderOffScreen() {
        return false;
    }
}
