# StarDredger

Dredge-inspired seafaring for Minecraft: build your own ship, find glowing fishing spots and survive the sea monsters that hunt you.

NeoForge 1.21.1 · requires [Create](https://modrinth.com/mod/create), [Sable](https://modrinth.com/mod/sable), [Create Aeronautics](https://modrinth.com/mod/create-aeronautics) and [Starcatcher](https://modrinth.com/mod/starcatcher).

## Build

Requires JDK 21.

```
./gradlew build        # jar in build/libs/
./gradlew runClient    # dev client
./gradlew runServer    # dev server
```

## Workflow

`main` only changes through pull requests. Work on a `feat/<name>` (or `fix/<name>`) branch, push it and open a PR into `main`.

## Release

1. Bump `mod_version` in `gradle.properties` and move the `Unreleased` notes in `CHANGELOG.md` under the new version.
2. Commit, then tag and push: `git tag v0.1.1 && git push origin v0.1.1`.
3. CI builds the jar and attaches it to a GitHub release.

Bugs go to [GitHub Issues](https://github.com/JuanPabloTacchi/StarDredger/issues).

## License

The Java source code for StarDredger is distributed under the license in [LICENSE](LICENSE).

All assets are distributed under All Rights Reserved.
