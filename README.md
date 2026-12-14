# Chess for Android — ReChess fork

> **This is a custom fork.** It is based on [Chess for Android](https://github.com/jcarolus/android-chess) by Jeroen Carolus. The original app is MIT-licensed; see [License.md](License.md). This fork adds offline bot opponents built from an archived collection of Chess.com bots. It is a personal, non-commercial project. It is not affiliated with, endorsed by, or sponsored by Chess.com.

A free, open-source chess app — no ads, just chess.

## Features

- Standard chess, Chess 960, Duck chess
- Play online on [Lichess](https://lichess.org) and [FICS](https://freechess.org)
- Lichess puzzles. Mate in two collection
- Cast the board to your Chromecast device
- ECO opening explorer
- Local game database with search
- Screen reader support via TalkBack
- Type or dictate moves in Play, Hotspot Board, Lichess games, and Lichess puzzles
- Manual board setup mode
- Supports the **Open Exchange Protocol (OEX)**, letting you plug in third-party chess engines
- **Offline bot opponents** (fork feature): 256 archived Chess.com bots, with their avatars, ratings and opening books

## Look and feel

The fork opens on a dark home screen in the style of Chess.com: a puzzle card, a bot card, three stat cards, a row of bot avatars, one green **Play** button and a bottom bar.

- **Play** opens **New Game**. Pick a time control, then **Start Game** against the selected bot. **Play a Friend** opens the WiFi board for a match over the local network. **Play in Person** starts a two-player game on one device.
- **Play Bots** opens the bot grid. Bots are grouped by archive group. Tap one to see its line, then press **Play** to start a game. Pick White or Black next to the clock.
- **Puzzles**, **Learn** and **Watch** open the puzzle collection, endgame practice and your saved games.
- **More** opens online play on Lichess, saved games, studies, the WiFi board, the board settings and the accessibility settings.

The tile start screen is no longer used on phones. It remains only as the Android TV entry point.

The play screen is dark too: a ReChess header with Back and Menu, the bot's own line in a speech bubble above the board, and a red and dark green board with the file and rank labels inside the squares. The analysis, puzzle and database screens keep their original look for now.

## Dictating moves

Enable text move entry in Accessibility preferences. Tap the move field, then
tap the keyboard microphone and say the starting square followed by the
destination square, such as “e two e four”.

If the keyboard mishears a file letter, say its NATO spelling-alphabet word.
For example, say “Echo two Echo four” in English or “Echo twee Echo vier” in
Dutch to enter `e2 e4`. Use the number words for your keyboard’s dictation
language.

| File | A | B | C | D | E | F | G | H |
|---|---|---|---|---|---|---|---|---|
| Say | Alfa | Bravo | Charlie | Delta | Echo | Foxtrot | Golf | Hotel |

## Offline bot opponents

This fork bundles 256 archived bot profiles, so you can play them without a network connection.

- Open **Game settings** or **New game**, then **Choose opponent**. Pick a bot or go back to the generic computer.
- The bot shows its avatar, name and rating on its side of the board.
- In Standard games the bot follows its own opening book before the engine searches.
- The rating sets the search depth or time, plus a chance to play a random legal move. Weak bots blunder often; strong bots search longer.

The archive holds the bots' settings, not the Chess.com engine. Strength and style are approximations, not copies. The opening books come from the archive and hold the first 8 half-moves.

Rebuild the bundled data from the archive with:

```sh
python3 scripts/prepare-bot-archive.py
```

## Credits and rights

- **App**: Chess for Android, Copyright (c) Jeroen Carolus, MIT license. Upstream: [jcarolus/android-chess](https://github.com/jcarolus/android-chess).
- **Bot data**: [chess-bot-archive](https://github.com/customlol/chess-bot-archive) by customlol, MIT license. That project collected the bot profiles, avatars, dialogue and opening books.
- **Bot names, characters, avatars and dialogue**: property of Chess.com, LLC. This fork uses them in a non-commercial fan project, without permission. Chess.com does not sponsor or endorse this fork.
- **Opening books**: taken from Chess.com's published engine files through the archive repository.
- **Trademarks**: "Chess.com", the bot names and the related artwork belong to their owners. Some bots are parodies of real people, and those names belong to those people.

`License.md` covers the app code under the MIT license. It does not grant any rights to the third-party bot data, names, images or dialogue.

## Developer website

[https://jwtc.nl(https://jwtc.nl)

## Demo

[https://youtu.be/oFvqyaLGvq0](https://youtu.be/oFvqyaLGvq0)


## Install

The store links below install the original app, without the bot opponents. Test builds of this fork are on the [Releases](https://github.com/Bizzerowasnotavailable/ReChess/releases) page.

| Store | Link |
|---|---|
| F-Droid | [https://f-droid.org/packages/jwtc.android.chess/](https://f-droid.org/packages/jwtc.android.chess/) |

### Release builds

A release build is signed with the key named in `keystore.properties` in the repository root:

```properties
storeFile=rechess-release.jks
storePassword=...
keyAlias=rechess
keyPassword=...
```

Both files stay out of version control. Without `keystore.properties`, the release build falls back to the debug key.

```sh
./gradlew assembleFossRelease
```

The APK lands in `app/build/outputs/apk/foss/release/`.


## Roadmap

- Address open items in the [feature request list](../../issues)
- Improve translation coverage and consistency
- Better screen reader interaction
- **Contributions welcome** — feel free to open a PR or issue


## Support

If you enjoy the app, consider buying me a coffee!

[https://paypal.me/jcaroluschess](https://paypal.me/jcaroluschess)


## Linting and formatting

Run from the repository root:

```sh
./scripts/lint.sh
./scripts/format.sh
```

`lint.sh` checks without editing sources and runs every check even if another fails:

- Android Lint defaults for FOSS and Play Store debug variants (errors fail; warnings are reported).
- Java formatting using google-java-format's AOSP style: four-space block indentation and opening braces on the same line.
- Checkstyle's `NeedBraces` rule for Java `if`, `else`, `for`, `while`, and `do` bodies, including single statements.
- Rust formatting using rustfmt defaults, plus default Clippy rules for the entire workspace including test targets. Clippy warnings are not promoted to errors.

All Java sources under `app/src`, including FICS, flavors, and tests, are checked.
Formatting and brace violations fail the command. Android reports are in
`app/build/reports/`; brace reports are in `build/reports/checkstyle/`.

`format.sh` rewrites Java and Rust formatting. It does not insert missing Java
braces; fix those reported by `checkJavaBraces` manually. Existing violations
are reported without a baseline or exclusions.

Use the same JDK and Android SDK required to build the app, plus Rust with
`rustup component add rustfmt clippy`. Initial runs need network access to
download Gradle tooling. Both scripts support `CARGO=/path/to/cargo`.

## License

MIT — see [License.md](License.md) for details.
