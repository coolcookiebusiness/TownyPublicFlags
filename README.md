# Towny Public Flags

> **Proverbs 25:28 (KJV)**
>
> "He that hath no rule over his own spirit is like a city that is broken down, and without walls."

## About

TownyPublicFlags is an unofficial Towny add-on that turns town permissions into easy in-game menus.

Toggle the usual permissions with a click, or go further and decide who can use doors, open containers, pull levers, or interact with individual blocks. Keep your storage locked while your front door stays open.

## Features

- **Permission Menus:** Toggle `build`, `destroy`, `switch` and `itemuse` for residents, nation, allies and outsiders.
- **Switch Categories:** Control containers, shulker boxes, hoppers, doors, trapdoors, fence gates, buttons, levers, pressure plates, vehicles and more.
- **Single-Block Rules:** Set rules for individual blocks or items under any of the four actions.
- **Three States:** Set a category or block to Allowed, Denied, or Default.
- **Destroy Warning:** Asks for confirmation before turning destroy on.
- **Familiar Commands:** Uses the Towny commands your players already know.

## Commands

| Command | Opens the menu for |
|---|---|
| `/t set perm resident` | Residents |
| `/t set perm nation` | Nation members |
| `/t set perm ally` | Allies |
| `/t set perm outsider` | Outsiders |

`friend` works the same as `resident`, and `town` the same as `nation`. `/town` and `/towny:t` also work.

Longer commands, such as `/t set perm nation itemuse off`, behave as they normally do in Towny.

## Using the Menus

| Menu | What it does |
|---|---|
| Main | Turns the four town permissions on or off. |
| Switch Blocks | Cycles whole categories between Default, Allowed and Denied. |
| Advanced | Cycles single blocks or items. Click one in your own inventory to jump to it and change it. |

A single-block `switch` rule takes priority over its category.

## Where Rules Apply

Switch Blocks and Advanced rules apply to town land that has **no individual owner, plot group or changed plot permissions**.

- **Allowed** can grant access even when the town-wide permission is off.
- Jailed players and town outlaws do not receive that extra access.
- Trusted residents are treated as residents.
- Players who can set town permissions are not limited by the resident rules.

The four toggles in the main menu are normal Towny town permissions.

## Permissions

| Permission | Default |
|---|---|
| `townypublicflags.use` | Everyone |

Players also need `towny.command.town.set.perm` to open the menus.

## Installation

1. Install Towny on your Paper server.
2. Put the TownyPublicFlags jar in your `plugins` folder.
3. Restart the server.

## Compatibility

- Minecraft: 1.21.11 and higher
- Platform: Paper
- Requires: Towny 0.103.2.0 or newer
- Java: 21

## Disclaimer

This plugin is not made by or affiliated with the Towny team.

I have no idea if it works on 26.4. Since towny doesnt have 26.4 Its not included. But u can try.
