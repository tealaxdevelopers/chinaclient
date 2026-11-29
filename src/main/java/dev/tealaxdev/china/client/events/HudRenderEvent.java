package dev.tealaxdev.china.client.events;

import com.mojang.blaze3d.vertex.PoseStack;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif

public class HudRenderEvent extends CancellableEvent {
   private static final HudRenderEvent INSTANCE = new HudRenderEvent();
   protected PoseStack poseStack;
//#if MC_1_21_11
   protected GuiGraphics guiGraphics;
//#else
   protected GuiGraphicsExtractor guiGraphics;
//#endif
   protected float partialTick;

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public float getPartialTick() {
      return this.partialTick;
   }

//#if MC_1_21_11
   public GuiGraphics getGuiGraphics() {
//#else
   public GuiGraphicsExtractor getGuiGraphics() {
//#endif
      return this.guiGraphics;
   }

   public static HudRenderEvent create(
//#if MC_1_21_11
      PoseStack poses, GuiGraphics graphics, float partialTick
//#else
      PoseStack poses, GuiGraphicsExtractor graphics, float partialTick
//#endif
   ) {
      INSTANCE.poseStack = poses;
      INSTANCE.partialTick = partialTick;
      INSTANCE.guiGraphics = graphics;
      INSTANCE.resetCancellation();
      return INSTANCE;
   }

   public static class Before extends HudRenderEvent {
      private static final HudRenderEvent.Before INSTANCE = new HudRenderEvent.Before();

      public static HudRenderEvent.Before create(
//#if MC_1_21_11
         PoseStack poses, GuiGraphics graphics, float partialTick
//#else
         PoseStack poses, GuiGraphicsExtractor graphics, float partialTick
//#endif
      ) {
         INSTANCE.poseStack = poses;
         INSTANCE.partialTick = partialTick;
         INSTANCE.guiGraphics = graphics;
         INSTANCE.resetCancellation();
         return INSTANCE;
      }
   }

   public static class Unconditional extends HudRenderEvent {
      private static final HudRenderEvent.Unconditional INSTANCE = new HudRenderEvent.Unconditional();

      public static HudRenderEvent.Unconditional create(
//#if MC_1_21_11
         PoseStack poses, GuiGraphics graphics, float partialTick
//#else
         PoseStack poses, GuiGraphicsExtractor graphics, float partialTick
//#endif
      ) {
         INSTANCE.poseStack = poses;
         INSTANCE.partialTick = partialTick;
         INSTANCE.guiGraphics = graphics;
         INSTANCE.resetCancellation();
         return INSTANCE;
      }
   }
}

