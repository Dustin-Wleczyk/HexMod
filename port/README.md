# Hex Casting for Minecraft 26.3

This is an **unofficial NeoForge port** of Hex Casting, the Minecraft mod about drawing patterns to cast spells. Credit for the original mod belongs to its authors and contributors. Please do not open pull requests in this port. To support Hex Casting, contribute a translation, or propose a change to the original mod, visit the [upstream Hex Casting repository](https://github.com/FallingColors/HexMod) and follow its contribution guidelines.

## Installation and dependencies

Use **Minecraft 26.3**, **NeoForge 26.3.0.98**, and **Java 25**. Install the same Hex Casting JAR on the client and server. Put the player distribution of **Kotlin for Forge 6.4.0** in each profile’s `mods` folder alongside Hex Casting. [Kotlin for Forge download](https://www.curseforge.com/minecraft/mc-mods/kotlin-for-forge/files/9123340)

The full addon pack uses **Modonomicon 2.23.1** for its in-game book. The base mod also has optional integrations with JEI 31.17.0.93 and Pehkui Rebuilt 3.8.7+26.3. Each addon declares its own additional requirements. [Modonomicon download](https://modrinth.com/mod/modonomicon/version/hcqQTQbI) · [Unofficial addon ports](https://github.com/Dustin-Wleczyk/Hexmod-addons)

Curios `17.0.2+26.3` is available for a separately tested Minecraft 26.3 profile with NeoForge 26.3.0.98. [Curios 17.0.2](https://modrinth.com/mod/curios/version/bSnCUKKF)

For a dedicated server, run the matching NeoForge installer in a fresh profile, add the JARs, review Minecraft’s EULA, and start the server using the generated launch script. Use the ordinary mod JAR for gameplay. Test and contract-consumer JARs belong in development profiles.

## Build from source

Use a **JDK 25** and put **Python 3** on your path as `python3` for guide generation. The Gradle wrapper downloads the build tools. The NeoForge build resolves the Modonomicon compile dependency from this checkout’s local Maven directory.

On a fresh checkout, place the JAR and POM for `com.klikli_dev:modonomicon-26.3-neoforge:2.23.1` under `.local-maven/com/klikli_dev/modonomicon-26.3-neoforge/2.23.1/`, using their Maven filenames. The internal HexPort build-input kit contains both files under the same paths in its `maven/` directory. On macOS or Linux, run `shasum -a 256 -c build-inputs.sha256` from the build root to check the files against the [build-input checksums](build-inputs.sha256). [Modonomicon Maven setup](https://klikli-dev.github.io/modonomicon/docs/getting-started/maven-dependencies)

Run the wrapper from the repository root.

```sh
./gradlew jar
```

On Windows, use `gradlew.bat jar`. The build writes the installable JAR to `build.nosync/libs/hexcasting-1.0.0.jar`. Run `./gradlew test` for the base test suite.

The port packages the [original Hex Casting MIT notice](Neoforge/src/main/resources/META-INF/hexcasting/LICENSE.txt) in the gameplay JAR.
