# ChatBlocker

A client-side Fabric mod for Minecraft that hides chat messages containing words you choose to block. Filtering happens only on your own client: other players still see every message, and the server never needs the mod installed.

It is useful on servers with a lot of trade spam, advertisements, or other repeated lines you do not want in your chat window, without leaving the server or asking staff to install anything.

## What it filters

- **Chat messages from other players** that contain one of your keywords. Matching is a plain substring check and ignores case, so `buy gold` also matches `BUY GOLD NOW`. A keyword hides the whole line, not only the matching word.
- **Server-side system messages**, such as announcements and plugin broadcast messages, when they contain a keyword. Action bar text above the hotbar is not filtered.
- **Your own messages are never hidden.** On an online-mode server the sender UUID is compared with your own, so another player repeating your sentence is still filtered. On an offline-mode server chat lines carry no sender information, so the mod remembers what you just sent and treats the matching echo as your own message for 10 seconds. Texts of three characters or fewer must match the end of the line; longer texts may match anywhere. Set `exemptOwnEcho` to `false` if you prefer strict filtering.
- Commands that echo into chat (`/say`, `/me`, `/msg`, `/tell`, `/w`, `/r`) are recorded as well, so your own command output is not hidden from you.

## Requirements

- Minecraft 26.3, Fabric Loader 0.20.1 or newer, Java 25
- [Fabric API](https://modrinth.com/mod/fabric-api) 0.165.0+26.3 or newer (required)
- [YetAnotherConfigLib](https://modrinth.com/mod/yacl) 3.9.7+26.3 or newer (required)
- [ModMenu](https://modrinth.com/mod/modmenu) 21.0.0 or newer (optional, adds the config button)

## Commands

| Command | Effect |
|---|---|
| `/chatblocker add <keyword>` | Add a keyword; the config file is written immediately |
| `/chatblocker remove <keyword>` | Remove a keyword (case-insensitive) |
| `/chatblocker list` | List the current keywords and whether filtering is enabled |
| `/chatblocker reload` | Read the config file again |

Running `/chatblocker` on its own prints the usage line.

## Configuration

Keywords can also be edited from the ModMenu config screen. The file is `.minecraft/config/chatblocker.json`:

```json
{
  "enabled": true,
  "exemptOwnEcho": true,
  "keywords": ["example", "badword"]
}
```

Saving writes a temporary file next to the config and then replaces it, so an interrupted save cannot truncate the existing file. A keyword longer than 256 characters is ignored, and a missing or unparsable file leaves the settings already in memory untouched.

## Building

The GitHub Actions workflow in `.github/workflows/build.yml` builds and tests the mod on every push and pull request. A local build with JDK 25 produces `build/libs/chatblocker-<version>.jar`:

```sh
./gradlew build
```

## License

MIT, see [LICENSE](LICENSE).
