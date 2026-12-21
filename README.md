# Break Reminder — Minecraft 1.12.2 (Forge)

A screen-time nudger. Every N minutes of play (default 20) it slams a full-screen
"TAKE A BREAK" overlay for a few seconds, with wooden door close, door open and a
creeper-style explosion cue so the break is impossible to miss. Time spent in pause or
inventory screens does not count towards the timer.

## Requirements

* Minecraft 1.12.2, Forge, client side only
* **MixinBooter** (Celeritas already requires it)

## Config

`config/breakreminder.cfg`, or Mods → Break Reminder → Config. Changes apply immediately.

| Option | Default | Meaning |
|---|---|---|
| `enabled` | `true` | `false` = the timer never runs. |
| `intervalMinutes` | `20` | Minutes of play between reminders (1–240). |
| `durationSeconds` | `5` | How long the overlay stays up (1–60). |
| `playSounds` | `true` | Door close → door open → explosion cue with the overlay. |

## How it works

`BreakReminderHandler` accumulates play time on the client tick (only while a world is loaded
and no menu is open). On expiry it shows the overlay for `durationSeconds` and queues the three
sounds 1.2s apart. The overlay is painted by `GuiIngameOverlayMixin`, injected at the tail of
`GuiIngame.renderGameOverlay` so it covers the whole HUD.

## Building

```
./gradlew build
```

The jar is `build/libs/breakreminder-1.0.0.jar`. Releases are built by GitHub Actions on `v*` tags.

## License

CC0-1.0.
