package com.gctn.mcptest.client;

import com.google.gson.JsonParser;

public final class BackgroundModeTest {
    public static void run() {
        BackgroundMode mode = new BackgroundMode(true);
        check(!mode.pauseOnLostFocus(true) && !mode.pauseOnLostFocus(false), "suppress automatic focus pause");
        check(mode.canAttack(false, true), "bridge can sustain attack after closing an unfocused screen");
        check(!mode.canAttack(false, false), "physical input still requires mouse capture");
        check(mode.canAttack(true, false), "captured input unaffected");
        mode.setEnabled(false);
        check(mode.pauseOnLostFocus(true) && !mode.pauseOnLostFocus(false), "follow the current vanilla preference");
        check(!mode.canAttack(false, true), "no capture bypass while disabled");
        mode.setPauseOnLostFocus(false);
        check(!mode.enabled() && !mode.pauseOnLostFocus(true), "legacy pause opt-out is independent of attack");
        mode.setEnabled(true);
        mode.setPauseOnLostFocus(true);
        check(!mode.enabled() && mode.pauseOnLostFocus(false), "explicit pause request takes precedence");
        mode.setEnabled(false);
        check(!mode.pauseOnLostFocus(false), "switching mode clears the temporary pause override");

        ToolCatalog catalog = new ToolCatalog();
        String setting = "minecraft_set_background_mode";
        check(!catalog.readOnly(setting) && catalog.needsController(setting), "mode changes are serialized");
        check(catalog.needsController("minecraft_wait_until") && catalog.needsController("minecraft_wait_ticks")
                && catalog.needsController("minecraft_query_server_nbt"), "timed observations share controller");
        check(!catalog.needsController("minecraft_release_inputs") && !catalog.needsController("minecraft_screenshot")
                && !catalog.needsController("minecraft_status"), "stop and instant inspection available during holds");
        catalog.validate(setting, JsonParser.parseString("{\"enabled\":true}").getAsJsonObject());
        invalid(catalog, setting, "{}");
        invalid(catalog, setting, "{\"enabled\":1}");
        String screenshot = "minecraft_screenshot";
        catalog.validate(screenshot, JsonParser.parseString("{\"hoverX\":4,\"hoverY\":0}").getAsJsonObject());
        invalid(catalog, screenshot, "{\"hoverX\":1}");
        invalid(catalog, screenshot, "{\"hoverY\":1}");
        invalid(catalog, screenshot, "{\"hoverX\":-1,\"hoverY\":1}");
        invalid(catalog, screenshot, "{\"hoverX\":1,\"hoverY\":0.5}");
    }

    private static void invalid(ToolCatalog catalog, String name, String json) {
        try {
            catalog.validate(name, JsonParser.parseString(json).getAsJsonObject());
            throw new AssertionError("Accepted invalid arguments " + json);
        } catch (IllegalArgumentException expected) {
            check(!expected.getMessage().isBlank(), "missing argument diagnostic");
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
