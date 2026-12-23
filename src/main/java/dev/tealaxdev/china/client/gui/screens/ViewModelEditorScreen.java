package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.render.GuiScaleUtils;
import dev.tealaxdev.china.client.modules.render.ViewModelModule;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.math.MathUtils;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.LinkedList;
import java.util.List;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
//#if MC_1_21_8
//#else
import net.minecraft.client.input.KeyEvent;
//#endif

public final class ViewModelEditorScreen extends ClientScreen {

   private static final Color OVERLAY_COLOR = new Color(255,255,255,100);
   // Every drag and every 100 ms of scrolling pushes a snapshot; without a cap
   // a long editing session grows the history (and its floats) forever.
   private static final int MAX_UNDO_HISTORY = 100;
   private final ViewModelModule viewmodel;
   private final LinkedList<ViewModelSnapshot> undoHistory = new LinkedList<>();
   private final ElapsedTimer scrollSnapshotTimer = new ElapsedTimer();
   private ViewModelEditMode editMode = ViewModelEditMode.NONE;
   private ViewModelSnapshot dragStartSnapshot;
   private double dragStartMouseX;
   private double dragStartMouseY;
   private boolean editingOffhand;

   public ViewModelEditorScreen(ViewModelModule module) {
      this.viewmodel = module;
      this.dragStartSnapshot = ViewModelSnapshot.capture(
         module
      );
      this.pushUndo(this.dragStartSnapshot);
   }

   /** Records a snapshot for Ctrl+Z, keeping the history bounded. */
   private void pushUndo(ViewModelSnapshot snapshot) {
      this.undoHistory.add(snapshot);
      while (this.undoHistory.size() > MAX_UNDO_HISTORY) {
         this.undoHistory.removeFirst();
      }
   }

