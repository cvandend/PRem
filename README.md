# PRem

PRem stands for "remember parking". It's a small Android widget that shows the floor where you parked your car, in one big number. It goes from 7 floors below ground to 7 floors up.

- Tap it to go up a floor. After 7 it starts at −7 again.
- Double-tap it to go down a floor.

It takes up one spot on your home screen (1x1) and remembers the floor when you restart your phone. It needs Android 9 or newer and doesn't ask for any permissions.

## Build it

You'll need the Android SDK and a JDK. Android Studio comes with both.

```
./gradlew :app:assembleRelease
```

You'll find the APK in `app/build/outputs/apk/release/`. It's signed with your own debug key, which is fine for your own phone.

## Use it

Install the APK, long-press an empty spot on your home screen, choose **Widgets** and search for PRem. There is no app to open, only the widget.

Does your garage have other floors? Change `FIRST_FLOOR` and `LAST_FLOOR` in [ParkingWidget.java](app/src/main/java/net/zorglub/prem/ParkingWidget.java) and build it again.

## License

PRem is free to use, change and share under the [MIT license](LICENSE).
