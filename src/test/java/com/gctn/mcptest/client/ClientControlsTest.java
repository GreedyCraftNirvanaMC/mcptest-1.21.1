package com.gctn.mcptest.client;

import com.google.gson.JsonParser;

public final class ClientControlsTest {
    public static void run() {
        check(new WindowState(true, false, true).focused(), "visible foreground window");
        check(!new WindowState(true, false, false).focused(), "GLFW active while a different application is foreground");
        check(!new WindowState(true, true, true).focused(), "minimized window");
        check(!new WindowState(false, false, true).focused(), "GLFW focus loss");
        ClientControls mode = new ClientControls(true);
        check(!mode.pauseOnLostFocus(true) && !mode.pauseOnLostFocus(false), "suppress automatic focus pause");
        check(mode.canAttack(false, true), "bridge can sustain attack after closing an unfocused screen");
        check(!mode.canAttack(false, false), "physical input still requires mouse capture");
        check(mode.canAttack(true, false), "captured input unaffected");
        check(!mode.inputLocked() && mode.canGrabMouse(true), "foreground mouse works by default");
        check(!mode.canGrabMouse(false), "closing a background screen cannot capture the pointer");
        check(!mode.deferMouseRelease(true) && !mode.takeDeferredRelease(), "foreground release is immediate");
        check(mode.deferMouseRelease(false), "background screen defers native release");
        mode.setBackgroundMode(false);
        check(mode.takeDeferredRelease() && !mode.takeDeferredRelease(), "sync exactly once on refocus even after mode change");
        check(mode.pauseOnLostFocus(true) && !mode.pauseOnLostFocus(false), "follow the current vanilla preference");
        check(!mode.canAttack(false, true), "no capture bypass while disabled");
        check(!mode.canGrabMouse(false), "focus protection is independent of pause policy");
        mode.setPauseOnLostFocus(false);
        check(!mode.backgroundMode() && !mode.pauseOnLostFocus(true), "legacy pause opt-out is independent of attack");
        mode.setBackgroundMode(true);
        mode.setPauseOnLostFocus(true);
        check(!mode.backgroundMode() && mode.pauseOnLostFocus(false), "explicit pause request takes precedence");
        mode.setBackgroundMode(false);
        check(!mode.pauseOnLostFocus(false), "switching mode clears the temporary pause override");

        mode.setInputLocked(true);
        check(mode.inputLocked() && !mode.canGrabMouse(true) && !mode.canGrabMouse(false), "lock prevents capture");
        check(mode.deferMouseRelease(false), "locking in background cannot move the pointer");
        check(mode.canAttack(false, true) && !mode.canAttack(false, false), "only agent attacks bypass capture while locked");
        check(!mode.backgroundMode() && mode.pauseOnLostFocus(true), "input lock leaves pause policy intact");
        mode.setBackgroundMode(true);
        check(mode.inputLocked() && !mode.canGrabMouse(true), "changing background mode does not unlock");
        mode.setInputLocked(false);
        check(!mode.inputLocked() && mode.canGrabMouse(true) && !mode.canGrabMouse(false), "unlock restores focus rules");
        check(mode.takeDeferredRelease(), "unlock does not discard deferred release");
        mode.setBackgroundMode(false);
        check(!mode.canAttack(false, true), "unlock restores normal capture requirement");

        ToolCatalog catalog = new ToolCatalog();
        String lock = "minecraft_set_input_lock";
        check(!catalog.readOnly(lock) && catalog.needsController(lock), "lock changes are serialized with key holds");
        catalog.validate(lock, JsonParser.parseString("{\"enabled\":true}").getAsJsonObject());
        catalog.validate(lock, JsonParser.parseString("{\"enabled\":false}").getAsJsonObject());
        invalid(catalog, lock, "{}");
        invalid(catalog, lock, "{\"enabled\":\"false\"}");
        invalid(catalog, lock, "{\"enabled\":true,\"unknown\":42}");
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
