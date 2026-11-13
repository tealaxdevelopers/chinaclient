 














package grim.modules.visuals;

import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.settings.ActionSetting;
import grim.settings.BoolSetting;
import grim.settings.GroupSetting;
import grim.settings.SliderSetting;

import java.awt.Color;

public final class ViewModel extends Module {
    
    private final BoolSetting workOnItems = new BoolSetting("Work On Items", true); 
    private final BoolSetting workOnArm = new BoolSetting("Work On Arm", false); 
    private final BoolSetting dragMode = new BoolSetting("Drag Mode", true); 
    private final GroupSetting mainHand = new GroupSetting("Main Hand"); 
    private final SliderSetting mainPositionX = new SliderSetting(this.mainHand, "Main Position X", 0.0, -3.0, 3.0, 0.01); 
    private final SliderSetting mainPositionY = new SliderSetting(this.mainHand, "Main Position Y", 0.0, -3.0, 3.0, 0.01); 
    private final SliderSetting mainPositionZ = new SliderSetting(this.mainHand, "Main Position Z", 0.0, -3.0, 3.0, 0.01); 
    private final SliderSetting mainRotationX = new SliderSetting(this.mainHand, "Main Rotation X", 0.0, -180.0, 180.0, 1.0); 
    private final SliderSetting mainRotationY = new SliderSetting(this.mainHand, "Main Rotation Y", 0.0, -180.0, 180.0, 1.0); 
    private final SliderSetting mainRotationZ = new SliderSetting(this.mainHand, "Main Rotation Z", 0.0, -180.0, 180.0, 1.0); 
    private final SliderSetting scale = new SliderSetting(this.mainHand, "Scale", 1.0, 0.1, 2.0, 0.01); 
    private final ActionSetting reset = new ActionSetting(this.mainHand, "Reset"); 
    private final GroupSetting arm = new GroupSetting("Arm"); 
    private final SliderSetting armPositionX = new SliderSetting(this.arm, "Arm Position X", 0.0, -3.0, 3.0, 0.01); 
    private final SliderSetting armPositionY = new SliderSetting(this.arm, "Arm Position Y", 0.0, -3.0, 3.0, 0.01); 
    private final SliderSetting armPositionZ = new SliderSetting(this.arm, "Arm Position Z", 0.0, -3.0, 3.0, 0.01); 
    private final SliderSetting armRotationX = new SliderSetting(this.arm, "Arm Rotation X", 0.0, -180.0, 180.0, 1.0); 
    private final SliderSetting armRotationY = new SliderSetting(this.arm, "Arm Rotation Y", 0.0, -180.0, 180.0, 1.0); 
    private final SliderSetting armRotationZ = new SliderSetting(this.arm, "Arm Rotation Z", 0.0, -180.0, 180.0, 1.0); 
    private final SliderSetting armScale = new SliderSetting(this.arm, "Scale", 1.0, 0.1, 2.0, 0.01); 
    private final ActionSetting armReset = new ActionSetting(this.arm, "Reset"); 
    private final GroupSetting offHand = new GroupSetting("Off Hand"); 
    private final SliderSetting offPositionX = new SliderSetting(this.offHand, "Off Position X", 0.0, -3.0, 3.0, 0.01); 
    private final SliderSetting offPositionY = new SliderSetting(this.offHand, "Off Position Y", 0.0, -3.0, 3.0, 0.01); 
    private final SliderSetting offPositionZ = new SliderSetting(this.offHand, "Off Position Z", 0.0, -3.0, 3.0, 0.01); 
    private final SliderSetting offRotationX = new SliderSetting(this.offHand, "Off Rotation X", 0.0, -180.0, 180.0, 1.0); 
    private final SliderSetting offRotationY = new SliderSetting(this.offHand, "Off Rotation Y", 0.0, -180.0, 180.0, 1.0); 
    private final SliderSetting offRotationZ = new SliderSetting(this.offHand, "Off Rotation Z", 0.0, -180.0, 180.0, 1.0); 
    private final SliderSetting offHandScale = new SliderSetting(this.offHand, "Scale", 1.0, 0.1, 2.0, 0.01); 
    private final ActionSetting offHandReset = new ActionSetting(this.offHand, "Reset"); 

    private final Transform main = new Transform();
    private final Transform armTransform = new Transform();
    private final Transform off = new Transform();

    public ViewModel() {
        super("View Model", "Changes the first-person view model", Category.VISUALS);
        registerSettings(workOnItems, workOnArm, dragMode, mainHand, mainPositionX, mainPositionY, mainPositionZ, mainRotationX, mainRotationY, mainRotationZ, scale, reset, arm, armPositionX, armPositionY, armPositionZ, armRotationX, armRotationY, armRotationZ, armScale, armReset, offHand, offPositionX, offPositionY, offPositionZ, offRotationX, offRotationY, offRotationZ, offHandScale, offHandReset);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        syncAll(true);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        syncAll(dragMode.get());
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        ItemStack mainStack = player.getMainHandStack() == null ? ItemStack.EMPTY : player.getMainHandStack();
        ItemStack offStack = player.getOffHandStack() == null ? ItemStack.EMPTY : player.getOffHandStack();
        float width = context.screenWidth();
        float height = context.screenHeight();
        if (shouldRender(mainStack)) {
            Transform transform = mainStack.isEmpty() ? armTransform : main;
            drawHand(context, width * 0.72f, height * 0.94f, 210.0, transform, mainStack, width, height);
        }
        if (shouldRender(offStack)) {
            drawHand(context, width * 0.28f, height * 0.94f, 330.0, off, offStack, width, height);
        }
    }

