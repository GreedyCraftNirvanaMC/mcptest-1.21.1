package com.gctn.mcptest.client;

import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWNativeWin32;
import org.lwjgl.system.Platform;

/** 状态查询和鼠标控制必须使用同一套焦点判断。 */
record WindowState(boolean glfwFocused, boolean minimized, boolean foreground) {
    static WindowState read(long window) {
        boolean focused = GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
        boolean minimized = GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_ICONIFIED) == GLFW.GLFW_TRUE;
        return new WindowState(focused, minimized, focused && isForeground(window));
    }

    private static boolean isForeground(long window) {
        if (Platform.get() != Platform.WINDOWS) return true;
        // Windows 版 GLFW 查询的是本线程的活动窗口。切换应用时它仍可能指向游戏，
        // 必须额外核对系统前台 HWND；切换期间的空句柄也不能视为允许移动指针。
        HWND foreground = User32.INSTANCE.GetForegroundWindow();
        return foreground != null && Pointer.nativeValue(foreground.getPointer()) == GLFWNativeWin32.glfwGetWin32Window(window);
    }

    boolean focused() {
        return glfwFocused && !minimized && foreground;
    }
}
