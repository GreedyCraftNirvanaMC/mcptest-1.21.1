package com.gctn.mcptest.mixin;

import com.gctn.mcptest.client.ClientBridge;
import com.gctn.mcptest.client.PhysicalInputReset;
import net.minecraft.client.KeyboardHandler;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class KeyboardHandlerMixin implements PhysicalInputReset {
    @Shadow private long debugCrashKeyTime;
    @Shadow private boolean handledDebugKey;

    @Override
    public void mcptest$resetPhysicalInput() {
        // 原版通过松开事件取消 F3+C 的崩溃倒计时，锁定后不会再收到这个事件。
        debugCrashKeyTime = -1L;
        handledDebugKey = false;
    }

    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void mcptest$filterPhysicalKey(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        if (!ClientBridge.inputLocked(window)) return;
        int unlock = GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SHIFT;
        if (action == GLFW.GLFW_PRESS && key == GLFW.GLFW_KEY_F8 && (modifiers & unlock) == unlock) {
            ClientBridge.emergencyUnlock();
        }
        ci.cancel();
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void mcptest$filterPhysicalText(CallbackInfo ci) {
        if (ClientBridge.inputLocked()) ci.cancel();
    }
}
