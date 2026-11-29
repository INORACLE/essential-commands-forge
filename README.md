# Essential Commands — Forge 1.20.1

A port of [Essential Commands](https://github.com/John-Paul-R/Essential-Commands) (originally a Fabric mod) to **Minecraft Forge 1.20.1**.

Essential Commands adds the handful of utility commands every server eventually needs — teleports, homes, warps, nicknames and a few moderation niceties — with every one of them gated behind a configurable permission level.

> This is an unofficial community port. It is not affiliated with or endorsed by the upstream author.

---

## Table of contents

- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Commands](#commands)
- [Permissions](#permissions)
- [Configuration](#configuration)
- [Building from source](#building-from-source)
- [Differences from the Fabric edition](#differences-from-the-fabric-edition)
- [Credits & license](#credits--license)

---

## Features

**Teleportation**
- `/tpa`, `/tpahere`, `/tpaccept`, `/tpdeny` — player-to-player teleport requests with a timeout and cooldown
- `/home`, `/sethome`, `/delhome`, `/listhomes` — named homes with a per-player or per-rank limit
- `/warp`, `/setwarp`, `/delwarp`, `/listwarps` — server-wide waypoints
- `/spawn`, `/setspawn` — world spawn, honoured on join and on respawn
- `/back` — return to your previous location, including across dimensions
- `/rtp` — random teleport, with per-world enablement and cooldowns
- `/top` — surface the player above the current column
- `/bed` — teleport to your bed or respawn anchor

**Player utilities**
- `/nickname`, `/realname`, `/clearnickname` — coloured, formatted nicknames shown in chat, the tab list and above the player's head
- `/fly`, `/flyspeed`, `/walkSpeed` — flight and movement speed
- `/invuln` — toggle damage immunity
- `/enderchest`, `/invsee`, `/craft`, `/stonecutter`, `/grindstone`, `/anvil` — remote container and workstation access
- `/near` — list players within a radius
- `/gametime`, `/day`, `/night`, `/suicide`, `/motd`, `/rules`

**Moderation**
- `/ec config reload`, `/ec info`
- AFK detection with an optional invulnerability window and an `[AFK]` name prefix
- Per-command permission levels, all editable without touching code

---

## Requirements

| Component | Version |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.x |
| Java | 17 |

No other mods are required. There is no Fabric API, Fabric Permissions API, PlayerAbilityLib or Placeholder API dependency — the port replaces all four with Forge-native implementations.

---

## Installation

1. Install **Minecraft Forge 47.x** for Minecraft 1.20.1.
2. Drop `essential_commands-forge-0.35.3.jar` into `mods/`.
3. Start the server once. `config/EssentialCommands.properties` is generated on first launch.

For a client that connects to a server running the mod, no client-side installation is needed — the mod is server-side only.

---

## Commands

Every command is available under `/essentialcommands` and `/ec`; the short forms below are aliases registered at root level.

### Teleportation

| Command | Description | Permission |
|---|---|---|
| `/tpa <player>` | Request to teleport to another player | `essentialcommands.tpa` |
| `/tpahere <player>` | Ask another player to teleport to you | `essentialcommands.tpahere` |
| `/tpaccept` | Accept the pending request | `essentialcommands.tpaccept` |
| `/tpdeny` | Decline the pending request | `essentialcommands.tpdeny` |
| `/home [name]` | Teleport to a home | `essentialcommands.home` |
| `/sethome [name]` | Create or move a home | `essentialcommands.home.set` |
| `/delhome <name>` | Delete a home | `essentialcommands.home.delete` |
| `/listhomes` | List your homes | `essentialcommands.home.list` |
| `/home tp <player> <name>` | Teleport to another player's home | `essentialcommands.home.tp.others` |
| `/warp <name>` | Teleport to a warp | `essentialcommands.warp` |
| `/setwarp <name>` | Create a warp | `essentialcommands.warp.set` |
| `/delwarp <name>` | Delete a warp | `essentialcommands.warp.delete` |
| `/listwarps` | List warps | `essentialcommands.warp.list` |
| `/spawn` | Teleport to world spawn | `essentialcommands.spawn` |
| `/setspawn` | Set world spawn | `essentialcommands.spawn.set` |
| `/back` | Return to your previous location | `essentialcommands.back` |
| `/rtp` | Random teleport | `essentialcommands.rtp` |
| `/top` | Teleport to the surface | `essentialcommands.top` |
| `/bed` | Teleport to your bed | `essentialcommands.bed` |

### Player

| Command | Description | Permission |
|---|---|---|
| `/nickname set <text>` | Set your nickname | `essentialcommands.nickname.set` |
| `/nickname set <player> <text>` | Set another player's nickname | `essentialcommands.nickname.set.others` |
| `/nickname clear` | Remove your nickname | `essentialcommands.nickname.clear` |
| `/realname <nickname>` | Resolve a nickname to a player | `essentialcommands.realname` |
| `/fly [true\|false]` | Toggle flight | `essentialcommands.fly` |
| `/flyspeed <speed>` | Set flight speed | `essentialcommands.fly.speed` |
| `/invuln [true\|false]` | Toggle damage immunity | `essentialcommands.invuln` |
| `/enderchest` | Open your ender chest | `essentialcommands.enderchest` |
| `/invsee <player>` | Inspect a player's inventory | `essentialcommands.invsee` |
| `/craft` | Open a crafting table | `essentialcommands.craft` |
| `/near [radius]` | List nearby players | `essentialcommands.near` |
| `/gametime` | Show world time | `essentialcommands.gametime` |
| `/motd` | Show the message of the day | `essentialcommands.motd` |

### Administration

| Command | Description | Permission |
|---|---|---|
| `/ec config reload` | Reload the config from disk | level 4 |
| `/ec info` | Show mod information | — |
| `/ec profile` | Show your profile | — |

---

## Permissions

The Fabric build used [fabric-permissions-api](https://github.com/lucko/fabric-permissions-api) so LuckPerms could supply values. Forge has no equivalent abstraction, so this port resolves every permission through the vanilla **permission level** of the command source.

Each command carries a default level, defined in `ECPerms`. Levels map to vanilla as usual:

| Level | Meaning |
|---|---|
| 0 | Everyone |
| 1 | Bypass spawn protection |
| 2 | Command blocks / operator-lite |
| 3 | Multiplayer management |
| 4 | Full server operator |

Operators therefore keep working out of the box. If you need per-player granularity beyond vanilla levels, run a permissions mod that overrides Forge command permission checks, or lower a command's default level in `ECPerms` and gate it elsewhere.

---

## Configuration

`config/EssentialCommands.properties` is generated on first run. Every key is documented inline. Notable options:

| Key | Default | Purpose |
|---|---|---|
| `language` | `zh_cn` | Language of all command output and feedback |
| `enable_afk` | `true` | Enable AFK detection |
| `auto_afk_ticks` | `6000` | Idle ticks before a player is marked AFK |
| `invuln_while_afk` | `true` | Make AFK players invulnerable |
| `nickname_prefix` | `~` (red) | Prefix rendered before nicknames |
| `check_for_updates` | `true` | Check the upstream version endpoint on start |
| `home_limit` | `3` | Default number of homes per player |
| `rtp_enabled_worlds` | `minecraft:overworld` | Dimensions where `/rtp` is allowed |

Reload without restarting:

```
/ec config reload
```

---

## Building from source

```bash
git clone https://github.com/INORACLE/essential-commands-forge.git
cd essential-commands-forge
./gradlew build
```

The jar lands in `build/libs/essential_commands-forge-0.35.3.jar`.

Requirements: JDK 17 and network access for the ForgeGradle dependency resolution on the first build.

To run a development server:

```bash
./gradlew runServer
```

---

## Differences from the Fabric edition

This port is a source-level port, not a wrapper. Behaviour is preserved; the loader-facing surface is not.

| Area | Fabric original | This port |
|---|---|---|
| Loader | Fabric Loader + Fabric API | Forge 47.x, no Fabric API |
| Permissions | fabric-permissions-api (LuckPerms) | Vanilla permission levels |
| Flight / invulnerability | PlayerAbilityLib ability sources | Direct `Abilities` and `setInvulnerable` |
| Text placeholders | Text Placeholder API (`eu.pb4`) | Built-in `${n}` / `%s` substitution |
| Events | Fabric event API | Local event bus driven by Forge events |
| Vanish integration | `melius-vanish` | Not integrated; `/near` shows all players |
| Mod metadata | `fabric.mod.json` | `META-INF/mods.toml` |
| Languages | 9 locale files | Simplified Chinese only |

Everything else — command behaviour, config format, data layout and message keys — is unchanged from 0.35.3. The locale set is reduced to `zh_cn`, completed to the full 101 keys.

---

## Credits & license

- Original mod: **John Paul R.** ([John-Paul-R/Essential-Commands](https://github.com/John-Paul-R/Essential-Commands)), MIT licensed.
- Forge port: community port, MIT licensed, following the upstream license.
- Chinese translation: based on the upstream `zh_cn` strings, extended with the 18 keys that were missing.

This project is distributed under the MIT license. See [LICENSE](LICENSE).