   @Override
   public void renderContents(
//#if MC_1_21_11
      GuiGraphics graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
//#else
      GuiGraphicsExtractor graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
//#endif
   ) {
      ViewModelSnapshot snapshot = this.dragStartSnapshot;
      if (this.getEditMode()
         != ViewModelEditMode.NONE) {
         float horizontalDelta = (float)MathUtils.floorToDecimals(
               (this.dragStartMouseX - mouseX)
                  * 0.004999999888241291D,2)
            * (this.editingOffhand ? -1 : 1);
         float verticalDelta = (float)MathUtils.floorToDecimals(
            (this.dragStartMouseY - mouseY)
               * 0.004999999888241291D,
            2
         );
         if (KeyUtils.isShiftDown()) {
            if (Math.abs(horizontalDelta) > Math.abs(verticalDelta)) {
               verticalDelta = 0.0F;
            } else {
               horizontalDelta = 0.0F;
            }
         }

         if (this.getEditMode()
            == ViewModelEditMode.TRANSLATE) {
            if (KeyUtils.isControlDown()) {
               if (this.editingOffhand) {
                  this.viewmodel
                     .offXSetting
                     .setValue(
                        snapshot.offX()
                           + horizontalDelta
                     );
                  this.viewmodel
                     .offYSetting
                     .setValue(
                        snapshot.offY()
                           + verticalDelta
                     );
               } else {
                  this.viewmodel
                     .mainXSetting
                     .setValue(
                        snapshot.mainX()
                           + horizontalDelta
                     );
                  this.viewmodel
                     .mainYSetting
                     .setValue(
                        snapshot.mainY()
                           + verticalDelta
                     );
               }
            } else {
               this.viewmodel
                  .offXSetting
                  .setValue(
                     snapshot.offX()
                        + horizontalDelta
                  );
               this.viewmodel
                  .offYSetting
                  .setValue(
                     snapshot.offY()
                        + verticalDelta
                  );
               this.viewmodel
                  .mainXSetting
                  .setValue(
                     snapshot.mainX()
                        + horizontalDelta
                  );
               this.viewmodel
                  .mainYSetting
                  .setValue(
                     snapshot.mainY()
                        + verticalDelta
                  );
            }
         } else if (this.getEditMode()
            == ViewModelEditMode.SCALE) {
            // Negate before locking: X is applied inverted, and locking the
            // raw deltas gave X and Y opposite signs (one scale grew while
            // the other shrank) for half of the drag directions.
            horizontalDelta = -horizontalDelta;
            if (KeyUtils.isShiftDown()) {
               float dominantDelta = Math.abs(horizontalDelta) >= Math.abs(verticalDelta)
                  ? horizontalDelta
                  : verticalDelta;
               float lockedMagnitude = Math.abs(dominantDelta);
               float lockedSign = Math.signum(dominantDelta);
               horizontalDelta = lockedMagnitude * lockedSign;
               verticalDelta = lockedMagnitude * lockedSign;
            }
            if (KeyUtils.isControlDown()) {
               if (this.editingOffhand) {
                  this.viewmodel
                     .offScaleXSetting
                     .setValue(
                        snapshot.offScaleX()
                           + horizontalDelta
                     );
                  this.viewmodel
                     .offScaleYSetting
                     .setValue(
                        snapshot.offScaleY()
                           + verticalDelta
                     );
               } else {
                  this.viewmodel
                     .mainScaleXSetting
                     .setValue(
                        snapshot.mainScaleX()
                           + horizontalDelta
                     );
                  this.viewmodel
                     .mainScaleYSetting
                     .setValue(
                        snapshot.mainScaleY()
                           + verticalDelta
                     );
               }
            } else {
               this.viewmodel
                  .offScaleXSetting
                  .setValue(
                     snapshot.offScaleX()
                        + horizontalDelta
                  );
               this.viewmodel
                  .offScaleYSetting
                  .setValue(
                     snapshot.offScaleY()
                        + verticalDelta
                  );
               this.viewmodel
                  .mainScaleXSetting
                  .setValue(
                     snapshot.mainScaleX()
                        + horizontalDelta
                  );
               this.viewmodel
                  .mainScaleYSetting
                  .setValue(
                     snapshot.mainScaleY()
                        + verticalDelta
                  );
            }
         } else if (this.getEditMode()
            == ViewModelEditMode.ROTATE) {
            horizontalDelta /= 0.005F;
            verticalDelta /= 0.005F;
            if (KeyUtils.isControlDown()) {
               if (this.editingOffhand) {
                  this.viewmodel
                     .offRotateXSetting
                     .setValue(
                        MathUtils.wrapAngle(
                           snapshot.offRotateX()
                              + verticalDelta)
                     );
                  this.viewmodel
                     .offRotateYSetting
                     .setValue(
                        MathUtils.wrapAngle(
                           snapshot.offRotateY()
                              + horizontalDelta)
                     );
               } else {
                  this.viewmodel
                     .mainRotateXSetting
                     .setValue(
                        MathUtils.wrapAngle(
                           snapshot.mainRotateX()
                              + verticalDelta)
                     );
                  this.viewmodel
                     .mainRotateYSetting
                     .setValue(
                        MathUtils.wrapAngle(
                           snapshot.mainRotateY()
                              + horizontalDelta)
                     );
               }
            } else {
               this.viewmodel
                  .offRotateXSetting
                  .setValue(
                     MathUtils.wrapAngle(
                        snapshot.offRotateX()
                           + verticalDelta)
                  );
               this.viewmodel
                  .offRotateYSetting
                  .setValue(
                     MathUtils.wrapAngle(
                        snapshot.offRotateY()
                           + horizontalDelta)
                  );
               this.viewmodel
                  .mainRotateXSetting
                  .setValue(
                     MathUtils.wrapAngle(
                        snapshot.mainRotateX()
                           + verticalDelta)
                  );
               this.viewmodel
                  .mainRotateYSetting
                  .setValue(
                     MathUtils.wrapAngle(
                        snapshot.mainRotateY()
                           + horizontalDelta)
                  );
            }
         }
      }
   }

