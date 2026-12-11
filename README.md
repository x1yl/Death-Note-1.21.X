# Death Note Mod :skull:

A Fabric Minecraft mod for Minecraft 1.8 through 26.4 that adds a few new items to the game from the death note anime! Craft the deadly book and go on a killing spree! Made by 8percent and x1yl.

--> Download the latest version in the "Releases" tab. Put the jar file into your minecraft mods folder to get started!

## Items

- **Death Note**: Write an Player's name or Entity's name to kill them
- **Shinigami Apple**: Eating this will both curse you and bless you. Who knows?
- **Potato Chips**: Eating this light snack will give you a slight speed boost. Might help your writing speed in the Death Note.

## Demo

### [Modrinth Page](https://modrinth.com/mod/mc-death-note-mod)

### [Trailer](https://youtu.be/mRzcB2U3BUk)

### [Demo](https://youtu.be/WkHIZz7zfR4)

## Screenshot

![Screenshot](https://cloud-r3kt02ah6-hack-club-bot.vercel.app/02025-01-19_17.08.46.png)

## Compiling the mod yourself

This project uses [Stonecutter](https://stonecutter.kikugie.dev/) to build for Minecraft 1.8 through 26.4. Yarn mappings ended at 1.21.11 (Mojang stopped obfuscating the game from 26.1 on), and Loom's remapping plugin does not apply to the unobfuscated releases, while versions before 1.14.4 need Ornithe's tooling, so the project is split into three builds:

- The repository root builds 1.14.4 – 1.21.11 with `fabric-loom-remap` and Mojang mappings.
- [`modern/`](modern/) builds 26.1 – 26.4 with `fabric-loom` against the unobfuscated game jars. It has its own sources (the 26.x client render API differs) but shares the recipes in `src/main/recipes/`.
- [`legacy/`](legacy/) builds 1.8 – 1.14.3 with [Ornithe Gen2](https://ornithemc.net/) (Ploceus + Feather mappings + Ornithe Standard Libraries). It has its own sources in Feather names and shares the recipes in `src/main/recipes/`.

Together the three builds cover every Minecraft release from 1.8 to 26.4, except 1.16–1.16.1, which no Fabric API build accepts.

All version definitions (including which Minecraft releases each build targets) live in `stonecutter.properties.toml` — there is no per-version `gradle.properties` folder to maintain. The other matrices live in `modern/stonecutter.properties.toml` and `legacy/stonecutter.properties.toml`.

1. **Clone the Repository**  
   Clone the repository from GitHub:

   ```bash
   git clone https://github.com/ericafk0001/Death-Note-1.21.X.git
   ```

2. **Navigate to the Project Directory**  
   Move into the cloned repository's directory:

   ```bash
   cd Death-Note-1.21.X
   ```

3. **Ensure You Have Required Tools Installed**  
   Make sure you have the following installed:

   - [Java Development Kit (JDK) 25](https://adoptium.net/) — required to run Gradle and Stonecutter. Each build compiles with the Java version its Minecraft releases run on (provisioned automatically): 8 for the Ornithe build, 16–21 for the root build, 25 for 26.x.
   - [Gradle](https://gradle.org/install/) (optional, as the wrapper is included)

4. **Build the Mod**  
   Run the Gradle wrapper to build every supported Minecraft version:

   ```bash
   ./gradlew buildAll
   ```

   On Windows, use:

   ```cmd
   gradlew buildAll
   ```

   To build a single version instead, use `./gradlew :1.21.1:build` or `./gradlew :1.21.11:build`.

   For the 26.x releases, build inside `modern/`:

   ```bash
   cd modern
   ./gradlew buildAll
   ```

   For the Ornithe releases (1.8 – 1.14.3), build inside `legacy/`:

   ```bash
   cd legacy
   ./gradlew buildAll
   ```

   The jars are written to `versions/<version>/build/libs/` in the matching build (for example `versions/1.21.11/build/libs/deathnote-1.0.0+1.21.11.jar` and `modern/versions/26.3/build/libs/deathnote-1.0.0+26.3.jar`).

   Each jar declares the full range of Minecraft versions it supports in `fabric.mod.json`, so one build can cover several game releases:

   | Build node | Works on Minecraft |
   | --- | --- |
   | `1.21.11` | 1.21.11 |
   | `1.21.10` | 1.21.9 – 1.21.10 |
   | `1.21.6` | 1.21.6 – 1.21.8 |
   | `1.21.5` | 1.21.5 |
   | `1.21.2` | 1.21.2 – 1.21.4 |
   | `1.21.1` | 1.20.6 – 1.21.1 |
   | `1.20.5` | 1.20.5 |
   | `1.20.4` | 1.20.2 – 1.20.4 |
   | `1.20.1` | 1.20 – 1.20.1 |
   | `1.19.4` | 1.19.3 – 1.19.4 |
   | `1.19.2` | 1.19 – 1.19.2 |
   | `1.18.2` | 1.18 – 1.18.2 |
   | `1.17.1` | 1.17 – 1.17.1 |
   | `1.16.5` | 1.16.2 – 1.16.5 |
   | `1.15.2` | 1.15 – 1.15.2 |
   | `1.14.4` | 1.14.4 |

   | 26.x build node (`modern/`) | Works on Minecraft |
   | --- | --- |
   | `26.4` | 26.4 |
   | `26.3` | 26.3 |
   | `26.2` | 26.2 |
   | `26.1` | 26.1 – 26.1.2 |

   | Ornithe build node (`legacy/`) | Works on Minecraft |
   | --- | --- |
   | `1.14.3`, `1.14.2`, `1.14.1`, `1.14` | each exact version |
   | `1.13.2`, `1.13.1`, `1.13` | each exact version |
   | `1.12.2`, `1.12.1`, `1.12` | each exact version |
   | `1.11.2`, `1.11.1`, `1.11` | each exact version |
   | `1.10.2`, `1.10.1`, `1.10` | each exact version |
   | `1.9.4`, `1.9.3`, `1.9.2`, `1.9.1`, `1.9` | each exact version |
   | `1.8.9`, `1.8.8`, `1.8.7`, `1.8.6`, `1.8.3`, `1.8.2`, `1.8.1`, `1.8` | each exact version |

   The Ornithe build needs the [Ornithe loader](https://ornithemc.net/download) instead of upstream Fabric Loader (install via the Ornithe installer), plus Ornithe Standard Libraries at runtime. On Ornithe versions the items sit in the vanilla Misc creative tab and the book uses the vanilla screen.

   To add or split a version, edit the matching `stonecutter.properties.toml`: add a `[[versions]]` block with `minecraft_version` plus its `mc_compat` / `recipe_folder` / `recipe_format` / loader / Fabric API entries. The Minecraft version doubles as the node name.

   Recipe JSON changed shape in 1.21.2, so they live in two small trees: `src/main/recipes/modern` (1.21.2 and later) and `src/main/recipes/legacy` (older releases). Each node ships the matching set.

5. **Install the Mod**  
   Copy the `.jar` file matching your Minecraft version to your Minecraft `mods` folder:

   - Locate your `.minecraft` directory (typically in `%appdata%/.minecraft` on Windows or `~/.minecraft` on Linux/Mac).
   - Paste the `.jar` file into the `mods` folder.

6. **Run the Mod**  
   Launch Minecraft with Fabric Loader for any Minecraft version listed in the table above.

   - Ensure Fabric Loader is installed via [Fabric Installer](https://fabricmc.net/use).
   - Check that your mod appears in the `Mods` section of the Minecraft main menu.

7. **Optional: Run the Mod in Development Environment**  
   To test the mod directly in the development environment:

   ```bash
   ./gradlew :1.21.1:runClient
   ```

   Replace `1.21.1` with any build node from the tables above (for 26.x nodes run the same command inside `modern/`, for Ornithe nodes inside `legacy/`). This will start a Minecraft client with your mod preloaded for testing.

## How It Works

It uses the Fabric API and sends packets to the server to execute commands server side such as the killing mechanics. It uses fabric's item and food components to make the custom items/food.

## Features to Add

- Better Death Note functionality handling server side to handle random warnings
- More items from the Anime

## License

This project is licensed under Eric's Protective License - see the [LICENSE](LICENSE) file for details.

---

Thank you to .7410 (on discord) for helping!

