# TownyPublicFlags

An unofficial add-on for Towny that adds menus for town permissions.


## Commands

`/t set perm resident`, `/t set perm nation`, `/t set perm ally` and `/t set perm outsider` open a menu. As in Towny, `friend` is the same as `resident`, and `town` is the same as `nation`. Longer commands, such as `/t set perm nation itemuse off`, work as Towny normally handles them.

## Menus

- `build`, `destroy`, `switch` and `itemuse` on or off.
- Switch Blocks: containers, hoppers, doors, trapdoors and more.
- Advanced: single blocks for each of the four actions.

The Switch Blocks and Advanced settings apply to town land without its own owner, plot group or changed permissions. Players who can set town permissions are not limited by the resident settings.

## Permissions

`townypublicflags.use` (default: everyone). The player also needs `towny.command.town.set.perm`.

## Requirements

Paper 1.21.11+, Java 21 and Towny 0.103.2.0 or newer.

## Build

    mvn clean package
