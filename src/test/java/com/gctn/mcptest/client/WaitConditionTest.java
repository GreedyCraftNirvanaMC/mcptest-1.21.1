package com.gctn.mcptest.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** 复用真实工具目录的参数校验，无需启动游戏或创建窗口。 */
public final class WaitConditionTest {
    private static final ToolCatalog CATALOG = new ToolCatalog();
    private static final String TOOL = "minecraft_wait_until";

    public static void run() {
        check(CATALOG.readOnly(TOOL), "wait_until is read-only");
        WaitCondition playable = parse("{\"condition\":\"playable\"}", null);
        check(playable.timeoutTicks() == 200 && playable.allowsWorldEntry(), "wait from title with default deadline");
        check(!playable.matches(false, null, false, false, null), "no screen alone does not imply gameplay");
        check(playable.matches(true, null, false, false, 10L), "ready after entering a world");

        WaitCondition open = parse("{\"condition\":\"screen_open\"}", null);
        check(!open.matches(false, null, false, false, null), "screen is missing");
        check(open.matches(false, "mod.Menu", false, true, null), "a pause screen can match");
        check(!open.matches(false, "mod.Menu", true, false, null), "a loading overlay covers the screen");
        WaitCondition menu = parse("{\"condition\":\"screen_open\",\"screenClass\":\"mod.Menu\"}", null);
        check(menu.matches(false, "mod.Menu", false, false, null), "exact screen class");
        check(!menu.matches(false, "other.Menu", false, false, null), "simple class name is insufficient");

        WaitCondition closed = parse("{\"condition\":\"screen_closed\",\"timeoutTicks\":1}", null);
        check(closed.timeoutTicks() == 1 && closed.matches(false, null, false, false, null), "no GUI or overlay");
        check(!closed.matches(false, null, true, false, null), "wait for overlay dismissal");
        check(!closed.matches(false, "mod.Menu", false, false, null), "screen still open");

        WaitCondition world = parse("{\"condition\":\"world_ticks\"}", 10L);
        check(!world.allowsWorldEntry(), "world time requires a stable level");
        check(!world.matches(false, null, false, false, null), "no world time while disconnected");
        check(!world.matches(false, null, false, false, 10L), "client ticks alone are insufficient");
        check(!world.matches(false, null, false, true, 11L), "paused world");
        check(world.matches(true, null, false, false, 11L), "default one world tick");
        WaitCondition longer = parse("{\"condition\":\"world_ticks\",\"ticks\":200,\"timeoutTicks\":400}", 3_000_000_000L);
        check(longer.timeoutTicks() == 400, "maximum deadline");
        check(!longer.matches(true, null, false, false, 3_000_000_199L), "not yet at target time");
        check(longer.matches(true, null, false, false, 3_000_000_200L), "exact tick boundary with long game time");
        check(longer.matches(true, null, false, false, 3_000_000_202L), "time jumped over target");

        try {
            parse("{\"condition\":\"world_ticks\"}", null);
            throw new AssertionError("world_ticks requires an existing world");
        } catch (IllegalStateException expected) {
            check(expected.getMessage().contains("world_ticks"), "missing-world diagnostic");
        }
        invalid("{}");
        invalid("{\"condition\":\"unknown\"}");
        invalid("{\"condition\":\"playable\",\"ticks\":1}");
        invalid("{\"condition\":\"screen_closed\",\"screenClass\":\"mod.Menu\"}");
        invalid("{\"condition\":\"screen_open\",\"screenClass\":\" \"}");
        invalid("{\"condition\":\"world_ticks\",\"ticks\":0}");
        invalid("{\"condition\":\"world_ticks\",\"ticks\":201}");
        invalid("{\"condition\":\"world_ticks\",\"ticks\":1.5}");
        invalid("{\"condition\":\"playable\",\"timeoutTicks\":0}");
        invalid("{\"condition\":\"playable\",\"timeoutTicks\":401}");
        invalid("{\"condition\":\"playable\",\"timeoutTicks\":\"10\"}");
        invalid("{\"condition\":\"playable\",\"extra\":1}");
    }

    private static WaitCondition parse(String json, Long gameTime) {
        JsonObject args = JsonParser.parseString(json).getAsJsonObject();
        CATALOG.validate(TOOL, args);
        return WaitCondition.parse(args, gameTime);
    }

    private static void invalid(String json) {
        try {
            parse(json, 0L);
            throw new AssertionError("Accepted invalid wait arguments " + json);
        } catch (IllegalArgumentException expected) {
            check(!expected.getMessage().isBlank(), "invalid request includes an explanation");
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
