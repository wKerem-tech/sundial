<img src="src/main/resources/assets/sundial/icon.png" width="96" align="right" alt="">

# Sundial

One small line that tells you the day, the time and how long until you can sleep.

![Screenshot](docs/screenshot.png)

## What it does

- Day number and time of day, next to the game's own clock.
- Counts down to bedtime, and at night to the morning.
- Knows that you can sleep earlier when it rains and at any time during a thunderstorm.
- Tells you once when it is bedtime, so night never surprises you.
- Shows a full moon: the night with the most slimes in swamps and the best armed monsters.

## Keys

| Key | What it does |
|---|---|
| not set | Show or hide the line |

Every key can be changed in Options > Controls.

## Settings

`config/sundial/settings.json`:

| Name | Default | Meaning |
|---|---|---|
| `corner` | `TOP_LEFT` | `TOP_LEFT`, `TOP_RIGHT`, `BOTTOM_LEFT` or `BOTTOM_RIGHT` |
| `needClock` | `false` | Only show the line while you carry a clock |
| `bedtimeMessage` | `true` | The message when you can go to sleep |

## Good to know

- Client side only, works on any server. It uses the time the server already sends for the sky.
- Hidden in the Nether and the End, where there is no day.
- The countdown is real time at normal speed; a lagging server takes longer.
- English and Turkish.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the jar from [Releases](https://github.com/wKerem-tech/sundial/releases) in your `mods` folder.

## Build

`./gradlew build` needs Java 25 for Gradle and Java 21 for the mod, and puts the jar in `build/libs`. `./gradlew runClientGameTest` starts the real game and plays through the mod; the same test runs on every push.

## License

[MIT](LICENSE). The code was written with [Claude Code](https://claude.com/claude-code).
