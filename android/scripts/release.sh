#!/usr/bin/env bash
# RedGet Android release.
#
#   scripts/release.sh 0.1.2            # minified release build (needs a normal machine; R8 is slow)
#   scripts/release.sh 0.1.2 --no-minify # faster, larger APK
#
# Bumps versionCode (+1) and versionName in android/app/build.gradle.kts, builds the
# signed release APK, publishes a GitHub release tagged android-<version>, uploads the
# APK and verifies the uploaded size against the local file.
#
# Required environment (never commit these):
#   REDGET_GITHUB_TOKEN        token with Contents: write on the repository
#   REDGET_KEYSTORE_B64        base64 of the release keystore, OR
#   REDGET_KEYSTORE_FILE       path to the keystore
#   REDGET_KEYSTORE_PASSWORD   keystore password (also used for the key)
#   REDGET_KEY_ALIAS           key alias (default: redget)
#
# This script never touches version.json, redget, packaging/ or the root release.sh:
# those belong to the desktop app, whose self-updater reads version.json.
set -euo pipefail

REPO="abdullah4xx/Redget"
VERSION="${1:?usage: scripts/release.sh <version> [--no-minify]}"
MINIFY=1
[[ "${2:-}" == "--no-minify" ]] && MINIFY=0
[[ "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || { echo "version must look like 1.2.3" >&2; exit 1; }

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
# works whether the script sits in android/scripts/ inside the repo or at the project root
if [[ -f "$ROOT/android/app/build.gradle.kts" ]]; then APP="$ROOT/android"; else APP="$ROOT"; fi
GRADLE_FILE="$APP/app/build.gradle.kts"

: "${REDGET_GITHUB_TOKEN:?REDGET_GITHUB_TOKEN is not set}"
: "${REDGET_KEYSTORE_PASSWORD:?REDGET_KEYSTORE_PASSWORD is not set}"
if [[ -z "${REDGET_KEYSTORE_B64:-}" && -z "${REDGET_KEYSTORE_FILE:-}" ]]; then
  echo "set REDGET_KEYSTORE_B64 or REDGET_KEYSTORE_FILE" >&2; exit 1
fi
export REDGET_KEY_ALIAS="${REDGET_KEY_ALIAS:-redget}"
export REDGET_KEY_PASSWORD="${REDGET_KEY_PASSWORD:-$REDGET_KEYSTORE_PASSWORD}"
MAX_BYTES="${REDGET_MAX_APK_BYTES:-40000000}"

OLD_CODE="$(grep -oE 'versionCode = [0-9]+' "$GRADLE_FILE" | head -1 | grep -oE '[0-9]+')"
NEW_CODE=$((OLD_CODE + 1))
sed -i.bak -E "s/versionCode = [0-9]+/versionCode = $NEW_CODE/; s/versionName = \"[^\"]*\"/versionName = \"$VERSION\"/" "$GRADLE_FILE"
rm -f "$GRADLE_FILE.bak"
echo "version $VERSION (versionCode $NEW_CODE)"

cd "$APP"
if [[ $MINIFY -eq 1 ]]; then
  ./gradlew --no-daemon :app:assembleRelease
else
  ./gradlew --no-daemon :app:assembleRelease -Predget.minify=false
fi

APK="$APP/app/build/outputs/apk/release/app-release.apk"
[[ -f "$APK" ]] || { echo "no APK produced" >&2; exit 1; }
SIZE="$(wc -c < "$APK" | tr -d ' ')"
if (( SIZE > MAX_BYTES )); then
  echo "APK is $SIZE bytes, over the $MAX_BYTES byte limit (symbol packs back in the build?)" >&2
  exit 1
fi
SHA="$(sha256sum "$APK" | cut -d' ' -f1)"
NAME="redget-$VERSION.apk"
TAG="android-$VERSION"
echo "apk $APK ($SIZE bytes) sha256 $SHA"

python3 - "$TAG" "$VERSION" "$NAME" "$APK" "$REPO" <<'PY'
import json, os, sys, urllib.request

tag, version, name, apk, repo = sys.argv[1:6]
token = os.environ["REDGET_GITHUB_TOKEN"]
api = "https://api.github.com"

def call(method, url, data=None, content_type="application/json", raw=False):
    body = data if raw else (json.dumps(data).encode() if data is not None else None)
    req = urllib.request.Request(url, data=body, method=method)
    req.add_header("Authorization", "Bearer " + token)
    req.add_header("Accept", "application/vnd.github+json")
    req.add_header("X-GitHub-Api-Version", "2022-11-28")
    if body is not None:
        req.add_header("Content-Type", content_type)
    with urllib.request.urlopen(req, timeout=300) as r:
        return json.load(r)

body = (
    "RedGet for Android " + version + ".\n\n"
    "- Signed with the permanent RedGet release key (SHA-256 "
    "24:10:01:EF:09:27:39:97:DD:61:DF:0E:A6:FC:26:EE:F8:24:FB:C1:DE:39:56:80:68:E5:28:CE:68:11:ED:AF).\n"
    "- UI milestone: Home screen on Glasmio + iOS 27 design tokens. No download engine yet; Recent is sample data.\n"
    "- Liquid Glass needs a real device (AGSL, Android 13+).\n"
)
rel = call("POST", api + "/repos/" + repo + "/releases", {
    "tag_name": tag, "name": "RedGet Android " + version, "body": body,
    "draft": False, "prerelease": True,
})
print("release:", rel["html_url"])

upload_url = rel["upload_url"].split("{")[0] + "?name=" + name
with open(apk, "rb") as f:
    payload = f.read()
asset = call("POST", upload_url, payload,
             content_type="application/vnd.android.package-archive", raw=True)
print("asset:", asset["browser_download_url"], asset["size"], "bytes")

check = call("GET", api + "/repos/" + repo + "/releases/" + str(rel["id"]))
got = check["assets"][0]
local = os.path.getsize(apk)
if got["size"] != local:
    sys.exit("size mismatch: uploaded %d, local %d" % (got["size"], local))
print("verified size", got["size"])
PY

echo "tag:    $TAG"
echo "sha256: $SHA"
