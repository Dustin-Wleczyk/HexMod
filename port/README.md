# Hex Casting for Minecraft 26.3

This is an **unofficial NeoForge port** of Hex Casting, the Minecraft mod about drawing patterns to cast spells. Credit for the original mod belongs to its authors and contributors. Please do not open pull requests in this port. To support Hex Casting, contribute a translation, or propose a change to the original mod, visit the [upstream Hex Casting repository](https://github.com/FallingColors/HexMod) and follow its contribution guidelines.

## Installation and dependencies

Use **Minecraft 26.3**, **NeoForge 26.3.0.98**, and **Java 25**. Install the same Hex Casting JAR on the client and server. Put the player distribution of **Kotlin for Forge 6.4.0** in each profile’s `mods` folder alongside Hex Casting. [Kotlin for Forge download](https://www.curseforge.com/minecraft/mc-mods/kotlin-for-forge/files/9123340)

The full addon pack uses **Modonomicon 2.23.1** for its in-game book. The base mod also has optional integrations with JEI 31.17.0.93 and Pehkui Rebuilt 3.8.7+26.3. Each addon declares its own additional requirements. [Modonomicon download](https://modrinth.com/mod/modonomicon/version/hcqQTQbI) · [Unofficial addon ports](https://github.com/Dustin-Wleczyk/Hexmod-addons)

Curios `17.0.2+26.3` is available for a separately tested Minecraft 26.3 profile with NeoForge 26.3.0.98. [Curios 17.0.2](https://modrinth.com/mod/curios/version/bSnCUKKF)

For a dedicated server, run the matching NeoForge installer in a fresh profile, add the JARs, review Minecraft’s EULA, and start the server using the generated launch script. Use the ordinary mod JAR for gameplay. Test and contract-consumer JARs belong in development profiles.

## Build from source

Use a **JDK 25** and put **Python 3** on your path as `python3` for guide generation. The Gradle wrapper downloads the build tools. The NeoForge build resolves the Modonomicon compile dependency from this checkout’s local Maven directory.

For the base or the complete addon set, make fresh sibling checkouts of the
desired port revisions. Use their release commits when reproducing a pack.
The source directory should contain `HexMod/port` and the selected addon
repositories, with the directory names matching the fork names. Include the
producer repositories required by the consumers' dependency and provider locks.

From the parent of the source directory, run this with Python 3.10+, curl, and
JDK 25. Use fresh paths to verify the build without existing caches.

```sh
export GRADLE_USER_HOME="$PWD/build-state/gradle"
python3 sources/HexMod/port/tools/bootstrap_addons.py \
    --sources sources --maven build-state/maven --output build-state/release --runtime
```

The script obtains pinned public inputs, runs each repository's wrapper in
dependency order, and verifies SHA-256 against the consumer locks before
building each consumer. It constructs local Maven descriptors for the source
exports and the two jar-only platform inputs. The output includes each
wrapper's log, the installable JARs and their checksums. Use `--runtime` for
the complete pack's five publisher dependencies.

To rebuild Hex Casting after preparing the inputs, run
`./gradlew :jar test -PhexLocalMaven=/absolute/path/to/build-state/maven`
from `HexMod/port`. The installable base JAR is
`build.nosync/libs/hexcasting-1.0.0.jar`.

The port packages the [original Hex Casting MIT notice](Neoforge/src/main/resources/META-INF/hexcasting/LICENSE.txt) in the gameplay JAR.

## Shared addon drawings

Hex Casting resolves shared ordinary drawings consistently across sessions. The
historical drawing still works for its legacy action when that action is present
and its preferred owner is absent.

| Historical drawing | Preferred action | Other drawable actions |
|---|---|---|
| `eeewdw` | HexGloop Conjure Tasty Treat | Hexical Conjure Gummy `eeewdww` |
| `aaqqadaqwqa` | Hexpose Enchantment Compatibility | Hexical Absorb Arm `aaqqadaqwqad` |
| `waaqqqqqe` | HexGloop Read Pendant | Lapisworks Read Necklace `waaqqqqqeww` |
| `wadeeeeeq` | HexGloop Write Pendant | Lapisworks Write Necklace `wadeeeeeqww`, ComplexHex Inverse Hyperbolic Cosine `wadeeeeeqw` |
| `qqqqqeqeeeee` | Hex Casting lenient block comparison | |
| `qwaeawqaqded` | Ephemera stack size | HexGloop Inventorty Item Type `qwaeawqaqdedw` |
| `wdwaw` | Hex Casting type inequality | HexTweaks Pebbles' Purification `wdwaww` |
| `qwawqwadadwewdwe` | Hex Casting strict block comparison | |

The alternate uses the action's existing starting direction. If an old mixed-pack
spell uses a shared drawing for an alternate action, update that spell to use the
alternate drawing. Hexpose retains precedence for `ddew` and `wawaw`.

## Per-world spell scrolls

When a saved world gains addons, Hex Casting assigns drawings to newly
registered per-world actions and retains previously learned drawings and
legacy aliases. Operators can issue the current set with
`/hexcasting perWorldPatterns giveAll [targets]`. The command reports any
unresolved action IDs before issuing scrolls.
