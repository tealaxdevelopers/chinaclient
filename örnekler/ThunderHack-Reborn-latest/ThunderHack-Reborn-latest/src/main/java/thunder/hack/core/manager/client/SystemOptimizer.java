package thunder.hack.core.manager.client;

import thunder.hack.ThunderHack;
import thunder.hack.core.manager.IManager;

import java.util.concurrent.atomic.AtomicLong;

import static thunder.hack.core.manager.IManager.mc;

public class SystemOptimizer implements IManager {
    private static long lastNativeOptTime = 0;
    private static long lastTrimTime = 0;
    private static boolean fullOptimizeDone = false;
    private static final AtomicLong optCount = new AtomicLong(0);
    private static Thread worker;

    public static synchronized void start() {
        if (worker != null && worker.isAlive()) return;

        worker = new Thread(() -> {
            if (NativeOptimizer.isRavexLoaded()) {
                try {
                    NativeOptimizer.trimMemory();
                    NativeOptimizer.setHighPriority();
                    String info = NativeOptimizer.getSystemInfo();
                    String checks = NativeOptimizer.runChecks();
                    int score = NativeOptimizer.getScore();
                    ThunderHack.LOGGER.info("[SystemOptimizer] RaveX bridge ready — score: {}/100, sys: {}",
                        score, info != null ? info : "n/a");
                    if (checks != null) {
                        ThunderHack.LOGGER.info("[SystemOptimizer] Native checks: {}", checks);
                    }
                } catch (Throwable ignored) {}
            }

            if (!fullOptimizeDone && NativeOptimizer.isLoaded()) {
                try {
                    int count = NativeOptimizer.nativeFullOptimize();
                    ThunderHack.LOGGER.info("[SystemOptimizer] Full native optimization applied ({} ops)", count);
                    fullOptimizeDone = true;
                } catch (Throwable ignored) {}
            }

            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(5000);
                    if (mc == null || mc.world == null) continue;

                    long now = System.currentTimeMillis();

                    if (now - lastNativeOptTime > 60_000 && NativeOptimizer.isLoaded()) {
                        runNativeOptimisation();
                        NativeOptimizer.optimize();
                        lastNativeOptTime = now;
                    }

                    if (now - lastTrimTime > 300_000 && NativeOptimizer.isLoaded()) {
                        NativeOptimizer.nativeTrimWorkingSet();
                        NativeOptimizer.trimMemory();
                        lastTrimTime = now;
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception ignored) {}
            }
        }, "ThunderHack-SystemOptimizer");

        worker.setDaemon(true);
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.start();
    }

    public static void onWorldLoad() {
        if (NativeOptimizer.isLoaded()) {
            new Thread(() -> {
                try {
                    Thread.sleep(1000);
                    NativeOptimizer.nativeFullOptimize();
                    NativeOptimizer.nativeSetThreadAffinity();
                    NativeOptimizer.nativeSetTimerResolution();
                    NativeOptimizer.nativePreventPowerThrottling();
                    ThunderHack.LOGGER.info("[SystemOptimizer] World-load optimizations applied");
                } catch (Throwable ignored) {}
            }, "ThunderHack-WorldOptimizer").start();
        }
        lastNativeOptTime = System.currentTimeMillis();
        lastTrimTime = System.currentTimeMillis();
    }

    public static void onGuiOpen() {
    }

    private static void runNativeOptimisation() {
        try {
            int freedKb = NativeOptimizer.nativeOptimize();
            optCount.incrementAndGet();
            if (freedKb > 0) {
                ThunderHack.LOGGER.info("[SystemOptimizer] Native optimisation freed ~{} KB (total runs: {})",
                        freedKb, optCount.get());
            }
        } catch (Throwable t) {
            ThunderHack.LOGGER.warn("[SystemOptimizer] Native optimisation failed: {}", t.getMessage());
        }
    }

    public static long getTotalOptimisationCount() { return optCount.get(); }
}
