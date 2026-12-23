# Changelog

## Unreleased

- Keep background GUI transitions from centering or capturing the desktop pointer. Check the Windows foreground window for `windowFocused` and expose raw `glfwFocused` separately.
- Add `minecraft_set_input_lock` and `inputLocked` status. Use `minecraft_release_inputs` or local Ctrl+Shift+F8 to stop an action and restore physical input.
- Keep Minecraft running across focus changes by default while the MCP listener is active. Configure `backgroundMode` or call `minecraft_set_background_mode` to opt out.
- Allow MCP mining and attack holds without capturing the mouse in background mode. Preserve manual pause screens and Minecraft's saved focus preference.
- Report window, overlay and input readiness, add bounded `minecraft_wait_until` observations, and support one-frame GUI hover coordinates in `minecraft_screenshot`.
- Return `BUSY` consistently for competing timed operations and release held input on loading overlays.
- Keep menu actions and condition waits active through the initial single-player world loading event.
- Add opt-in IPv4 LAN access through `bindAddress`, retaining localhost-only defaults and bearer authentication.
- Validate LAN peers and destination Host/Origin headers, and add `--host` to the Python diagnostic client.

## 1.0.0

- Add an authenticated, loopback-only MCP Streamable HTTP endpoint for the Minecraft 1.21.1 NeoForge client.
- Add client/world, item component and SNBT, block-state, entity, inventory, GUI, registry, and event inspection.
- Add native gameplay and menu controls, bounded key holds, cancellation, and input cleanup.
- Return screenshots as MCP PNG image content with structured operation results.
- Add permission-checked vanilla server NBT queries and an optional standard-library Python diagnostic client.
