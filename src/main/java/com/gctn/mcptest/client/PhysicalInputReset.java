package com.gctn.mcptest.client;

/** 锁定时丢弃物理设备残留状态，因为之后的松开事件也会被过滤。 */
public interface PhysicalInputReset {
    void mcptest$resetPhysicalInput();

    interface Mouse extends PhysicalInputReset {
        void mcptest$syncCursor(long window);
    }
}
