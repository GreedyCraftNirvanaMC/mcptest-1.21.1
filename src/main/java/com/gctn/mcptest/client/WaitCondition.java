package com.gctn.mcptest.client;

import com.google.gson.JsonObject;

/** 每个客户端刻只检查必要的状态，避免反复序列化整个界面和物品数据。 */
record WaitCondition(String condition, String screenClass, int ticks, int timeoutTicks, long startGameTime) {
    static String properties() {
        return """
                {
                  "condition": {"type":"string","enum":["playable","screen_open","screen_closed","world_ticks"]},
                  "screenClass": {"type":"string","minLength":1,"maxLength":512,"description":"Exact class from minecraft_screen, only for screen_open."},
                  "ticks": {"type":"integer","minimum":1,"maximum":200,"default":1,"description":"Required gameTime advance, only for world_ticks."},
                  "timeoutTicks": {"type":"integer","minimum":1,"maximum":400,"default":200,"description":"Deadline in client ticks, including paused ticks."}
                }
                """;
    }

    static WaitCondition parse(JsonObject args, Long gameTime) {
        // ToolCatalog 已校验类型、范围和必填字段，这里只处理字段之间的约束及世界状态。
        String condition = args.get("condition").getAsString();
        String screenClass = args.has("screenClass") ? args.get("screenClass").getAsString() : null;
        if (screenClass != null && (!condition.equals("screen_open") || screenClass.isBlank())) {
            throw new IllegalArgumentException("screenClass must be nonblank and is only valid for screen_open.");
        }
        if (args.has("ticks") && !condition.equals("world_ticks")) {
            throw new IllegalArgumentException("ticks is only valid for world_ticks.");
        }
        if (condition.equals("world_ticks") && gameTime == null) {
            throw new IllegalStateException("Join a world before waiting for world_ticks.");
        }
        int ticks = args.has("ticks") ? args.get("ticks").getAsInt() : 1;
        int timeoutTicks = args.has("timeoutTicks") ? args.get("timeoutTicks").getAsInt() : 200;
        return new WaitCondition(condition, screenClass, ticks, timeoutTicks, gameTime == null ? 0 : gameTime);
    }

    boolean allowsWorldEntry() {
        // 只有世界时间需要在同一个世界中比较，其他条件可以从标题界面开始等待。
        return !condition.equals("world_ticks");
    }

    boolean matches(boolean playable, String openScreenClass, boolean overlayActive, boolean paused, Long gameTime) {
        return switch (condition) {
            case "playable" -> playable;
            case "screen_open" -> !overlayActive && openScreenClass != null
                    && (screenClass == null || screenClass.equals(openScreenClass));
            case "screen_closed" -> !overlayActive && openScreenClass == null;
            case "world_ticks" -> !paused && gameTime != null && gameTime - startGameTime >= ticks;
            default -> throw new IllegalArgumentException("Unknown wait condition: " + condition);
        };
    }
}
