# WorkersTweaks Mod - Roadmap & TODO

This document tracks completed features, Quality of Life (QoL) enhancements, and future plans for WorkersTweaks.

---

## COMPLETED: Custom Hitplane Reacharound Engine & Native Easy Bridge Overhaul

- [x] **Disable Native BTA Easy Bridge**: Overridden and forced `mc.canBridge = false` to enforce clean custom reacharound behavior without native conflict.
- [x] **3D Vector Overlap Hitplane Engine**:
  - 16x8 relative pixels (0.5 blocks default) flat quads facing camera across 6 cardinal direction block junctions.
  - Candidate blending with 3D vector overlap angle tolerance (default `2.0°`).
- [x] **Selection Box Outline Preview & Native Block Placement**:
  - Render target block selection outline box at target position in-plane when hovering over any hitpanel.
  - Native `placeItemStackOnTile` and `swingItem()` execution on right-click.
  - Downward pitch adjustment: when looking straight down (`pitch >= 85°`), top face reacharound target position is pushed down 1 layer (`parentY - 1`) for seamless downward bridging.
- [x] **Fast Bridging Tick Acceleration**:
  - Automatically reduces native right-click hold repeat delay from 4 ticks (200ms) down to 2 ticks (100ms) while reacharound target is active.
- [x] **Dynamic Brigadier Command Suite (`/wt`)**:
  - `/wt reacharound` — Toggle reacharound feature state on/off.
  - `/wt pitch [0-90|reset]` — View or set downward pitch threshold angle (default `85.0°`).
  - `/wt overlap [0-90|reset]` — View or set face overlap angle tolerance (default `2.0°`).
  - `/wt size [0.05-1.0|reset]` — View or set hitpanel reach extent size in blocks (default `0.50`).
  - `/wt radius [1-8|reset]` — View or set hitpanel scan radius in blocks (default `4`).
  - `/wt debug` — Toggle 3D bounding box debug preview rendering.
  - `/wt hide` — Toggle hiding HUD indicator label completely.
  - `/wt hideoff` — Toggle hiding HUD indicator label when reacharound is OFF.
  - `/wt togglemsg` — Toggle chat notifications when reacharound state changes.
  - `/wt reset` — Reset all configuration settings to default values.
  - `/helpwt` — Display formatted color-coded command menu.
- [x] **Reacharound QoL & Customization**:
  - **Keybind Toggle**: Registered `key.workerstweaks.toggle_reacharound` (unbound by default). Accessible in Controls menu and natively inside BTA's HUD Layout Editor popup.
  - **Options Page**: `optionReacharound` integrated directly into BTA's Gameplay settings page.
  - **Native HUD Component**: Integrated `HudComponentReacharound` into BTA's native HUD Layout Editor:
    - Text horizontally centered in HUD bounding box.
    - Inline keybinding configuration.
    - Monochrome text option (`TextFormatting.WHITE`).
    - Hide indicator when OFF / Hide indicator completely options.
    - Gray preview text (`TextFormatting.GRAY`) in HUD Editor when disabled.
  - **Persistence**: All settings saved & loaded automatically via `WTConfig` (`workerstweaks_options.txt`).
- [x] **BTA TextFormatting Color System**: Native integration with BTA 8.0's dye-color indexed `TextFormatting` palette.
- [x] **Mod Icon**: Human-designed wrench icon (`icon.png`) packaged in mod assets.

---

## FUTURE ROADMAP & UPCOMING FEATURES

### 1. Server Compatibility
- [ ] **Multiplayer Validation**: Verify reacharound behavior on remote multiplayer servers. Auto-detect connection state (`mc.isSingleplayer()`) to handle anti-cheat/server validation gracefully if needed.

### 2. Control & Interface Polish
- [ ] **Combo Hotkey Support**: Allow binding combination hotkeys (e.g. `Ctrl + Key`).
- [ ] **Conflict Detection**: Visual conflict warnings for keybindings in BTA controls menu.

### 3. Inventory & Gameplay QoL
- [ ] **Smart Item Dropping**: Holding `Ctrl + Q` drops matching item stacks from inventory slots.
- [ ] **Auto-Refill**: Automatically restock depleted hotbar item stacks or broken tools from inventory.
