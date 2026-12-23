package com.gctn.mcptest.client;

/** 运行期控制只属于当前客户端，不随单次 MCP 会话结束，也不写入游戏选项。 */
final class ClientControls {
    private boolean backgroundMode;
    private Boolean pauseOverride;
    private boolean inputLocked;
    private boolean deferredRelease;

    ClientControls(boolean backgroundMode) {
        this.backgroundMode = backgroundMode;
    }

    boolean backgroundMode() {
        return backgroundMode;
    }

    void setBackgroundMode(boolean enabled) {
        backgroundMode = enabled;
        pauseOverride = null;
    }

    void setPauseOnLostFocus(boolean pause) {
        // 旧工具明确要求自动暂停时必须退出后台模式，否则两种承诺互相矛盾。
        if (pause) backgroundMode = false;
        pauseOverride = pause;
    }

    boolean pauseOnLostFocus(boolean vanilla) {
        return !backgroundMode && (pauseOverride == null ? vanilla : pauseOverride);
    }

    boolean canAttack(boolean grabbed, boolean agentAttack) {
        return grabbed || ((backgroundMode || inputLocked) && agentAttack);
    }

    boolean inputLocked() {
        return inputLocked;
    }

    void setInputLocked(boolean locked) {
        inputLocked = locked;
    }

    boolean canGrabMouse(boolean focused) {
        return focused && !inputLocked;
    }

    boolean deferMouseRelease(boolean focused) {
        // 失焦期间只更新原版的 mouseGrabbed。即使后台模式随后关闭，也要在回到前台时同步 GLFW。
        deferredRelease = !focused;
        return deferredRelease;
    }

    boolean takeDeferredRelease() {
        boolean release = deferredRelease;
        deferredRelease = false;
        return release;
    }
}
