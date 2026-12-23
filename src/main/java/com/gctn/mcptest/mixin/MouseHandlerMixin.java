package com.gctn.mcptest.mixin;

import com.gctn.mcptest.client.ClientBridge;
import com.gctn.mcptest.client.PhysicalInputReset;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.MouseHandler;
import net.minecraft.util.SmoothDouble;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin implements PhysicalInputReset.Mouse {
    @Shadow private double xpos;
    @Shadow private double ypos;
    @Shadow private boolean isLeftPressed;
    @Shadow private boolean isMiddlePressed;
    @Shadow private boolean isRightPressed;
    @Shadow private int activeButton;
    @Shadow private int clickDepth;
    @Shadow private int fakeRightMouse;
    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;
    @Shadow private double accumulatedScrollX;
    @Shadow private double accumulatedScrollY;
    @Shadow @Final private SmoothDouble smoothTurnX;
    @Shadow @Final private SmoothDouble smoothTurnY;

    @Override
    public void mcptest$resetPhysicalInput() {
        isLeftPressed = isMiddlePressed = isRightPressed = false;
        activeButton = -1;
        clickDepth = fakeRightMouse = 0;
        accumulatedDX = accumulatedDY = accumulatedScrollX = accumulatedScrollY = 0;
        smoothTurnX.reset();
        smoothTurnY.reset();
    }

    @Override
    public void mcptest$syncCursor(long window) {
        // 锁定期间 onMove 不更新坐标。解锁后若原地点击，应命中当前指针下的控件。
        if (GLFW.glfwGetInputMode(window, GLFW.GLFW_CURSOR) != GLFW.GLFW_CURSOR_NORMAL) return;
        double[] x = new double[1];
        double[] y = new double[1];
        GLFW.glfwGetCursorPos(window, x, y);
        xpos = x[0];
        ypos = y[0];
    }

    // 拦截设备回调而非 Screen 或 KeyMapping，保留 MCP 的直接 GUI 操作和模拟按键。
    @Inject(method = {"onPress", "onMove", "onScroll", "onDrop"}, at = @At("HEAD"), cancellable = true)
    private void mcptest$filterPhysicalMouse(CallbackInfo ci) {
        if (ClientBridge.inputLocked()) ci.cancel();
    }

    @Inject(method = "grabMouse", at = @At("HEAD"), cancellable = true)
    private void mcptest$checkCapture(CallbackInfo ci) {
        if (!ClientBridge.canGrabMouse()) ci.cancel();
    }

    // 不能取消整个 releaseMouse，否则原版会一直认为鼠标被捕获。失焦时只跳过原生指针操作。
    @WrapWithCondition(method = "releaseMouse", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/platform/InputConstants;grabOrReleaseMouse(JIDD)V"))
    private boolean mcptest$releaseWhenFocused(long window, int mode, double x, double y) {
        return !ClientBridge.deferMouseRelease();
    }
}
