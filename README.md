# Chat History (Babric / Minecraft b1.7.3)

A small client-side Babric mod for Minecraft beta 1.7.3 that adds chat/command history:

- **Up Arrow**: cycle to previous sent message/command
- **Down Arrow**: cycle forward, then restore your in-progress draft

## Setup / Build

This project uses the Babric + BIN mappings Gradle setup (based on the StationAPI example mod template).

```bash
./gradlew build
```

The built jar will be in `build/libs/`.

## Install

Drop the built jar into your Prism/Babric instance `mods` folder (the same instance running Fabric Loader + Babric for b1.7.3).

## Notes

- Client-side only.
- History is stored in memory for the current game session.
- Max history size is configurable via `config/chathistory.properties` (`maxHistory=200` by default, range 10-5000).
- Works for both chat messages and `/` commands (same chat screen in b1.7.3).
