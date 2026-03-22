<p align="center">
  <h1 align="center">⚡ BetaSprint</h1>
  <p align="center">
    A classic Bukkit plugin that gives players a configurable forward sprint boost with a stamina system.
  </p>
</p>

---

## Overview

BetaSprint adds a sprint-boost mechanic to your Minecraft server. Players gain a burst of forward speed — limited by a stamina bar that drains while sprinting and regenerates while resting.

Two activation modes are supported:

| Mode | How it works |
|------|-------------|
| **Item** | Sprint activates while holding a specific item (default: feather, ID `288`) |
| **Key** | Double-sneak within 2 seconds to toggle sprint on; sneak once more to turn it off |

---

## Features

- 🏃 Configurable sprint speed multiplier
- 🔋 Stamina drain & regeneration (per-second rates)
- 🔑 Two trigger modes — held item or double-sneak key toggle
- 🛡️ Optional `betasprint.use` permission gate
- 🚫 Optionally block sprinting while airborne or in water
- ⏱️ Cooldown delay between sprint activations
- 💬 Periodic stamina chat messages with configurable color codes
- 🎮 `/sprint on|off` command for players to self-toggle

---

## Quick Start

### Building

> **Requires:** Java 8+ &nbsp;·&nbsp; Bukkit library in `libs/`

```bash
bash build_betasprint.sh
```

The script compiles, auto-increments the version, and outputs a jar to `builds/BetaSprint_vX.Y.jar`.  
If no code changes are detected, the existing build is kept as-is.

### Installing

1. Copy the built jar from `builds/` into your server's `plugins/` folder.
2. Start (or restart) the server.
3. Edit `plugins/BetaSprint/config.yml` to taste.
4. Restart or reload to apply changes.

---

## Command & Permission

| Command | Description |
|---------|-------------|
| `/sprint on` | Enable sprint boost for yourself |
| `/sprint off` | Disable sprint boost for yourself |

| Permission | Default | Description |
|------------|---------|-------------|
| `betasprint.use` | `true` | Required only when `trigger.require-permission` is enabled |

---

## Configuration

Generated on first run at `plugins/BetaSprint/config.yml`:

```yaml
options:
  speed: 0.6                      # Sprint velocity multiplier
  energy-lost-per-second: 2.0     # Stamina drained per second while sprinting
  energy-gained-per-second: 1.0   # Stamina recovered per second while resting
  requires-command-enabled: false  # (Currently unused)

trigger:
  mode: item                      # "item" or "key" (also accepts "button")
  item-id: 288                    # Item ID required for item mode (288 = feather)
  require-permission: false       # Gate behind betasprint.use permission
  block-in-air: true              # Prevent sprinting while airborne
  block-in-water: true            # Prevent sprinting while in water
  activation-delay-ticks: 5       # Minimum ticks between sprint activations

messages:
  interval: 5                     # Show stamina message every N ticks
  energy-lost-color: "f"          # Minecraft color code for drain messages
  energy-gained-color: "f"        # Minecraft color code for regen messages
```

### Trigger Modes

**Item mode** — Sprint activates only while the player is holding the item matching `trigger.item-id`.

**Key mode** — Uses vanilla sneak toggling (no Spoutcraft needed):
1. Sneak twice within 2 seconds → sprint **on**
2. Sneak once → sprint **off**

---

## Project Structure

```
├── BetaSprint/                 # Plugin source code
│   ├── plugin.yml              # Bukkit plugin descriptor
│   ├── META-INF/               # Jar manifest
│   └── com/patschgo/betasprint/
│       ├── BetaSprintPlugin.java       # Main plugin class & config loader
│       └── BetaSprintPlayerListener.java  # Movement, stamina & trigger logic
├── libs/                       # Compile dependency (CraftBukkit jar)
├── builds/                     # Output artifacts
│   └── archive/                # Archived builds
├── build_betasprint.sh         # Compile, version & package script
└── cleanup_workspace.sh        # Archive temp build/decompile folders
```

---

## Compatibility

- **Target:** Legacy Bukkit / CraftBukkit servers (uses `org.bukkit.util.config.Configuration`)
- **Java:** Compiled with `--release 8`
- **Build dependency:** `libs/craftbukkit-1060 bukkit.jar`

---

## Author

**patschgo**
