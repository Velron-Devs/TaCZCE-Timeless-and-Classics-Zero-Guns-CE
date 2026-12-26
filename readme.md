<p align="center">
    <img width="420" src="docs/logo_ce.png" alt="Timeless &amp; Classics Guns: Zero CE">
</p>
<hr>
<p align="center">Timeless and Classics Guns Zero Community Edition</p>
<p align="center">
    <a href="https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero">
        <img src="http://cf.way2muchnoise.eu/full_timeless-and-classics-zero.svg" alt="CurseForge Download">
    </a>
    <img src="https://img.shields.io/badge/license-GNU GPL 3.0 | CC%20BY--NC--ND%204.0-green" alt="License">
    <br>
</p>
<p align="center">
    <a href="https://github.com/Velron-Devs/TaCZCE-Timeless-and-Classics-Zero-Guns-CE/issues">Report Bug</a>    ·
    <a href="https://github.com/Velron-Devs/TaCZCE-Timeless-and-Classics-Zero-Guns-CE/releases">View Release</a>    ·
    <a href="https://tacwiki.mcma.club/zh/">Wiki</a>
</p>

**Timeless & Classics Guns: Zero CE** is an unofficial fork of
[Timeless and Classics Guns: Zero](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero)
for NeoForge 1.21.1.

## TaCZ vs TaCZ CE

| | TaCZ (original) | TaCZ CE (this fork) |
|---|---|---|
| Loader and version | NeoForge 1.21.1 | NeoForge 1.21.1 |
| Player animations | playerAnimator | [Player Animation Library](https://www.curseforge.com/minecraft/mc-mods/player-animation-library) or [playerAnimator](https://www.curseforge.com/minecraft/mc-mods/playeranimator), both optional (existing gunpack animations still work; with both installed, Player Animation Library is used) |
| Recipe viewers | JEI, EMI | JEI, EMI and REI |
| Applied Energistics 2 / AE2 CE | No | ME versions of the three workbenches that craft from the network, and a wireless ammo box |
| Refined Storage 2 | No | Refined versions of the three workbenches, and a wireless ammo box |
| Curios | Not required | Required: ammo pouch slot and wireless ammo box slot |
| Sophisticated Backpacks / Storage | No | Gun Link Upgrade: reload from a backpack or a linked storage |
| Disabling guns | No per-gun switch | One switch per gun in `config/TACZ/gun-toggle.toml` |
| Config files | Spread around | All in `config/TACZ` |
| Data and assets | Mostly hand written | Generated with datagen |
| Extra dependencies | | Curios API and GeckoLib are required |
| Java package | `com.tacz` | `velrondevs.tacz` |

The last row matters for mod developers: addons compiled against the original `com.tacz` API do not work with CE
without being recompiled against the new package. Gunpacks are data and are not affected by the rename.

Some of these features are also available for the original mod through separate third-party addons; the table compares
only what each mod includes by itself.

## Notice

- If you have any bugs, you can visit [Issues](https://github.com/Velron-Devs/TaCZCE-Timeless-and-Classics-Zero-Guns-CE/issues) to
  submit issues.

## Authors

- Programmer: `286799714`, `TartaricAcid`, `F1zeiL`, `xjqsh`, `ClumsyAlien`
- Artist: `NekoCrane`, `Receke`, `Pos_2333`

## Credits

- Other players who have helped me in any ways, and you

## License

- Code: [GNU GPL 3.0](https://www.gnu.org/licenses/gpl-3.0.txt)
- Assets: [CC BY-NC-ND 4.0](https://creativecommons.org/licenses/by-nc-nd/4.0/)

## Maven

```groovy
repositories {
    maven {
        name = 'jitpack'
        url = 'https://jitpack.io'
        content { includeGroup 'com.github.Velron-Devs' }
    }
}

dependencies {
    // timeless & classics guns: zero CE
    implementation 'com.github.Velron-Devs:TaCZCE-Timeless-and-Classics-Zero-Guns-CE:<tag>'
}
```

Tags have the form `<mod version>-neoforge-<minecraft version>`, for example `1.0.0-neoforge-1.21.1`.
