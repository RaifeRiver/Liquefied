# Liquified

![Demo image](docs/demo.png)

https://github.com/user-attachments/assets/1c86a52e-0579-4d72-ab6c-481c21093e66

This is a Minecraft mod adding subvoxel fluid simulation to the game. NOTE: This mod is highly work in progress, features may be limited and saves may be broken by updates, use with caution.

## Chemistry
This mod also contains chemistry, I plan on splitting this off into a separate mod that depends on this later though. As such, features from the chemistry part of the mod are listed separately from the fluid simulation features.

## Features
 - Subvoxel fluid system
 - Fluid flows around/into blocks with custom collision shapes such as stairs
 - Fluid applies drag to player based on collision volume

### Chemistry
 - Compound and mixture system
 - Reactions between compounds
 - World interaction for temperatures

## Limitations
 - No config options
 - Only one type of subvoxel currently (although adding more would be relatively easy)
 - High TPS impact, some of this may be unavoidable though as it deals with easily 10k+ fluid voxels

### Chemistry
 - Missing definitions for most metal bond types, meaning reactions with metals will likely not work
 - Limited integration with Minecraft features
 - Not survival friendly, no recipes have been added yet
 - Carbon goes crazy for some reason
 - Everything is treated as a liquid
 - Not integrated into subvoxel fluids yet

## Roadmap
 - Different types of fluid
 - More vanilla integration such as bucket support
 - More optimisation
 - If it becomes fast enough, replace vanilla flowing liquids with this for realism

### Chemistry
 - Improved bond definitions so metal reactions work correctly
 - Chemicals as subvoxel fluids
 - Distinguish between states of matter, subvoxel fluids will help as gasses will naturally behave differently to fluids
 - Uses for chemicals such as crafting items, also reacting chemicals with items

## Installation

The mod is not currently publicly available on Modrinth due to long review times. As a result, it must be downloaded and installed from GitHub releases found [here](https://github.com/RaifeRiver/Liquified/releases). As installation varies between different launchers, you will have to find the correct guide for your preferred launcher. The mod page on Modrinth is [here](https://modrinth.com/mod/liquified) for once it has been approved.

### Requirements
Requires Minecraft 1.21.1 with the NeoForge mod loader. The server must have an active internet connection for making PubChem API requests to fetch compound data as needed for the chemistry part.

## Why I made it
I made it because I enjoy chemistry and haven't been able to find any even semi-realistic Minecraft chemistry mods. As part of this I needed a good fluid library to allow for the chemicals to behave more like fluids than anything possible in vanilla Minecraft, also I think Minecraft's liquids are boring and need an upgrade.
