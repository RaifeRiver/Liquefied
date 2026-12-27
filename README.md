# Chemistry Mod

![Demo image](docs/demo.png)

This is a Minecraft mod adding chemistry with reactions to the game. NOTE: This mod is highly work in progress, features may be limited and saves may be broken by updates, use with caution.

## Features
 - Compound and mixture system
 - Reactions between compounds
 - World interaction for temperatures

## Limitations
 - Missing definitions for most metal bond types, meaning reactions with metals will likely not work
 - Limited integration with Minecraft features
 - Not survival friendly, no recipes have been added yet
 - Carbon goes crazy for some reason
 - Everything is treated as a liquid

## Roadmap
 - Improved bond definitions so metal reactions work correctly
 - Subvoxel fluids, allow chemicals to spill out of containers and flow around the world
 - Distinguish between states of matter, subvoxel fluids will help as gasses will naturally behave differently to fluids
 - Uses for chemicals such as crafting items, also reacting chemicals with items

## Installation
The mod is not currently publicly available on Modrinth due to long review times. As a result, it must be downloaded and installed from GitHub releases found [here](https://github.com/RaifeRiver/Liquefied/releases). As installation varies between different launchers, you will have to find the correct guide for your preferred launcher. The mod page on Modrinth is [here](https://modrinth.com/mod/liquefied) for once it has been approved.

## Requirements
Requires Minecraft 1.21.1 with the NeoForge modloader. The server must have an active internet connection for making PubChem API requests to fetch compound data as needed.

## Why I made it
I made it because I enjoy chemistry and haven't been able to find any even semi-realistic Minecraft chemistry mods.