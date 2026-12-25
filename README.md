# IBE-A-Editor

https://img.shields.io/badge/License-MIT-%2300CED1?style=flat-square&labelColor=9F9F9F

https://img.shields.io/badge/Minecraft-1.12.2_%2F_1.20.1_%2F_1.21.1_%2F_26.2_%2F_26.3-%238A2BE2?style=flat-square&labelColor=9F9F9F


[简体中文](zh_cn_README.md) | [Русский](ru_ru_README.md)

**IBE-A-Editor** is a community-maintained fork of the original [IBE Editor](https://www.curseforge.com/minecraft/mc-mods/ibe-editor).

- Original Author: skyecodes
- Project: IBE-A-Editor
- License: MIT

This project respects the original contributions of skyecodes and continues development, maintenance, and improvements in accordance with the MIT License.

<img width="2560" height="1380" alt="a6f343b129560b9a953f05e0c00ab148" src="https://github.com/user-attachments/assets/90f9f349-9bbf-4cee-b4f1-862b95d785ef" />


Since the original project is no longer maintained, this fork aims to provide compatibility with additional Minecraft versions and improve existing functionality.

## Supported Versions

This fork adds support for the following versions that were not available in the original project:

- Minecraft 26.3 NeoForge
- Minecraft 26.2 NeoForge
- Minecraft 1.21.1 NeoForge
- Minecraft 1.12.2 Forge

The original Minecraft 1.20.1 NeoForge version has also received functional improvements.

## Changes and Additions

Only differences from the original IBE Editor are listed below. Features not mentioned here remain unchanged from the original version.

### 1. Entry Display and Sidebar

- Redesigned the display of Buffs, Attributes, and other editable entries.
- Replaced the original single-column layout with a two-column layout.
- Added a sidebar for viewing and distinguishing entries from different sources.
- The left column displays vanilla Minecraft Attributes, Buffs, and other entries.
- The right column displays Attributes, Buffs, and other entries provided by other mods.

This allows users to browse entries registered by other mods instead of being limited to vanilla Minecraft content.

### 2. Curios Compatibility

- Added compatibility with accessory slots.
- This compatibility is optional.
- This feature is not available for Minecraft 1.12.2.

### 3. Item Tooltip Display

- Improved the display of item descriptions.
- Item Tooltips are now displayed directly.
- No more guessing what an item's actual description is supposed to be.

### 4. Save-Related Fixes

- Fixed several issues related to data saving.

### 5. Food Buff Editing

- Added support for editing food-related Buff effects.
- Food Buff effects can now be edited directly.

## Important Notes

### 1. Conflict with the Original Mod

IBE-A-Editor conflicts with the original IBE Editor.

**Do not install the original IBE Editor and IBE-A-Editor at the same time.**

Remove the original IBE Editor before using this fork.

### 2. Whitelist Configuration

The whitelist must be configured after entering the game for the first time.

Without proper whitelist configuration, the editing keybind will not be registered, preventing other players from using the editing functionality.

### 3. Feature Compatibility

Some features may depend on the continued maintenance of this fork.

For example, the food Buff editing functionality will no longer work if this fork is removed.

## Usage Recommendations

**We recommend keeping IBE-A-Editor installed as a permanent mod in your modpack rather than letting players decide whether to install it themselves.**

If you do not want regular players to use the editing functionality, simply restrict access through the whitelist.

- Add players who need editing permissions to the whitelist.
- Players who do not need editing permissions do not need to be added.
- Players not on the whitelist cannot open the editing interface. The client-side registration of editing interface buttons will be intercepted.

This allows the modpack to retain its editing functionality while preventing unauthorized players from accessing the editor.

## Editor Design Philosophy

The CNPCplus-Fix team has always believed that **editing efficiency is more important than visual appearance when it comes to an editor.**

For an editor, performance, stability, and editing efficiency must never be sacrificed for aesthetics.

The core purpose of an editor is to help users complete their work more efficiently and reliably, not merely to look attractive.

## Credits and Licensing

This project is a fork of the original IBE Editor.

- Original Project: [IBE Editor](https://www.curseforge.com/minecraft/mc-mods/ibe-editor)
- Original Author: skyecodes
- Fork: IBE-A-Editor
- License: MIT

Special thanks to skyecodes for the original development and contributions. This project will continue to maintain and improve upon the original work while respecting its author and contributions.