   @Override
   public void onMouseClick(double mouseX, double mouseY, int button) {
      this.setEditMode(
         this.editModeForButton(button)
      );
      if (this.getEditMode()
         != ViewModelEditMode.NONE) {
         this.dragStartSnapshot = ViewModelSnapshot.capture(
            this.viewmodel
         );
         this.pushUndo(this.dragStartSnapshot);
         this.editingOffhand = mouseX
               * GuiScaleUtils.calculateScaleMultiplier(
                  this.guiScale)
            < ClientAccess.mc().getWindow().getGuiScaledWidth()
               / 2.0F;
         this.dragStartMouseX = mouseX;
         this.dragStartMouseY = mouseY;
      }
   }

   @Override
   public void onMouseRelease(double mouseX, double mouseY, int button) {
      this.setEditMode(ViewModelEditMode.NONE);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
      if (verticalScroll > -1.0D && verticalScroll < 1.0D) {
         return super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
      }

      // This override runs before ClientScreen divides mouse coordinates, so
      // mouseX is raw gui-scaled space here: compare it with the window width
      // directly. (onMouseClick receives already-divided coordinates, which is
      // why it multiplies the multiplier back.)
      boolean overOffhand = mouseX
         < ClientAccess.mc().getWindow().getGuiScaledWidth()
            / 2.0F;
      float depthDelta = (float)(verticalScroll * -0.10000000149011612D);
      if (this.scrollSnapshotTimer
         .hasElapsed(100L)) {
         this.pushUndo(ViewModelSnapshot.capture(this.viewmodel));
         // Reset only after a snapshot: resetting on every event kept the
         // timer below 100 ms during continuous scrolling, so a long scroll
         // produced a single undo step instead of one per 100 ms.
         this.scrollSnapshotTimer
            .reset();
      }
      if (KeyUtils.isShiftDown()) {
         float offRotateZ = MathUtils.wrapAngle(
            this.viewmodel.offRotateZSetting.getValue()
               + (float)verticalScroll
                  * 1e+01F);
         float mainRotateZ = MathUtils.wrapAngle(
            this.viewmodel.mainRotateZSetting.getValue()
               + (float)verticalScroll
                  * 1e+01F);
         if (KeyUtils.isControlDown()) {
            if (overOffhand) {
               this.viewmodel.offRotateZSetting.setValue(offRotateZ);
            } else {
               this.viewmodel.mainRotateZSetting.setValue(mainRotateZ);
            }
         } else {
            this.viewmodel.offRotateZSetting.setValue(offRotateZ);
            this.viewmodel.mainRotateZSetting.setValue(mainRotateZ);
         }

         return super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
      } else if (KeyUtils.isAltDown()) {
         this.adjustDepthSettings(
            this.viewmodel.mainScaleZSetting, this.viewmodel.offScaleZSetting, overOffhand, depthDelta
         );
         return super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
      } else {
         this.adjustDepthSettings(
            this.viewmodel.mainZSetting, this.viewmodel.offZSetting, overOffhand, depthDelta
         );
         return super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
      }
   }

   @Override
   //#if MC_1_21_8
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (KeyUtils.isControlDown()
         && keyCode == 90) {
         this.undoLastEdit();
      }

      if (keyCode
         == 261) {
         this.resetViewToDefaults();
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }
   //#else
   public boolean keyPressed(KeyEvent event) {
      if (KeyUtils.isControlDown()
         && event.key() == 90) {
         this.undoLastEdit();
      }

      if (event.key()
         == 261) {
         this.resetViewToDefaults();
      }

      return super.keyPressed(event);
   }
   //#endif

   private void undoLastEdit() {
      if (this.undoHistory.isEmpty()) {
         return;
      }
      this.undoHistory.getLast()
         .apply(this.viewmodel);
      if (this.undoHistory.size() != 1) {
         this.undoHistory.removeLast();
      }
      // An active drag re-applies its deltas from dragStartSnapshot every
      // frame; re-capturing the restored state keeps the undo visible.
      this.refreshDragStartIfEditing();
   }

