# FoliaSpawnPoint

A small Folia plugin that sends players to a configured location the first time they join the server.

The project is based on the `FoliaHealthRegan` Gradle template and targets Java 21 with Paper/Folia API `1.21.8-R0.1-SNAPSHOT`.

## Build

```bash
./gradlew build
```

The plugin jar is created at:

```text
build/libs/FoliaSpawnPoint-1.0.0.jar
```

## Install

1. Put the jar into the server `plugins` directory.
2. Start or restart the Folia server.
3. Edit `plugins/FoliaSpawnPoint/config.yml`.

## Default Behavior

- Listens for `PlayerJoinEvent`.
- Checks a persistent per-player flag stored on the player.
- Teleports only players who have not been handled before.
- Uses the player's Folia entity scheduler before teleporting.
- Marks the player as handled after a successful teleport by default.

## Config

```yaml
spawn:
  world: world
  x: 0.5
  y: 64.0
  z: 0.5
  yaw: 0.0
  pitch: 0.0
teleport-delay-ticks: 5
mark-before-teleport: false
set-bed-spawn-location: false
debug: false
```
