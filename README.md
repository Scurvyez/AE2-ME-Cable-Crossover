# AE2 ME Cable Crossover

[![CurseForge](https://img.shields.io/badge/CurseForge-Download-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/ae2-me-cable-crossover)
[![Ko-fi](https://img.shields.io/badge/Ko--fi-Support_Me-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/stevez)

**Three independent network paths. One block.**

AE2 ME Cable Crossover is an addon for Applied Energistics 2 that introduces compact, three-axis ME cable crossovers, allowing multiple network paths to intersect within a single block without merging their connections.

Designed for complex ME networks, compact infrastructure, and organized cable management, crossovers eliminate the need for unnecessary cable detours when routing intersecting networks.

## Features

### ME Cable Crossover

- Up to 3 independent network axes.
- Up to 8 channels per axis.
- Up to 24 channels of combined nominal capacity.

### ME Dense Cable Crossover

- Up to 3 independent network axes.
- Up to 32 channels per axis.
- Up to 96 channels of combined nominal capacity.

### Dynamic Visuals

- Connection-aware block geometry.
- Automatic color inheritance from connected ME cables.
- Independently colored connection faces.
- Custom textures inspired by Applied Energistics 2's visual style. (I dabble in actual artwork very little these days, I tried alright xD)

### Live Network Diagnostics

Right-click either crossover to inspect:

- Channel utilization for each axis.
- Network power and operational status.
- Individual face connections.
- Connected cable colors.
- Combined axis utilization.

### Performance-Conscious Design

Crossovers integrate directly with AE2's native grid system rather than manually transferring items, fluids, or energy between networks.

The implementation uses event-driven connection updates, cached collision shapes, and... ya know what... I did my best to keep it as performant as possible. There. lol

Crossovers also support connections downstream of ME P2P tunnels.

## Requirements

| Dependency | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.224 |
| Applied Energistics 2 | 19.2.17 |
| Java | 21 |

## Downloads

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/ae2-me-cable-crossover)
- [GitHub Releases](https://github.com/Scurvyez/AE2-ME-Cable-Crossover/releases/latest)

## Installation

Install Applied Energistics 2 and place the AE2 ME Cable Crossover JAR into your Minecraft `mods` directory.

For multiplayer, install the mod on both the client and server.

## Additional Information

Each crossover axis operates independently. Networks are not merged internally by the crossover, although they may still be connected elsewhere in your infrastructure.

Channel capacities assume AE2's default channel configuration. Crossovers do not bypass AE2's normal networking or P2P restrictions.

AE2 ME Cable Crossover is an independent addon and is not an official Applied Energistics 2 project.

## License

AE2 ME Cable Crossover is licensed under the GNU Lesser General Public License, version 3 or later (LGPL-3.0-or-later).

Copyright © 2026 Scurvyez.

See the [LICENSE](LICENSE) and [COPYING](COPYING) files for the full license terms.

## Acknowledgments

AE2 ME Cable Crossover is an independent addon for [Applied Energistics 2](https://github.com/AppliedEnergistics/Applied-Energistics-2).

Special thanks to the Applied Energistics 2 developers and contributors for their work on AE2 and its public API.

This project is not officially affiliated with Applied Energistics 2 or its development team. I simply made this mod because I was frustrated with some bespoke cable setup I wanted to achieve in my ATM10 solo world. lmao
