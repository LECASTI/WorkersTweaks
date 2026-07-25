# WorkersTweaks Mod - Roadmap & TODO

This document tracks upcoming Quality of Life (QoL) features and proposed enhancements for WorkersTweaks.

## HIGH PRIORITY: Server Compatibility
- [ ] **Server Testing**: Verify all features work correctly in multiplayer. If BTA server code blocks reacharound block placement (e.g. anti-cheat, server-side validation), auto-detect connection type and disable reacharound gracefully when connected to a remote server (`mc.isSingleplayer()` or `mc.getNetHandler()` check).

## HIGH PRIORITY: Custom Hitplane Reacharound Engine & Native Easy Bridge Overhaul
- [ ] **Programmatically Kill BTA Native Easy Bridge Outline**: Inject via Mixin to suppress/cancel BTA's native `drawTileSelectionBox` outline rendering regardless of `EASY_BRIDGE_OUTLINE` setting.
- [x] **Disable Native BTA Easy Bridge**: Block and force `mc.canBridge = false` to prevent BTA native bridge precedence.
- [x] **3D Vector Overlap Hitplane Engine**:
  - 16x8 relative pixels (1x0.5 blocks) flat 2D quads facing camera across all 6 cardinal direction junctions.
  - Candidate blending for diagonal viewing angles (e.g. 2° overlap tolerance).
- [x] **Selection Box Outline Preview & Native Block Placement**:
  - Render target block selection outline box at target position in-plane when hovering over any hitpanel.
  - Call native `placeItemStackOnTile` and `swingItem()` when right-clicking hitpanels.
  - Push selection box outline down 1 layer below (`parentY - 1`) when hovering over top face at pitch ≥ 85°.
- [x] **Dynamic Brigadier Commands**: Full `/wt debug`, `/wt pitch`, `/wt overlap`, `/wt radius`, `/wt reacharound`, `/wt size`, `/wt reset`, and `/helpwt` commands with color formatting and parameter queries.

## HIGH PRIORITY: Reacharound QoL
- [x] **Reacharound Toggle Keybind**: Configurable keybind (`key.workerstweaks.toggle_reacharound`) that toggles `optionReacharound`. Configurable from Controls options page AND inline inside HUD Editor!
- [x] **BTA Config Toggle**: `optionReacharound` registered in BTA's General → Gameplay settings page.
- [x] **Persist All Settings**: `WTConfig` saves/loads `workerstweaks_options.txt` on game start and after every command mutation.
- [x] **Native HUD Component**: `HudComponentReacharound` registered natively in BTA's HUD Layout Editor:
  - Text horizontally centered within its HUD bounding box.
  - Inline Keybinding component option directly in the HUD Editor popup.
  - Inline `Monochrome Text` option (`TextFormatting.WHITE`).
  - Inline `Hide When Off` option (`optionHideOff`) & `/wt hideoff` command.
  - Inline `Hide Indicator` option (`optionHideAll`) & `/wt hide` command.
  - Dimmed gray (`TextFormatting.GRAY`) HUD Editor preview when hidden by options.
- [x] **BTA TextFormatting System Integration**: Discovered BTA 8.0's custom `TextFormatting` color palette mapping (Dye-color indexed). Replaced all raw section codes with `TextFormatting.PURPLE`, `TextFormatting.WHITE`, `TextFormatting.BLUE`, `TextFormatting.GREEN`, `TextFormatting.RED`.
- [x] **Panel Size Command** (`/wt size`): Configurable hitpanel reach extent (0.05–1.0 blocks, default 0.5). Persistent.

## OPTIONAL / LOW PRIORITY
- [ ] **Custom Hitpanel Size Option**: Allow configuring hitpanel size (e.g. 16x8, 16x12, 16x16) dynamically via command/config.
- [ ] **Overlap Simplification**: Toggleable feature to select and draw only the single closest panel when facing 3D corner overlap junctions with multiple candidate panels.

## 1. Advanced Control Configuration Panel
- [ ] **Combo Hotkey Support**: Allow binding combination keys (e.g. `Ctrl + Shift + Key`, `Alt + Key`).
- [ ] **Conflict Detection**: Color-code conflicting hotkeys in the keybinding menu.
- [ ] **Search Bar**: Add a live search/filter bar to locate specific keybindings rapidly.
- [ ] **Keyboard Layout Detection & Visualizer**: Interactive keyboard overlay detecting layout form factors (100%, TKL, 70%, 60%) to visually display bound keys.

## 2. Inventory & Dragging QoL
- [ ] **Smart Item Dropping**: Holding `Ctrl + Q` while dragging/hovering the mouse cursor over inventory slots drops all matching item stacks.
- [ ] **Quick Container Transfer**: Advanced hover-click rules for quick-moving item categories to containers.

## 3. Other Modern QoL Features
- [x] **Mod Icon**: Custom human-designed wrench icon (`icon.png`) shipped with the mod.
- [ ] **Auto-Refill**: Automatically replace broken tools/depleted hotbar stacks from inventory.

