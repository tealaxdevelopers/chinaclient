package me.itsmahir.traceware.client.modules.impl.visuals.particles;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ParticleManager {

    private static final int MAX_PARTICLES = 600;
    private static final double CULL_DISTANCE_SQ = 64.0 * 64.0;
    private static final int CIRCLE_SEGMENTS = 16;

    private static final float[] CIRCLE_X = new float[CIRCLE_SEGMENTS + 1];
    private static final float[] CIRCLE_Y = new float[CIRCLE_SEGMENTS + 1];
    static {
        for (int i = 0; i <= CIRCLE_SEGMENTS; i++) {
            double angle = 2.0 * Math.PI * i / CIRCLE_SEGMENTS;
            CIRCLE_X[i] = (float) Math.cos(angle);
            CIRCLE_Y[i] = (float) Math.sin(angle);
        }
    }

    private final List<Particle> particles = new CopyOnWriteArrayList<>();
    private static final Random RANDOM = Random.create();

    private final Quaternionf rotYaw = new Quaternionf();
    private final Quaternionf rotPitch = new Quaternionf();

    public void addBouncy(Vec3d pos, Vec3d motion, double time, int color, int shadowColor, boolean glow) {
        if (particles.size() >= MAX_PARTICLES) return;
        particles.add(new BouncyParticle(pos, motion, time, color, shadowColor, glow));
    }

    public void addFriction(Vec3d pos, Vec3d motion, double friction, double time, int color, int shadowColor, boolean glow) {
        if (particles.size() >= MAX_PARTICLES) return;
        particles.add(new FrictionParticle(pos, motion, friction, time, color, shadowColor, glow));
    }

    public void tick() {
        particles.removeIf(Particle::tick);
    }

    public void render(MatrixStack matrices, float tickDelta) {
        if (particles.isEmpty()) return;

        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        Vec3d cameraPos = camera.getPos();

        long now = System.currentTimeMillis();

        boolean hasVisible = false;
        for (Particle particle : particles) {
            if (particle.canRender(cameraPos, tickDelta, now)) {
                hasVisible = true;
                break;
            }
        }

        if (!hasVisible) return;

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        BufferBuilder buffer = Tessellator.getInstance().begin(
                VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        rotYaw.identity().rotationY((float) Math.toRadians(-camera.getYaw()));
        rotPitch.identity().rotationX((float) Math.toRadians(camera.getPitch()));

        for (Particle particle : particles) {
            particle.render(matrices, buffer, cameraPos, tickDelta, now, rotYaw, rotPitch);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    public void clear() {
        particles.clear();
    }

    public boolean isEmpty() {
        return particles.isEmpty();
    }

    public int size() {
        return particles.size();
    }

    private interface Particle {
        boolean tick();
        boolean canRender(Vec3d cameraPos, float tickDelta, long now);
        void render(MatrixStack matrices, BufferBuilder buffer, Vec3d cameraPos,
                    float tickDelta, long now, Quaternionf rotYaw, Quaternionf rotPitch);
    }

    private static int alphaMulti(int color, float alpha) {
        int a = (color >> 24) & 0xFF;
        int alp = (int) (a * alpha);
        return (alp & 0xFF) << 24 | (color & 0x00FFFFFF);
    }

    private static void renderCircle(Matrix4f matrix, BufferBuilder buffer,
                                     float radius, float z, int color) {
        for (int i = 0; i < CIRCLE_SEGMENTS; i++) {
            float x1 = CIRCLE_X[i]     * radius;
            float y1 = CIRCLE_Y[i]     * radius;
            float x2 = CIRCLE_X[i + 1] * radius;
            float y2 = CIRCLE_Y[i + 1] * radius;
            buffer.vertex(matrix, 0,  0,  z).color(color);
            buffer.vertex(matrix, x1, y1, z).color(color);
            buffer.vertex(matrix, x2, y2, z).color(color);
        }
    }

    private static abstract class BaseParticle implements Particle {
        protected final int color;
        protected final int shadowColor;
        protected final boolean glow;
        protected final long startTime;
        protected final double lifetime;
        protected final long lifetimeMillis;
        protected Vec3d pos;
        protected Vec3d prevPos;

        protected BaseParticle(Vec3d pos, double time, int color, int shadowColor, boolean glow) {
            this.pos = pos;
            this.prevPos = pos;
            this.color = color;
            this.shadowColor = shadowColor;
            this.glow = glow;
            this.startTime = System.currentTimeMillis();
            this.lifetime = time;
            this.lifetimeMillis = (long) (time * 1000.0);
        }

        @Override
        public boolean canRender(Vec3d cameraPos, float tickDelta, long now) {
            long elapsed = now - startTime;
            if (elapsed > lifetimeMillis) return false;

            double age = elapsed / 1000.0 / lifetime;
            float alpha = calcAlpha(MathHelper.clamp(age, 0.0, 1.0));
            if (alpha <= 0.0f) return false;

            double x = MathHelper.lerp(tickDelta, prevPos.x, pos.x) - cameraPos.x;
            double y = MathHelper.lerp(tickDelta, prevPos.y, pos.y) - cameraPos.y;
            double z = MathHelper.lerp(tickDelta, prevPos.z, pos.z) - cameraPos.z;

            return x * x + y * y + z * z <= CULL_DISTANCE_SQ;
        }

        @Override
        public void render(MatrixStack matrices, BufferBuilder buffer, Vec3d cameraPos,
                           float tickDelta, long now, Quaternionf rotYaw, Quaternionf rotPitch) {
            long elapsed = now - startTime;
            double age = elapsed / 1000.0 / lifetime;
            float alpha = calcAlpha(MathHelper.clamp(age, 0.0, 1.0));

            double x = MathHelper.lerp(tickDelta, prevPos.x, pos.x) - cameraPos.x;
            double y = MathHelper.lerp(tickDelta, prevPos.y, pos.y) - cameraPos.y;
            double z = MathHelper.lerp(tickDelta, prevPos.z, pos.z) - cameraPos.z;

            matrices.push();
            matrices.translate(x, y, z);
            matrices.scale(0.02f, 0.02f, 0.02f);
            matrices.multiply(rotYaw);
            matrices.multiply(rotPitch);

            Matrix4f matrix = matrices.peek().getPositionMatrix();
            int shadow = alphaMulti(shadowColor, alpha);
            int main   = alphaMulti(color, alpha);

            if (glow) {
                int glowColor = alphaMulti(color, alpha * 0.4f);
                renderCircle(matrix, buffer, 4.0f, -0.02f,  glowColor);
                renderCircle(matrix, buffer, 2.5f, -0.015f, glowColor);
            }
            renderCircle(matrix, buffer, 2.0f, -0.01f, shadow);
            renderCircle(matrix, buffer, 1.0f,  0.0f,  main);

            matrices.pop();
        }
    }

    private static class BouncyParticle extends BaseParticle {
        private double motionX, motionY, motionZ;

        private BouncyParticle(Vec3d pos, Vec3d motion, double time, int color, int shadowColor, boolean glow) {
            super(pos, time, color, shadowColor, glow);
            this.motionX = motion.x;
            this.motionY = motion.y;
            this.motionZ = motion.z;
            tick();
        }

        @Override
        public boolean tick() {
            if (System.currentTimeMillis() - startTime > lifetimeMillis) return true;

            prevPos = pos;

            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world != null && mc.player != null) {
                Box box = new Box(pos.x - 0.025, pos.y - 0.025, pos.z - 0.025,
                        pos.x + 0.025, pos.y + 0.025, pos.z + 0.025);
                if (mc.world.getBlockCollisions(mc.player,
                        expandTowards(box, motionX, motionY, motionZ)).iterator().hasNext()) {
                    if (motionX != 0.0 && mc.world.getBlockCollisions(mc.player, expandTowards(box, motionX, 0, 0)).iterator().hasNext()) {
                        motionX *= -0.7;
                    }
                    if (motionY != 0.0 && mc.world.getBlockCollisions(mc.player, expandTowards(box, 0, motionY, 0)).iterator().hasNext()) {
                        motionY *= -0.7;
                    }
                    if (motionZ != 0.0 && mc.world.getBlockCollisions(mc.player, expandTowards(box, 0, 0, motionZ)).iterator().hasNext()) {
                        motionZ *= -0.7;
                    }
                }
            }

            pos = pos.add(motionX, motionY, motionZ);
            motionX *= 0.98;
            motionZ *= 0.98;
            motionY = (motionY - 0.08) * 0.98;
            return false;
        }
    }

    private static class FrictionParticle extends BaseParticle {
        private final double friction;
        private Vec3d motion;

        private FrictionParticle(Vec3d pos, Vec3d motion, double friction, double time,
                                 int color, int shadowColor, boolean glow) {
            super(pos, time, color, shadowColor, glow);
            this.motion = motion;
            this.friction = friction;
            tick();
        }

        @Override
        public boolean tick() {
            if (System.currentTimeMillis() - startTime > lifetimeMillis) return true;
            prevPos = pos;
            motion = motion.multiply(friction);
            pos = pos.add(motion);
            return false;
        }
    }

    private static Box expandTowards(Box box, double x, double y, double z) {
        return new Box(
                box.minX + (x < 0 ? x : 0), box.minY + (y < 0 ? y : 0), box.minZ + (z < 0 ? z : 0),
                box.maxX + (x > 0 ? x : 0), box.maxY + (y > 0 ? y : 0), box.maxZ + (z > 0 ? z : 0)
        );
    }

    private static float calcAlpha(double delta) {
        if (delta < 0.1)  return (float) (delta * 10.0);
        if (delta > 0.5)  return (float) (1.0 - (delta - 0.5) * 2.0);
        return 1.0f;
    }

    public static Vec3d randomMotion(double speed) {
        double yaw   = RANDOM.nextDouble() * 2.0 * Math.PI;
        double pitch = RANDOM.nextDouble() * 2.0 * Math.PI;
        double c = Math.abs(Math.cos(pitch));
        return new Vec3d(speed * Math.cos(yaw) * c, speed * -Math.sin(pitch), speed * Math.sin(yaw) * c);
    }
}