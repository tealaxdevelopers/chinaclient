 

















package grim.mixins;

import a.CJo;
import a.FJ;
import a.YB;
import com.mojang.blaze3d.vertex.PoseStack;
import grim.mixin.Mixin;
import grim.modules.visuals.XRay;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(target = "net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher")
public abstract class BlockEntityRenderDispatcherMixin {
    
    private Identifier fabric$id;

    
    
    public <S extends BlockEntityRenderState> void submit(S s, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        CancellableEvent event = new CancellableEvent(true);
        YB yB = new YB(FJ.I((BlockState)Minecraft.getInstance().level.getBlockState(s.blockPos)));
        yB.R();
        if (yB.w()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        BlockEntityRenderer<S, S> blockEntityRenderer = this.getRenderer((BlockEntity)s);
        if (blockEntityRenderer == null) {
            return;
        }
        try {
            float f;
            Object local14_8 = null;
            CameraRenderState cameraRenderState2 = cameraRenderState;
            SubmitNodeCollector submitNodeCollector2 = submitNodeCollector;
            PoseStack poseStack2 = poseStack;
            S s2 = s;
            BlockEntityRenderer<S, S> blockEntityRenderer2 = blockEntityRenderer;
            XRay uZ = (XRay)GrimBridge.H(XRay.class);
            if (uZ != null && uZ.L() && (f = uZ.V(FJ.I((BlockState)Minecraft.getInstance().level.getBlockState(s2.blockPos)))) < 1.0f) {
                submitNodeCollector2 = new CJo(submitNodeCollector2, f);
            }
            Object[] objectArray = new Object[]{blockEntityRenderer2, s2, poseStack2, submitNodeCollector2, cameraRenderState2};
            ((BlockEntityRenderer)objectArray[0]).submit((BlockEntityRenderState)objectArray[1], (PoseStack)objectArray[2], (SubmitNodeCollector)objectArray[3], (CameraRenderState)objectArray[4]);
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Rendering Block Entity");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block Entity Details");
            s.fillCrashReportCategory(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }

}
