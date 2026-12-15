# hesabu

Android app for assessing oral counting fluency in Hindi, built with Jetpack Compose.

## How it works 🤖

1. The robot friend (from [Nya's Space Quest](https://github.com/elimu-ai/nyas-space-quest)) asks the child to count, e.g. “एक से तीन तक गिनो।”
2. The child taps the microphone and counts aloud.
3. Each number recognized in order lights up a circle, and the robot moves on to the next one.
4. Reaching the target starts a celebration, and adds a star to the jar.

| Task | Unlocked |
|---|---|
| Count from 1 to 2 | from the start |
| Count from 1 to 3 | after mastering 1 to 2 |
| Count from 1 to 4 | after mastering 1 to 3 |

**Mastery** is 3 consecutive successes without help. A wrong or incomplete count empties the jar,
and the robot sounds out each number for the child to repeat. Tapping the robot does the same.
Successes after the robot's help are celebrated, but do not add a star.

## Device requirements 📱

- Android 10 (API 29) or newer
- A Hindi Text-to-Speech voice
- A microphone, and about 100 MB of free storage for the speech recognition model

## Speech recognition 🎤

The app uses [Vosk](https://alphacephei.com/vosk/) with the
[`vosk-model-small-hi-0.22`](https://alphacephei.com/vosk/models) Hindi model (Apache 2.0). It runs
on the device: the app has no internet permission, and the child's voice is not stored.
Recognition is restricted to the number words from one to ten.

## Development 👩🏽‍💻

```
./gradlew clean build
```

The first build downloads the speech recognition model (42 MB), which needs an internet connection.

## Credits

The robot, star, platform and background artwork come from
[Nya's Space Quest](https://github.com/elimu-ai/nyas-space-quest) (MIT License).

## License

See [LICENSE](LICENSE).
