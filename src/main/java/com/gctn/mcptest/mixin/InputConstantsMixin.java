package com.gctn.mcptest.mixin;

import com.gctn.mcptest.client.ClientBridge;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InputConstants.class)
abstract class InputConstantsMixin {
    // 容器的 Shift 点击和 NeoForge 修饰键检查会直接轮询 GLFW，绕过键盘事件。
    @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
    private static void mcptest$filterPhysicalKeyState(long window, int key, CallbackInfoReturnable<Boolean> cir) {
        if (ClientBridge.inputLocked(window)) cir.setReturnValue(false);
    }
}
