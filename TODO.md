# WorkersTweaks Mod - Roadmap & TODO

This document tracks upcoming Quality of Life (QoL) features and proposed enhancements for WorkersTweaks.

## HIGH PRIORITY: Custom Hitplane Reacharound Engine & Native Easy Bridge Overhaul
- [ ] **Disable Native BTA Easy Bridge**: Block and hide BTA's native Easy Bridge toggle and outline settings to prevent precedence/interfering logic.
- [ ] **Custom Face Perpendicular Hitplanes**:
  - Add 4 perpendicular planes for every block face oriented towards the player camera.
  - Dimensions: 16 relative pixels wide (1 block) x 4 relative pixels tall (0.25 block).
- [ ] **Downward Bridging Hitzone**:
  - If the block face faces upwards, add an additional 2 relative pixels tall (0.125 block) click zone for forward-downward bridging (places 1 layer below).
- [ ] **Visual Hitplane & Outline Rendering**:
  - Render reacharound 16x4px clickzone with semi-transparent cyan fill (0.7 opacity).
  - Render downward 16x2px clickzone with semi-transparent magenta/yellow fill (0.7 opacity).
  - Dynamically calculate and render precise selection outline box at target placement position.
- [ ] **Continuous Placement Triggering**: Keep placing blocks continuously while right-click mouse button is held down.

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
