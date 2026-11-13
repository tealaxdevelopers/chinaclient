package me.itsmahir.traceware.api.managers;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderOverlayEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.client.modules.impl.combat.AutoCrystalModule;
import me.itsmahir.traceware.client.modules.impl.client.RendersModule;
import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.api.utils.animations.Easing;
import me.itsmahir.traceware.api.utils.graphics.Renderer2D;
import me.itsmahir.traceware.api.utils.graphics.Renderer3D;
import me.itsmahir.traceware.api.utils.minecraft.WorldUtils;
import me.itsmahir.traceware.api.utils.miscellaneous.RenderPosition;
import me.itsmahir.traceware.api.utils.system.Counter;
import me.itsmahir.traceware.api.utils.system.MathUtils;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.awt.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class RenderManager implements IMinecraft {

    private final Counter counter = new Counter();
    @Getter private int fps;
    @Getter public CopyOnWriteArrayList<RenderPosition> renderPositions = new CopyOnWriteArrayList<>();
    @Getter public CopyOnWriteArrayList<FadePosition> crystalFadePositions = new CopyOnWriteArrayList<>();

    private Target crystalTarget;
    private BlockPos prevPosition = null;
    private Vec3d renderPosition = null;

    private long animationStart = 0;

    public RenderManager() {
        TraceWare.EVENT_HANDLER.subscribe(this);
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderOverlayEvent event) {
        fps = counter.getCount();
        counter.increment();
    }

    @SubscribeEvent
    public void onRenderWorld$placePositions(RenderWorldEvent event) {
        if (mc.player == null || mc.world == null || renderPositions.isEmpty()) return;
        RendersModule module = TraceWare.MODULE_MANAGER.getModule(RendersModule.class);

        for (RenderPosition position : renderPositions) {
            float scale = position.get();
            Box box = new Box(position.getPos());
            if (module.mode.getValue().equals("Shrink")) box = new Box(position.getPos()).contract(0.5).expand(MathHelper.clamp(scale / 2.0, 0.0, 0.5));

            if (module.renderMode.getValue().equalsIgnoreCase("Fill") || module.renderMode.getValue().equalsIgnoreCase("Both")) Renderer3D.renderBox(event.getMatrices(), box, module.getColor(module.mode.getValue(), module.fillColor.getColor(), scale));
            if (module.renderMode.getValue().equalsIgnoreCase("Outline") || module.renderMode.getValue().equalsIgnoreCase("Both")) Renderer3D.renderBoxOutline(event.getMatrices(), box, module.getColor(module.mode.getValue(), module.outlineColor.getColor(), scale));
        }

        renderPositions.removeIf(p -> Easing.toDelta(p.getStartTime(), TraceWare.MODULE_MANAGER.getModule(RendersModule.class).duration.getValue().intValue()) >= 1.0f);
    }

    @SubscribeEvent
    public void onRenderWorld$autoCrystal(RenderWorldEvent event) {
        if (mc.player == null || mc.world == null) return;

        AutoCrystalModule autoCrystalModule = TraceWare.MODULE_MANAGER.getModule(AutoCrystalModule.class);
        RendersModule rendersModule = TraceWare.MODULE_MANAGER.getModule(RendersModule.class);

        if (autoCrystalModule.animationMode.getValue().equals("MultiFade")) {
            for (FadePosition fadePos : crystalFadePositions) {
                float delta = Easing.toDelta(fadePos.getStartTime(), autoCrystalModule.duration.getValue().intValue());
                if (delta >= 1.0f) continue;

                float trailScale = 1.0f - delta;
                Box fadeBox = new Box(fadePos.getPosition());
                if (autoCrystalModule.mode.getValue().equals("Shrink"))
                    fadeBox = new Box(fadePos.getPosition()).contract(0.5).expand(MathHelper.clamp(trailScale / 2.0, 0.0, 0.5));

                if (autoCrystalModule.renderMode.getValue().equalsIgnoreCase("Fill") || autoCrystalModule.renderMode.getValue().equalsIgnoreCase("Both"))
                    Renderer3D.renderBox(event.getMatrices(), fadeBox, rendersModule.getColor(autoCrystalModule.mode.getValue(), autoCrystalModule.fillColor.getColor(), trailScale));
                if (autoCrystalModule.renderMode.getValue().equalsIgnoreCase("Outline") || autoCrystalModule.renderMode.getValue().equalsIgnoreCase("Both"))
                    Renderer3D.renderBoxOutline(event.getMatrices(), fadeBox, rendersModule.getColor(autoCrystalModule.mode.getValue(), autoCrystalModule.outlineColor.getColor(), trailScale));
            }

            crystalFadePositions.removeIf(p -> Easing.toDelta(p.getStartTime(), autoCrystalModule.duration.getValue().intValue()) >= 1.0f);

            if (crystalTarget == null || crystalTarget.getPosition() == null || crystalTarget.getTarget() != 1) return;
        } else {
            if (!crystalFadePositions.isEmpty()) crystalFadePositions.clear();
        }

        if (crystalTarget == null || crystalTarget.getPosition() == null) return;

        float scale;
        if (crystalTarget.getTarget() == 1) {
            if (autoCrystalModule.animationMode.getValue().equals("MultiFade")) {
                scale = 1.0f;
            } else {
                scale = Easing.ease(Easing.toDelta(crystalTarget.getTime(), autoCrystalModule.duration.getValue().intValue()), Easing.Method.EASE_OUT_CUBIC);
            }
        } else {
            scale = 1.0f - Easing.ease(Easing.toDelta(crystalTarget.getTime(), autoCrystalModule.duration.getValue().intValue()), Easing.Method.EASE_IN_CUBIC);
        }

        Box box = new Box(crystalTarget.getPosition());
        if (autoCrystalModule.mode.getValue().equals("Shrink")) box = new Box(crystalTarget.getPosition()).contract(0.5).expand(MathHelper.clamp(scale / 2.0, 0.0, 0.5));

        if(autoCrystalModule.animationMode.getValue().equals("Slide")) {
            if(renderPosition == null) renderPosition = MathUtils.getVec(crystalTarget.getPosition());

            if(!WorldUtils.equals(crystalTarget.getPosition(), prevPosition)) {
                animationStart = System.currentTimeMillis();
                prevPosition = crystalTarget.getPosition();
            }

            float easing = Easing.ease(Easing.toDelta(animationStart, (int) (Math.pow(autoCrystalModule.slideSmoothness.getValue().doubleValue(), 1.4) * 1000)), Easing.Method.EASE_OUT_QUART);
            renderPosition = renderPosition.add(MathUtils.scale(MathUtils.getVec(crystalTarget.getPosition()).subtract(renderPosition), easing));

            box = MathUtils.getBox(renderPosition);
            if (autoCrystalModule.mode.getValue().equals("Shrink")) box = MathUtils.getBox(renderPosition).contract(0.5).expand(MathHelper.clamp(scale / 2.0, 0.0, 0.5));
        }

        if (autoCrystalModule.renderMode.getValue().equalsIgnoreCase("Fill") || autoCrystalModule.renderMode.getValue().equalsIgnoreCase("Both"))
            Renderer3D.renderBox(event.getMatrices(), box, rendersModule.getColor(autoCrystalModule.mode.getValue(), autoCrystalModule.fillColor.getColor(), scale));
        if (autoCrystalModule.renderMode.getValue().equalsIgnoreCase("Outline") || autoCrystalModule.renderMode.getValue().equalsIgnoreCase("Both"))
            Renderer3D.renderBoxOutline(event.getMatrices(), box, rendersModule.getColor(autoCrystalModule.mode.getValue(), autoCrystalModule.outlineColor.getColor(), scale));
    }

    @SubscribeEvent
    public void onRenderWorld$autoCrystalExtra(RenderWorldEvent.Post event) {
        if (mc.player == null || mc.world == null) return;
        if (crystalTarget == null || crystalTarget.getPosition() == null) return;
        if (crystalTarget.getTarget() != 1) return;

        MatrixStack matrices = event.getMatrices();
        AutoCrystalModule module = TraceWare.MODULE_MANAGER.getModule(AutoCrystalModule.class);

        Vec3d vec3d = new Vec3d(crystalTarget.getPosition().toCenterPos().x - mc.getEntityRenderDispatcher().camera.getPos().x, crystalTarget.getPosition().toCenterPos().y - mc.getEntityRenderDispatcher().camera.getPos().y, crystalTarget.getPosition().toCenterPos().z - mc.getEntityRenderDispatcher().camera.getPos().z);
        if(module.animationMode.getValue().equals("Slide")) vec3d = new Vec3d(renderPosition.x + 0.5 - mc.getEntityRenderDispatcher().camera.getPos().x, renderPosition.y + 0.5 - mc.getEntityRenderDispatcher().camera.getPos().y, renderPosition.z + 0.5 - mc.getEntityRenderDispatcher().camera.getPos().z);

        if (module.icon.getValue()) {
            float scaling = module.iconScale.getValue().floatValue() / 100.0f;

            matrices.push();
            matrices.translate(vec3d.x, vec3d.y, vec3d.z);
            matrices.multiply(mc.getEntityRenderDispatcher().getRotation());
            matrices.scale(scaling, -scaling, scaling);

            Renderer2D.renderCircle(matrices, 0, 0, 12.f, new Color(0, 0, 0, 100));
            Renderer2D.renderCircle(matrices, 0, 0, 12.0f - module.iconRadius.getValue().floatValue(), module.iconColor.getColor());

            if (module.renderDamage.getValue()) {
                Renderer2D.renderTexture(matrices, -5.5f, -8.5f, 5.5f, 2.5f, Identifier.of(TraceWare.MOD_ID, "textures/crystal.png"), Color.WHITE);

                matrices.push();
                float damageScaling = module.damageScale.getValue().floatValue();
                matrices.scale(0.45f * damageScaling, 0.45f * damageScaling, 0.45f * damageScaling);

                String text = module.getCalculationDamage();
                TraceWare.FONT_MANAGER.drawTextWithShadow(matrices, text, -TraceWare.FONT_MANAGER.getWidth(text) / 2 - 1, 7, mc.getBufferBuilders().getEntityVertexConsumers(), Color.WHITE);

                matrices.pop();
            } else {
                Renderer2D.renderTexture(matrices, -6.5f, -6.5f, 6.5f, 6.5f, Identifier.of(TraceWare.MOD_ID, "textures/crystal.png"), Color.WHITE);
            }

            matrices.pop();
        } else {
            if (module.renderDamage.getValue()) {
                matrices.push();
                matrices.translate(vec3d.x, vec3d.y, vec3d.z);
                matrices.multiply(mc.getEntityRenderDispatcher().getRotation());
                float damageScaling = module.damageScale.getValue().floatValue();
                matrices.scale(0.025f * damageScaling, -0.025f * damageScaling, 0.025f * damageScaling);

                String text = module.getCalculationDamage();
                TraceWare.FONT_MANAGER.drawTextWithShadow(matrices, text, -TraceWare.FONT_MANAGER.getWidth(text) / 2, -TraceWare.FONT_MANAGER.getHeight() / 2, mc.getBufferBuilders().getEntityVertexConsumers(), Color.WHITE);

                matrices.pop();
            }
        }
    }

    public void setRenderPosition(BlockPos position) {
        if (!TraceWare.MODULE_MANAGER.getModule(AutoCrystalModule.class).isToggled()) position = null;

        AutoCrystalModule autoCrystalModule = TraceWare.MODULE_MANAGER.getModule(AutoCrystalModule.class);

        if (position == null) {
            if (crystalTarget != null) {
                if (crystalTarget.getTarget() != 0) {
                    if (autoCrystalModule.animationMode.getValue().equals("MultiFade") && crystalTarget.getPosition() != null) {
                        crystalFadePositions.add(new FadePosition(crystalTarget.getPosition(), System.currentTimeMillis()));
                    }
                    crystalTarget.setTarget(0);
                    crystalTarget.setTime(System.currentTimeMillis());
                }
            } else {
                crystalTarget = new Target(null, 0, System.currentTimeMillis());
            }
        } else {
            if (autoCrystalModule.animationMode.getValue().equals("MultiFade")) {
                boolean isNewPosition = crystalTarget == null || crystalTarget.getTarget() == 0 || !WorldUtils.equals(position, crystalTarget.getPosition());
                if (isNewPosition) {
                    if (crystalTarget != null && crystalTarget.getPosition() != null && crystalTarget.getTarget() == 1) {
                        crystalFadePositions.add(new FadePosition(crystalTarget.getPosition(), System.currentTimeMillis()));
                    }
                }
            }

            if (crystalTarget == null || crystalTarget.getTarget() == 0) {
                crystalTarget = new Target(position, 1, System.currentTimeMillis());
            } else {
                crystalTarget.setPosition(position);
            }
        }
    }

    @AllArgsConstructor @Getter @Setter
    public static class Target {
        private BlockPos position;
        private int target;
        private long time;
    }

    @AllArgsConstructor @Getter @Setter
    public static class FadePosition {
        private BlockPos position;
        private long startTime;
    }
}