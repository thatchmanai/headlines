# Installing Headlines

Headlines runs on the Facebook Portal Mini (Android 9/10, API 28+).
It is a single APK, framework-only, with no Google Play Services
dependency. Portal devices have no Play Store route for sideloaded
apps, so installation is by `adb` — the same route used for the
companion app, Stillwatch WX.

## From the release APK

1. Download `headlines-1.30.apk` from this repository's Releases.
2. On the Portal, enable developer options and USB debugging
   (Settings → General → Developer options, on Meta's firmware —
   this path is as seen on the Portal Mini firmware this was
   tested on and may differ on other firmware). Sideloading is
   outside Meta's supported use of the Portal; you do it at your
   own risk.
3. Connect the Portal to a computer by USB-C and install:

   ```
   adb install --no-streaming -r headlines-1.30.apk
   ```

   (`--no-streaming` matters on this hardware: a streamed install can
   report nothing useful when it fails.)
4. Launch **Headlines** from the app grid. As shipped, no feed is
   active: open Settings → Feeds, search the built-in directory (or
   browse by category), and add the outlets you want — headlines
   usually appear within about a minute of the first add,
   connection permitting, and the list is cached on the device
   from then on.

Updating is the same command over the top; your feed list, settings,
filters, and the hidden-story list survive updates. Uninstalling
removes them.

## From source

Requirements: a JDK, the Android SDK command-line tools (the
Makefile pins platform android-36 and build-tools 37.0.0; override
`SDK`, `BUILD_TOOLS`, and `ANDROID_JAR` for other versions), and
`make`. The signing snippet below is bash.

```
make            # builds build/headlines.apk, signed with the
                # debug keystore by default
IFS= read -rsp "Keystore password: " KS_PASS; export KS_PASS; echo
IFS= read -rsp "Key password: " KEY_PASS; export KEY_PASS; echo
make KEYSTORE=/path/to/your.keystore
                # sign with your own key (passwords default to the
                # debug keystore's well-known "android"). The
                # passwords reach the signer through the environment;
                # type them at the no-echo read prompts above, so
                # the values themselves never appear on a command
                # line, in shell history, or in the process list —
                # passing them as make arguments would put them in
                # all three. The exported values stay in your
                # shell's environment afterwards, where later child
                # processes would inherit them; run
                # `unset KS_PASS KEY_PASS` when you are done signing.
```

The published release APK is signed with the project's own release
keystore, supplied to the same Makefile through the `KEYSTORE`
override; the keystore itself is not in this repository. A
debug-signed build will not install over a release-signed one (or
the reverse) — Android treats them as different signers. Uninstall
first if you are switching lines, and note that uninstalling clears
the hidden-story list and cache.

## Notes

- Builds after v1.18 — including this release — were
  panel-reviewed and compile-verified but have not been installed
  on a device; v1.18 is the last build verified on a real Portal
  Mini.
- The app needs an internet connection to fetch feeds; with none, it
  shows the last cached headlines.
- To read stories full-text you need a browser on the device (the
  Portal's built-in Chromium works); tapping a story opens its link
  there, and Back returns to Headlines.
- The WEATHER pill appears only if Stillwatch WX
  (`dev.portal.weather`) is installed.
