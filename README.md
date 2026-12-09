# ChatBlocker

A client-side Fabric mod for Minecraft that hides chat messages containing words you choose to block. Filtering happens only on your own client: other players still see every message, and the server never needs the mod installed.

It is useful on servers with a lot of trade spam, advertisements, or other repeated lines you do not want in your chat window, without leaving the server or asking staff to install anything.

## What it filters

- **Chat messages from other players** that contain one of your keywords. Matching is a plain substring check and ignores case, so `buy gold` also matches `BUY GOLD NOW`. A keyword hides the whole line, not only the matching word.
- **Server-side system messages**, such as announcements and plugin broadcast messages, when they contain a keyword. Action bar text above the hotbar is not filtered.
- **Your own messages are never hidden.** On offline-mode servers, where chat lines carry no sender information, the mod remembers the text you just sent and treats an identical echo received within 10 seconds as your own message. A different player sending exactly the same text in that window may also get through; set `exemptOwnEcho` to `false` if you prefer strict filtering.

## Requirements

- Minecraft 26.2, Fabric Loader 0.19.3 or newer, Java 25
- [Fabric API](https://modrinth.com/mod/fabric-api) (required)
- [YetAnotherConfigLib](https://modrinth.com/mod/yacl) (required)
- [ModMenu](https://modrinth.com/mod/modmenu) (optional, adds the config button)

## Commands

| Command | Effect |
|---|---|
| `/chatblocker add <keyword>` | Add a keyword; the config file is written immediately |
| `/chatblocker remove <keyword>` | Remove a keyword (case-insensitive) |
| `/chatblocker list` | List the current keywords |
| `/chatblocker reload` | Read the config file again |

## Configuration

Keywords can also be edited from the ModMenu config screen. The file is `.minecraft/config/chatblocker.json`:

```json
{
  "enabled": true,
  "exemptOwnEcho": true,
  "keywords": ["example", "badword"]
}
```

If the file is missing or cannot be parsed, the mod keeps the settings it already has in memory and writes a warning to the log instead of crashing.

## Building

The GitHub Actions workflow in `.github/workflows/build.yml` builds and tests the mod on every push. A local build with JDK 25 produces `build/libs/chatblocker-<version>.jar`:

```sh
./gradlew build
```

## License

MIT, see [LICENSE](LICENSE).