    public void resetMainHand() {
        mainPositionX.set(0.0);
        mainPositionY.set(0.0);
        mainPositionZ.set(0.0);
        mainRotationX.set(0.0);
        mainRotationY.set(0.0);
        mainRotationZ.set(0.0);
        scale.set(1.0);
        syncAll(true);
    }

    public void resetArm() {
        armPositionX.set(0.0);
        armPositionY.set(0.0);
        armPositionZ.set(0.0);
        armRotationX.set(0.0);
        armRotationY.set(0.0);
        armRotationZ.set(0.0);
        armScale.set(1.0);
        syncAll(true);
    }

    public void resetOffHand() {
        offPositionX.set(0.0);
        offPositionY.set(0.0);
        offPositionZ.set(0.0);
        offRotationX.set(0.0);
        offRotationY.set(0.0);
        offRotationZ.set(0.0);
        offHandScale.set(1.0);
        syncAll(true);
    }

    private boolean shouldRender(ItemStack stack) {
        return stack.isEmpty() ? workOnArm.get() : workOnItems.get();
    }

    private void drawHand(RenderContext context, float anchorX, float anchorY, double baseAngle,
                          Transform transform, ItemStack stack, float screenWidth, float screenHeight) {
        double angle = Math.toRadians(baseAngle + transform.rotationZ + transform.rotationY * 0.35);
        double length = screenHeight * 0.16 * transform.scale * (1.0 + transform.rotationX / 540.0 + transform.z * 0.10);
        length = Math.max(20.0, Math.min(screenHeight * 0.55, length));
        float startX = anchorX + (float) (transform.x * screenWidth * 0.10);
        float startY = anchorY + (float) (transform.y * screenHeight * 0.10 + transform.z * screenHeight * 0.04);
        float endX = startX + (float) (Math.cos(angle) * length);
        float endY = startY + (float) (Math.sin(angle) * length);

        float width = (float) Math.max(2.0, 11.0 * transform.scale);
        Color sleeve = new Color(62, 110, 196, 200);
        Color skin = new Color(236, 202, 174, 210);
        context.draw2DLine(startX, startY, endX, endY, sleeve, width);
        context.draw2DLine(startX, startY, endX, endY, skin, Math.max(1.0f, width * 0.62f));

        if (!stack.isEmpty()) {
            float size = (float) Math.max(8.0, 16.0 * transform.scale);
            Color itemColor = itemColor(stack);
            context.draw2DRect(endX - size * 0.5f, endY - size * 0.5f, size, size, itemColor);
            context.draw2DOutline(endX - size * 0.5f, endY - size * 0.5f, size, size,
                    new Color(20, 20, 24, 180), 1.0f);
        }
    }

    private Color itemColor(ItemStack stack) {
        if (stack.isSword() || stack.isTool() || stack.isMace()) {
            return new Color(196, 204, 214, 220);
        }
        if (stack.isBlockItem()) {
            return new Color(94, 166, 92, 220);
        }
        if (stack.isPotion()) {
            return new Color(210, 86, 196, 220);
        }
        if (stack.isFood() || stack.isGapple()) {
            return new Color(238, 178, 62, 220);
        }
        if (stack.isBow() || stack.isCrossbow()) {
            return new Color(150, 112, 66, 220);
        }
        return new Color(220, 220, 228, 210);
    }

    private void syncAll(boolean snap) {
        sync(main, mainPositionX.get(), mainPositionY.get(), mainPositionZ.get(),
                mainRotationX.get(), mainRotationY.get(), mainRotationZ.get(), scale.get(), snap);
        sync(armTransform, armPositionX.get(), armPositionY.get(), armPositionZ.get(),
                armRotationX.get(), armRotationY.get(), armRotationZ.get(), armScale.get(), snap);
        sync(off, offPositionX.get(), offPositionY.get(), offPositionZ.get(),
                offRotationX.get(), offRotationY.get(), offRotationZ.get(), offHandScale.get(), snap);
    }

    private void sync(Transform transform, double x, double y, double z, double rotationX,
                      double rotationY, double rotationZ, double targetScale, boolean snap) {
        double factor = snap ? 1.0 : 0.25;
        transform.x += (x - transform.x) * factor;
        transform.y += (y - transform.y) * factor;
        transform.z += (z - transform.z) * factor;
        transform.rotationX += (rotationX - transform.rotationX) * factor;
        transform.rotationY += (rotationY - transform.rotationY) * factor;
        transform.rotationZ += (rotationZ - transform.rotationZ) * factor;
        transform.scale += (targetScale - transform.scale) * factor;
    }

    private static final class Transform {
        private double x;
        private double y;
        private double z;
        private double rotationX;
        private double rotationY;
        private double rotationZ;
        private double scale = 1.0;
    }
}
