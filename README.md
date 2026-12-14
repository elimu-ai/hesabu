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
- Hindi speech recognition. Android 12+ devices with an on-device Hindi model recognize speech
  offline. Otherwise the app uses the device's default recognizer, which it asks to work offline,
  but which may send audio to a server.

## Development 👩🏽‍💻

```
./gradlew clean build
```

## Credits

The robot, star, platform and background artwork come from
[Nya's Space Quest](https://github.com/elimu-ai/nyas-space-quest) (MIT License).

## License

See [LICENSE](LICENSE).
