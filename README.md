**English** · [العربية](README.ar.md)

# RedGet

Video/audio downloader (PyQt6 front-end for yt-dlp). Paste a link, see the video, pick a quality, download.

## Install
```
sudo apt install ./redget_<version>_all.deb
```

Settings offer Light, Dark, and Woven themes. Woven uses a deep ink-and-brass palette inspired by the
standalone Redgetweb5 design while keeping the existing accent-color controls.

## Automatic updates
RedGet checks `version.json` in this repository (on start, then every 6 hours). When a newer version
is published it downloads `redget`, verifies the SHA-256 and the syntax, stores it in
`~/.local/share/redget/app/` (no root needed) and offers a restart. If a downloaded version fails
to start, the app discards it and goes back to the installed one.
Turn it off in Settings > RedGet updates.

## Publishing a new version
1. Edit `redget` and change `VERSION = "x.y.z"`.
2. Run `./release.sh` (rewrites `version.json` and builds the `.deb`).
3. `git add -A && git commit -m "RedGet x.y.z" && git push`.

## Android app

The Android rewrite lives in `android/` and is a separate Gradle project (Jetpack Compose,
Kotlin, minSdk 31, targetSdk 37). It shares nothing with the desktop app: the desktop
`release.sh`, `version.json`, `redget` and `packaging/` are untouched by Android releases, and
Android versions must never be written into `version.json` (the installed desktop app
self-updates from that file).

### Versions
Every published Android build bumps the version. `versionCode` is a monotonic integer and always
increases by exactly 1; `versionName` is the semver that becomes the tag `android-<version>`.
`scripts/release.sh` performs both edits itself, so do not bump by hand.

### Signing
All Android builds are signed with one permanent release key. Updates only install over the
previous build if the signing certificate matches, so the key must never be regenerated.

- Keystore: `redget-release.jks`, RSA 4096, alias `redget`, valid until 2051-12-04.
- Certificate SHA-256: `24:10:01:EF:09:27:39:97:DD:61:DF:0E:A6:FC:26:EE:F8:24:FB:C1:DE:39:56:80:68:E5:28:CE:68:11:ED:AF`
- The keystore and its passwords are kept in the password vault, never in this repository.
  `.gitignore` excludes `*.jks`, `*.keystore` and `keystore.properties`.

Verify any published APK against that fingerprint:

    apksigner verify --print-certs redget-x.y.z.apk

### Cutting a release
1. Export the secrets for this shell only:
   `REDGET_GITHUB_TOKEN`, `REDGET_KEYSTORE_B64` (base64 of the keystore) or `REDGET_KEYSTORE_FILE`,
   `REDGET_KEYSTORE_PASSWORD`, and optionally `REDGET_KEY_ALIAS`.
2. Run `scripts/release.sh 0.1.2`.
   It bumps `versionCode` and `versionName`, builds `:app:assembleRelease`, creates the GitHub
   release tagged `android-0.1.2`, uploads `redget-0.1.2.apk`, and fails if the uploaded size
   does not match the local file.
3. Commit the version bump: `git add android/app/build.gradle.kts && git commit -m "android: 0.1.2"`.

Release builds run R8. On a slow machine that pass takes minutes and can be skipped for a test
build with `scripts/release.sh 0.1.2 --no-minify` (much larger APK, same signature).

### Building Android releases in CI
`.github/workflows/android-release.yml` builds and publishes the Android app on GitHub Actions,
either from a manual run (Actions -> Android release -> Run workflow, with the version name) or by
pushing a tag named `android-x.y.z`. It runs on JDK 21, installs the SDK platform and build tools,
restores the release keystore from secrets, builds with R8 minification and resource shrinking on,
checks that the APK is under 40 MB and contains no Glasmio symbol packs, then creates the release and
uploads the APK. `versionCode` still increments by one per release because the workflow calls
`android/scripts/release.sh`, which owns the bump.

Repository secrets the workflow expects (Settings -> Secrets and variables -> Actions):

| Secret | Contents |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | base64 of `redget-release.jks` (`base64 -w0 redget-release.jks`) |
| `ANDROID_KEYSTORE_PASSWORD` | keystore (store) password |
| `ANDROID_KEY_PASSWORD` | key password for the `redget` alias |
| `ANDROID_KEY_ALIAS` | `redget` |

The workflow only runs on `workflow_dispatch` and on `android-*` tag pushes, so pull requests,
including forks, can never start a signing build. Nothing in it echoes a secret.

## License

GNU General Public License v3.0. See [LICENSE](LICENSE).

RedGet is built with PyQt6, which is distributed under the GPL v3, so the project is licensed GPL-3.0 rather than MIT.
