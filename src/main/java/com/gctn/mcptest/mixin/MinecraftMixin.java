package com.gctn.mcptest.mixin;

import com.gctn.mcptest.client.ClientBridge;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    // 在后台关闭界面时原版不会重新捕获鼠标。仅允许桥接器持有的攻击键通过此检查，
    // 让原版继续处理挖掘进度、触及距离、模组事件和停止挖掘，不改变实际鼠标状态。
    @ModifyExpressionValue(method = "handleKeybinds", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/MouseHandler;isMouseGrabbed()Z"))
    private boolean mcptest$allowAgentAttack(boolean grabbed) {
        return ClientBridge.allowAttack(grabbed);
    }
}
