package me.itsmahir.traceware.api.mixins.system;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.misc.GameLoopEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.client.modules.impl.miscellaneous.AutoRespawnModule;
import me.itsmahir.traceware.client.modules.impl.player.FastPlaceModule;
import me.itsmahir.traceware.client.modules.impl.player.MultiTaskModule;
import me.itsmahir.traceware.api.utils.IMinecraft;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.RunArgs;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin implements IMinecraft {

    @Shadow @Nullable public ClientPlayerEntity player;

    @Shadow private int itemUseCooldown;

    @Shadow @Final public GameOptions options;

    @Shadow public int attackCooldown;

    @Shadow public abstract void setScreen(@Nullable Screen screen);

    private int autoKitDelay = 0;

    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;setOverlay(Lnet/minecraft/client/gui/screen/Overlay;)V", shift = At.Shift.BEFORE))
    private void init(RunArgs args, CallbackInfo info) {
        TraceWare.onPostInitialize();
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;runTasks()V", shift = At.Shift.AFTER))
    private void runTickHook(boolean tick, CallbackInfo info) {
        TraceWare.EVENT_HANDLER.post(new GameLoopEvent());
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tick(CallbackInfo info) {
        TraceWare.EVENT_HANDLER.post(new TickEvent());

        if (autoKitDelay > 0) {
            autoKitDelay--;
            if (autoKitDelay == 0 && this.player != null && this.player.networkHandler != null) {
                AutoRespawnModule autoRespawn = TraceWare.MODULE_MANAGER.getModule(AutoRespawnModule.class);
                if (autoRespawn.isToggled() && autoRespawn.autoKit.getValue()) {
                    String name = autoRespawn.kitName.getValue().trim();
                    if (!name.isEmpty()) {
                        this.player.networkHandler.sendCommand("kit " + name);
                    }
                }
            }
        }
    }

    @Inject(method = "doItemUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isRiding()Z", ordinal = 0, shift = At.Shift.BEFORE))
    private void doItemUse(CallbackInfo info) {
        if (TraceWare.MODULE_MANAGER != null && TraceWare.MODULE_MANAGER.getModule(FastPlaceModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(FastPlaceModule.class).isValidItem(player.getMainHandStack().getItem())) {
            itemUseCooldown = TraceWare.MODULE_MANAGER.getModule(FastPlaceModule.class).ticks.getValue().intValue();
        }
    }

    @ModifyExpressionValue(method = "handleBlockBreaking", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"))
    private boolean handleBlockBreaking(boolean original) {
        if (TraceWare.MODULE_MANAGER != null && TraceWare.MODULE_MANAGER.getModule(MultiTaskModule.class).isToggled()) return false;
        return original;
    }

    @ModifyExpressionValue(method = "doItemUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;isBreakingBlock()Z"))
    private boolean handleInputEvents(boolean original) {
        if (TraceWare.MODULE_MANAGER != null && TraceWare.MODULE_MANAGER.getModule(MultiTaskModule.class).isToggled()) return false;
        return original;
    }

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void setScreen(Screen screen, CallbackInfo info) {
        if (screen instanceof DeathScreen && player != null && TraceWare.MODULE_MANAGER.getModule(AutoRespawnModule.class).isToggled()) {
            player.requestRespawn();

            AutoRespawnModule autoRespawn = TraceWare.MODULE_MANAGER.getModule(AutoRespawnModule.class);
            if (autoRespawn.autoKit.getValue() && !autoRespawn.kitName.getValue().trim().isEmpty()) {
                // Schedule the kit command 10 ticks from now
                autoKitDelay = 10;
            }

            info.cancel();
        }

        if (screen instanceof TitleScreen) {
            TraceWare.checkForUpdates();
        }
    }

    @Inject(method = "doAttack", at = @At("HEAD"))
    private void doAttack(CallbackInfoReturnable<Boolean> info) {
        attackCooldown = 0;
    }

    @ModifyReturnValue(method = "getWindowTitle", at = @At("RETURN"))
    private String modifyWindowTitle(String original) {
        return TraceWare.MOD_NAME + " " + TraceWare.MOD_VERSION;
    }
}