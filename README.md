# Hex Casting for NeoForge 26.3

**Unofficial port for Minecraft 26.3, NeoForge 26.3.0.98 and Java 25.** All credit for the original project goes to its original owners, authors and credited contributors. [Original project](https://github.com/FallingColors/HexMod) · [Pinned source and original notices](https://github.com/FallingColors/HexMod/tree/7d5c1576c6bd1044bfe438ad8a8cc7e39529ccb4)

Please do not open pull requests here. Send proposed upstream changes to the original project under its contribution rules. Report problems specific to this port in this fork’s issue tracker when enabled.

## Build and install

From a local checkout of the neoforge-26.3 branch, use a Java 25 JDK and the wrapper in port/. The first build downloads ordinary Gradle and NeoForge dependencies.

Set HEXPORT_MAVEN to the absolute path of the extracted internal foundation kit’s maven/ directory, or place the exact files in port/.local-maven/. The build verifies their SHA-256 hashes against the [input lock](port/dependency-lock.json). The pinned Modonomicon JAR and POM are available from the publisher Maven repository. [Modonomicon Maven instructions](https://klikli-dev.github.io/modonomicon/docs/getting-started/maven-dependencies)

```sh
cd port
./gradlew "-PhexLocalMaven=${HEXPORT_MAVEN:?Set HEXPORT_MAVEN to the extracted maven directory}" :jar
```

In PowerShell, run `cd port` followed by `.\gradlew.bat "-PhexLocalMaven=$env:HEXPORT_MAVEN" :jar`. The gameplay mod JAR is under `port/build.nosync/libs/`. Install Kotlin for Forge 6.4.0. The full pack uses Modonomicon 2.23.1 for its guide. JEI and Pehkui Rebuilt have separate, version-specific test coverage. Python 3 generates the native guide resources.

### Optional equipment support

Curios `17.0.2+26.3` is available for a separately tested Minecraft 26.3 profile with NeoForge 26.3.0.98. [Curios 17.0.2](https://modrinth.com/mod/curios/version/bSnCUKKF)

The source checkout retains the original license files and credits. The gameplay JAR includes its project notice. [Port build notes](port/README.md) · [Build provenance](port/PORT-SOURCE.json)

## Original upstream documentation

# Hex Casting

[![Translation language count badge](https://weblate.hexxy.media/widget/hexcasting/language-badge.svg?threshold=0)](https://weblate.hexxy.media/engage/hexcasting/)
[![Translation percent badge](https://weblate.hexxy.media/widget/hexcasting/svg-badge.svg)](https://weblate.hexxy.media/engage/hexcasting/)
[![Powered by hexdoc badge](https://img.shields.io/endpoint?url=https://hexxy.media/api/v0/badge/hexdoc?label=1)](https://hexcasting.hexxy.media/)

[Curseforge](https://www.curseforge.com/minecraft/mc-mods/hexcasting) | [Modrinth](https://modrinth.com/mod/hex-casting)
| [Source](https://github.com/gamma-delta/HexMod)

A minecraft mod about casting Hexes, powerful and programmable magical effects, inspired by PSI.

On Forge, this mod requires:

- PAUCAL
- Patchouli
- Kotlin for Forge
- Caelus elytra api

On Fabric, it requires:

- PAUCAL
- Patchouli
- Fabric Language Kotlin
- Cardinal Components
- ClothConfig and ModMenu

[Read the documentation online here!](https://hexcasting.hexxy.media/)

[Discord link](https://discord.gg/4xxHGYteWk)

## The Branches

We are currently developing Hexcasting v0.11.x for 1.20.1, on the `main` branch.

The 0.10.x versions, for 1.19, are in long-term support. We probably won't be adding any new features, but we will try
to fix bugs. Those are on the `1.19` branch.

The 0.9.x versions, for 1.18.2, are in long-term support. We probably won't be adding any new features, but we will try
to fix bugs. Those are on the `1.18` branch.

The `gh-pages` branch is for the online Hex book.

Other branches are old detritus from potential features.

## For Developers

We publish artifacts on Maven at [https://maven.blamejared.com/at/petra-k/hexcasting/]. The modern coordinates are at:

> `hexcasting-[PLATFORM]-[MC VERSION]/[MOD VERSION]`

There are some other folders in the `hexcasting` folder from old CI configurations; ignore those, they're stale.

Please only use things in the `at.petrak.hexcasting.api` package. (We do try to keep the API fairly stable, but we don't
do a very good job.) If you find you need something not in there yell at me on Discord.

## Contributing

Contributions are welcome via pull requests on GitHub. Please [link your PR](https://docs.github.com/en/issues/tracking-your-work-with-issues/using-issues/linking-a-pull-request-to-an-issue) to any issues that it fixes. Note that if your PR makes many unrelated changes, we may ask you to split it up into several smaller PRs to make it simpler to review. Also, feel free to update the `[UNRELEASED]` section in [CHANGELOG.md](./CHANGELOG.md) to document the changes in your PR (in a human-readable and concise manner, not just copying the commit messages).

Translations are welcome. You can help translate Hex Casting into your language by [visiting our Weblate page](https://weblate.hexxy.media/engage/hexcasting/), or by opening a pull request to manually edit the localization files.
