# WorkersTweaks (BTA 8.0 / Babric Mod)

**WorkersTweaks** is a Quality of Life (QoL) Fabric/Babric mod designed for **Better Than Adventure! (BTA) 8.0**. It introduces a feature-rich, customizable **Reacharound Bridging Engine** alongside HUD customization and gameplay controls.

---

## 🌟 Key Features & Reacharound Behaviors

### 🧱 3D Vector Reacharound Engine
- **Crosshair Reacharound**: Place blocks seamlessly around edges, corners, and under existing structures without needing to look directly at a solid block face.
- **Directional Hitpanels**: Dynamic 3D hitpanels detect placement candidates across all cardinal block faces within a 4-block scan radius.
- **3D Angle Overlap Tolerance**: Smooth candidate selection at block corner junctions using a configurable overlap angle tolerance (default `2.0°`).

### ⬇️ Downward Straight-Look Bridging (Pitch >= 85°)
- When looking almost straight down (`pitch >= 85.0°`), reacharound automatically shifts the target block placement position down 1 layer (`parentY - 1`).
- Enables continuous downward and backward bridging while standing on top of edges or scaffolding.

### ⚡ Accelerated Right-Click Fast Bridging
- Reduces native right-click hold repeat delay from 4 ticks (200ms) down to 2 ticks (100ms) whenever a valid reacharound hitpanel is targeted.
- Allows smooth, rapid block placement while moving or sprinting.

---

## 🎮 Keybindings & HUD Customization

### ⌨️ Keybinding Toggle
- **Toggle Reacharound Keybind** (`key.workerstweaks.toggle_reacharound`): Dynamically toggle reacharound bridging on or off.
- Configurable from **Options → Controls** AND directly within BTA's native **HUD Layout Editor**.

### 🖥️ Native BTA HUD Component
Integrated into BTA 8.0's native HUD Editor with custom options:
- **Text Alignment**: Horizontally centered text layout.
- **Monochrome Text**: Toggle between color-formatted and white text.
- **Hide When Off**: Automatically hide indicator label when reacharound is toggled off (`/wt hideoff`).
- **Hide Indicator**: Completely hide the reacharound indicator (`/wt hide`).
- **Inline Keybind Button**: Configure the toggle keybinding directly inside the HUD Editor popup window.

---

## 💻 Commands (`/wt` & `/helpwt`)

Commands can be run in singleplayer or authorized multiplayer client contexts:

| Command | Parameter Options | Description | Default |
| :--- | :--- | :--- | :--- |
| `/wt reacharound` | — | Toggle reacharound state ON / OFF | Enabled |
| `/wt pitch` | `[0-90 \| reset]` | View or set downward pitch threshold angle (degrees) | `85.0°` |
| `/wt overlap` | `[0-90 \| reset]` | View or set face overlap angle tolerance (degrees) | `2.0°` |
| `/wt size` | `[0.05-1.0 \| reset]` | View or set hitpanel reach extent in blocks | `0.50` |
| `/wt radius` | `[1-8 \| reset]` | View or set block scan radius | `4` blocks |
| `/wt debug` | — | Toggle 3D bounding box preview rendering | Disabled |
| `/wt hide` | — | Toggle hiding indicator label completely | Disabled |
| `/wt hideoff` | — | Toggle hiding indicator label when reacharound is OFF | Disabled |
| `/wt togglemsg` | — | Toggle chat notifications on reacharound state changes | Enabled |
| `/wt reset` | — | Reset all WorkersTweaks configuration options to defaults | — |
| `/helpwt` | — | Display formatted color-coded command help menu | — |

---

## ⚙️ Configuration & Persistence

All configuration settings are saved automatically in `workerstweaks_options.txt` within your Minecraft directory upon mutation via commands, hotkeys, or settings menus.

---

## 🛠️ Build & Installation

### Requirements
- **Minecraft BTA 8.0**
- **Babric Loader**
- **HalpLibe 6.1+**

### Building from Source
```bash
./gradlew build
```
Output jar: `build/libs/workerstweaks-1.0.0.jar`