   private void resetViewToDefaults() {
      // Snapshot the state being replaced, not the defaults that are applied:
      // pushing the defaults made the first Ctrl + Z a no-op.
      this.pushUndo(ViewModelSnapshot.capture(
         this.viewmodel
      ));
      ViewModelSnapshot.createDefaults()
         .apply(this.viewmodel);
      this.refreshDragStartIfEditing();
   }

   private void refreshDragStartIfEditing() {
      if (this.getEditMode() != ViewModelEditMode.NONE) {
         this.dragStartSnapshot = ViewModelSnapshot.capture(
            this.viewmodel
         );
      }
   }

   @Override
   public void renderBackgroundOverlay(PoseStack poseStack) {
      // Called from ClientScreen inside the gui-scale pose: raw window
      // dimensions would draw the guide and instructions off center at any
      // scale but 1.
      float guiScaleMultiplier = (float)GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
      float screenWidth = ClientAccess.mc().getWindow().getGuiScaledWidth() / guiScaleMultiplier;
//#if MC_1_21_11
      float screenHeight = ClientAccess.mc().getWindow().getGuiScaledHeight() / guiScaleMultiplier;
      RenderUtils.INSTANCE
//#else
      float screenHeight = ClientAccess.mc().getWindow().getGuiScaledHeight() / guiScaleMultiplier;
      dev.tealaxdev.china.client.render.GuiDrawUtils
//#endif
         .fillRect(
            poseStack,
            screenWidth
                  / 2.0F
               - 1.0F,
            0.0F,
            screenWidth
                  / 2.0F
               + 1.0F,
            48.0F,
            OVERLAY_COLOR
         );
      List instructions = List.of(
         "Left Click - Rotate",
         "Right Click - Move",
         "Middle Click - Scale",
         "Mouse Scroll - Move by Z",
         "Mouse Scroll + Shift - Rotate by Z",
         "Mouse Scroll + Alt - Scale by Z",
         "Hold Ctrl - Modify one",
         "Hold Shift - Lock axis",
         "Ctrl + Z - Undo",
         "Delete - Reset to defaults"
      );
      int textY = 2;

      for (Object instructionObject : instructions) {
         String instruction = (String)instructionObject;
         float textWidth = FontRenderer.INSTANCE
            .getWidth(instruction);
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               instruction,
               (screenWidth - textWidth)
                  / 2.0F,
               (50)
                  + textY,
               ColorUtils.withAlpha(
                  Color.white,180)
            );
         textY += FontRenderer.INSTANCE
               .getHeight()
            + 1;
      }

//#if MC_1_21_11
      RenderUtils.INSTANCE
//#else
      dev.tealaxdev.china.client.render.GuiDrawUtils
//#endif
         .fillRect(
            poseStack,
            screenWidth
                  / 2.0F
               - 1.0F,
            textY
               + 52,
            screenWidth
                  / 2.0F
               + 1.0F,
            screenHeight,
            OVERLAY_COLOR
         );
   }

   public ViewModelEditMode getEditMode() {
      return this.editMode;
   }

   private ViewModelEditMode editModeForButton(int button) {
      return switch (button) {
         case 0 -> ViewModelEditMode.ROTATE;
         case 1 -> ViewModelEditMode.TRANSLATE;
         case 2 -> ViewModelEditMode.SCALE;
         default -> ViewModelEditMode.NONE;
      };
   }

   private void adjustDepthSettings(
      Setting<Float> mainSetting, Setting<Float> offSetting, boolean overOffhand, float delta
   ) {
      if (KeyUtils.isControlDown()) {
         if (overOffhand) {
            offSetting.setValue(offSetting.getValue() + delta);
         } else {
            mainSetting.setValue(mainSetting.getValue() + delta);
         }
      } else {
         mainSetting.setValue(mainSetting.getValue() + delta);
         offSetting.setValue(offSetting.getValue() + delta);
      }
   }

   public void setEditMode(ViewModelEditMode mode) {
      this.editMode = mode;
   }

}

