package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.SoftwareKeyMapping;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.events.KeyboardInputTickEvent;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin extends ClientInput {
    @Unique
    private final SoftwareKeyMapping softwareKey = new SoftwareKeyMapping();
    @Shadow
    @Final
    private Options options;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void onTickHead(CallbackInfo callback) {
        KeyboardInputTickEvent.Pre preEvent = new KeyboardInputTickEvent.Pre((KeyboardInput)(Object)this);
        ClientAccess.eventBus.post(preEvent);
        if (preEvent.isCancelled()) {
            this.moveVector = new Vec2(0.0F, 0.0F);
            KeyboardInputTickEvent event = new KeyboardInputTickEvent(preEvent.getInput());
            ClientAccess.eventBus.post(event);
            callback.cancel();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void onTickTail(CallbackInfo callback) {
        KeyboardInputTickEvent event = new KeyboardInputTickEvent((KeyboardInput)(Object)this);
        ClientAccess.eventBus.post(event);
    }

    @ModifyReceiver(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z"))
    private KeyMapping useGuiMovementKey(KeyMapping key) {
        if (cnclient$KeyboardInputMixin$getNO_SLOW().isToggled()
            && cnclient$KeyboardInputMixin$getNO_SLOW().isGuiMoveAllowed()
            && cnclient$KeyboardInputMixin$getNO_SLOW().guiMoveSetting.getValue()
            && key != this.options.keyShift) {
            int keyCode = ((KeyMappingAccessor)key).getKey().getValue();
            if (keyCode == -1) {
                return key;
            }

            // A key mapping can be bound to a mouse button; glfwGetKey() would
            // always report RELEASE for those. isPhysicallyDown() dispatches on
            // InputConstants.Type and queries the right GLFW source.
            this.softwareKey.setDown(KeyUtils.isPhysicallyDown(key));
            return this.softwareKey;
        } else {
            return key;
        }
    }
    @Unique
    private static NoSlowModule cnclient$KeyboardInputMixin$getNO_SLOW() {
       return ClientContext.getModule(NoSlowModule.class);
    }
}
