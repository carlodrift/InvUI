![Logo](https://i.imgur.com/bFqCsuj.png)

[![Stars](https://img.shields.io/github/stars/NichtStudioCode/InvUI?color=ffa200)](https://github.com/NichtStudioCode/InvUI/stargazers)
![GitHub issues](https://img.shields.io/github/issues/NichtStudioCode/InvUI)
![License](https://img.shields.io/github/license/NichtStudioCode/InvUI)

# InvUI

An Inventory API for Minecraft Spigot servers.  
Supports all versions from 1.14.0 to 26.4.

Check out the [InvUI Documentation](https://docs.xenondevs.xyz/invui1/) to learn more.  
If you have any questions, feel free to ask them in [GitHub Discussions](https://github.com/carlodrift/InvUI/discussions).

## Why this fork exists

Upstream InvUI dropped multi-version support at **v2**: each v2 release targets only the latest Minecraft version, and its API is not backwards-compatible with v1 (which is now end-of-life at 1.49).

The result is a hard split at Minecraft 26: because the v2 API is incompatible with v1, your own GUI code written on top of InvUI can no longer be shared across your projects. Plugins targeting 26+ would use the v2 API, plugins targeting ≤1.21.11 would use the v1 API, so any shared menus, components, or framework code you build would have to be written and maintained twice.

**This fork keeps one API for every version.** It continues the v1 API and extends the same library up to the latest Minecraft (26.4), so your GUI code compiles and runs unchanged from **1.14.0 to 26+**.

## Features

* Different types of inventories (Chest, Anvil, Cartography Table, Dropper...)
* Different GUI types (Normal, Paged, Tab, Scroll)
* Nested GUIs (For example use a Scroll-GUI as a tab page)
* Easily customizable (Create your own GUI types and Items)
* VirtualInventory: Store real items inside GUIs, customize maximum stack size per slot, etc.
* Easy way to add localization using the ItemProvider system and the built-in ItemBuilder
* Adventure translations (`GlobalTranslator`) applied to item names, lore and window titles in each viewer's language
* Advanced ItemBuilder (Normal, Potion, Skull, Banner, Firework) with BaseComponent support
* Support for BaseComponents in inventory titles
* Uncloseable inventories
* GUI Animations
* GUI Builder

## Maven

```xml
<repository>
    <id>xenondevs</id>
    <url>https://repo.xenondevs.xyz/releases</url>
</repository>
```

```xml
<dependency>
    <groupId>xyz.xenondevs.invui</groupId>
    <artifactId>invui</artifactId>
    <version>VERSION</version>
    <type>pom</type>
</dependency>
```

Check out the [InvUI documentation](https://docs.xenondevs.xyz/invui1/) for more information.

## Examples

![1](https://i.imgur.com/uaqjHSS.gif)
![2](https://i.imgur.com/rvE7VK5.gif)
