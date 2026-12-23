package com.gctn.mcptest.client;

/** 只在渲染和输入判断时使用临时设置，避免游戏保存其他选项时把它们写进 options.txt。 */
final class BackgroundMode {
    private boolean enabled;
    private Boolean pauseOverride;

    BackgroundMode(boolean enabled) {
        this.enabled = enabled;
    }

    boolean enabled() {
        return enabled;
    }

    void setEnabled(boolean enabled) {
        this.enabled = enabled;
        pauseOverride = null;
    }

    void setPauseOnLostFocus(boolean pause) {
        // 旧工具明确要求自动暂停时必须退出后台模式，否则两种承诺互相矛盾。
        if (pause) enabled = false;
        pauseOverride = pause;
    }

    boolean pauseOnLostFocus(boolean vanilla) {
        return !enabled && (pauseOverride == null ? vanilla : pauseOverride);
    }

    boolean canAttack(boolean grabbed, boolean agentAttack) {
        return grabbed || (enabled && agentAttack);
    }
}
