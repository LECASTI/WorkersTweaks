# WorkersTweaks Mod - Roadmap & TODO

This document tracks upcoming Quality of Life (QoL) features and proposed enhancements for WorkersTweaks.

## HIGH PRIORITY: Custom Hitplane Reacharound Engine & Native Easy Bridge Overhaul
- [ ] **Programmatically Kill BTA Native Easy Bridge Outline**: Inject via Mixin to suppress/cancel BTA's native `drawTileSelectionBox` outline rendering regardless of `EASY_BRIDGE_OUTLINE` setting.
- [x] **Disable Native BTA Easy Bridge**: Block and force `mc.canBridge = false` to prevent BTA native bridge precedence.
- [x] **3D Vector Overlap Hitplane Engine**:
  - 16x4 relative pixels (1x0.25 blocks) flat 2D quads facing camera across all 6 cardinal direction junctions.
  - Candidate blending for diagonal viewing angles (e.g. 40-45° pitch and 45° yaw).
- [x] **Selection Box Outline Preview**:
  - Render target block selection outline box at target position in-plane when hovering over any hitpanel.
  - Push selection box outline down 1 layer below (`parentY - 1`) when hovering over top face at pitch ≥ 85°.
- [x] **Dynamic Brigadier Commands**: Full `/wt debug`, `/wt pitch`, `/wt overlap`, `/wt radius`, `/wt reacharound`, and `/helpwt` commands with native Brigadier autocomplete.

## 1. Advanced Control Configuration Panel
- [ ] **Combo Hotkey Support**: Allow binding combination keys (e.g. `Ctrl + Shift + Key`, `Alt + Key`).
- [ ] **Conflict Detection**: Color-code conflicting hotkeys in the keybinding menu.
- [ ] **Search Bar**: Add a live search/filter bar to locate specific keybindings rapidly.
- [ ] **Keyboard Layout Detection & Visualizer**: Interactive keyboard overlay detecting layout form factors (100%, TKL, 70%, 60%) to visually display bound keys.

## 2. Inventory & Dragging QoL
- [ ] **Smart Item Dropping**: Holding `Ctrl + Q` while dragging/hovering the mouse cursor over inventory slots drops all matching item stacks.
- [ ] **Quick Container Transfer**: Advanced hover-click rules for quick-moving item categories to containers.

## 3. Other Modern QoL Features
- [ ] **Mod Icon Refinement**: Design a custom 16x16 pixel art icon for WorkersTweaks (replacing temporary crossed tools).
- [ ] **Item Tooltips & Durability**: Show exact numerical durability and item IDs on hover.
- [ ] **Auto-Refill**: Automatically replace broken tools/depleted hotbar stacks from inventory.
