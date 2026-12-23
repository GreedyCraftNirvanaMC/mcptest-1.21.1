package com.gctn.mcptest.mixin;

import com.gctn.mcptest.client.ClientBridge;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    // 失焦暂停发生在渲染阶段。只覆盖这一次选项读取，手动暂停和窗口焦点仍由原版管理。
    @ModifyExpressionValue(method = "render", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/Options;pauseOnLostFocus:Z"))
    private boolean mcptest$pauseOnLostFocus(boolean vanilla) {
        return ClientBridge.pauseOnLostFocus(vanilla);
    }

    // 仅对请求截图的这一帧替换 GUI 坐标。鼠标回调和操作系统指针都保持原样。
    @ModifyArgs(method = "render", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/neoforged/neoforge/client/ClientHooks;drawScreen(Lnet/minecraft/client/gui/screens/Screen;Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private void mcptest$hoverForScreenshot(Args args) {
        ClientBridge.Hover hover = ClientBridge.screenshotHover(args.get(0));
        if (hover != null) {
            args.set(2, hover.x());
            args.set(3, hover.y());
        }
    }
}
