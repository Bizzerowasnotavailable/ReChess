# ReChess

A free, offline chess app for Android, made as a fan fork of
[Chess for Android](https://github.com/jcarolus/android-chess) by Jeroen Carolus.

ReChess plays the way the familiar online chess apps look: a dark home screen, one green
action button, and a red and green board. Everything runs on the phone. There is no account,
no network game and no chat.

> **This is a custom fork.** It is not affiliated with, endorsed by or sponsored by
> Chess.com. Bot names and artwork belong to Chess.com, LLC. See
> [Credits and rights](#credits-and-rights).

## Download

Get the latest signed APK from the [releases page](https://github.com/Bizzerowasnotavailable/ReChess/releases/latest).

The APK is signed with the ReChess key, so new builds install over the old one.
The app id is `com.bizzero.rechess`.

## Features

- **256 offline bot opponents** with avatars, ratings and opening books
- Play in person on one phone, or over the local WiFi board
- Standard chess, Chess 960 and Duck chess
- Mate in two puzzles and endgame practice
- Local game database, saved games and studies
- Opening explorer (ECO)
- Screen reader support, move dictation, e-ink theme
- Open Exchange Protocol support for third-party engines

## The screens

**Home** has a puzzle card, a bot card, three stat cards, a row of bot avatars and one
green **Play** button. The bottom bar opens Puzzles, Learn, Watch (saved games) and More.

**New Game** has a time control (1, 3, 5, 10, 15 or 30 minutes), then:

- **Start Game** against the selected bot
- **Play a Friend** over the local WiFi board
- **Play in Person** for two players on one phone
- **Play Bots** for the full bot grid

**Bots** shows the bot's own line in a speech bubble, its name and rating, and every bot
in the archive, grouped as the archive groups them. Pick a side, pick a clock, press Play.

The play screen is dark. It has a small header with Back and Menu, the bot bubble, and a
red and dark green board with the file and rank labels inside the squares.

## Bot strength

The archive holds the bots' settings, not the Chess.com engine. Strength is an
approximation:

- The rating sets the search depth or time, plus a chance to play a random legal move.
- Weak bots blunder often. Strong bots search longer.
- Bots with a published opening book follow it first.

Two bots do not follow their listed number:

- **Mittens** shows the joke rating of 1 but plays at the top setting: longest search, no
  random moves.
- **The Mechanical Turk** shows **?** instead of 2500.

## Install

1. Download the APK from the releases page.
2. Allow install from unknown sources when Android asks.
3. Open the file and install.

The app id changed from `jwtc.android.chess` to `com.bizzero.rechess`. Builds before
0.6.0 will stay installed as a separate app. Uninstall the old one after you move your
games if you do not want both.

## Build

You need JDK 21, an Android SDK with build tools 36 and NDK 29.0.14033849, and a Rust
toolchain for the native engine.

```sh
./gradlew :app:assembleFossRelease
```

Release signing reads `keystore.properties` from the repo root. Without that file the
build falls back to the debug key.

## Online play

Online play (Lichess and FICS) is removed in this fork. The Lichess game screen offered
**Analyse game** during a live game, which opened the engine. That made cheating easy, so
the whole online mode is gone. Every game is now offline.

## Credits and rights

- **App**: Chess for Android, Copyright (c) Jeroen Carolus, MIT license.
  Upstream: [jcarolus/android-chess](https://github.com/jcarolus/android-chess).
- **Bot data**: [chess-bot-archive](https://github.com/customlol/chess-bot-archive) by
  customlol, MIT license. That project collected the bot profiles, avatars, dialogue and
  opening books.
- **Bot names, characters, avatars and dialogue**: property of Chess.com, LLC. This fork
  uses them in a non-commercial fan project, without permission. Chess.com does not
  sponsor or endorse this fork.
- **Trademarks**: "Chess.com", the bot names and the related artwork belong to their
  owners. Some bots are parodies of real people, and those names belong to those people.

## License

The app code is MIT licensed. See [License.md](License.md).
