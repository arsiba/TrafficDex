#!/usr/bin/env bash
# Audit the packaged manifest, including changes introduced by dependencies.
set -euo pipefail
apk=${1:?APK required}
package=${2:?Expected application ID required}
tools="${ANDROID_HOME:?}/build-tools/35.0.0"
"$tools/apksigner" verify "$apk"
permissions=$("$tools/aapt" dump permissions "$apk")
grep -Fxq "package: $package" <<< "$permissions"
if grep -Eq 'android.permission.(INTERNET|ACCESS_BACKGROUND_LOCATION)' <<< "$permissions"; then
    echo "Unexpected network or background location permission" >&2
    exit 1
fi
if grep -E 'android.permission.ACCESS_(COARSE|FINE)_LOCATION' <<< "$permissions" | grep -vF "maxSdkVersion='30'"; then
    echo "Location permissions must be limited to legacy Bluetooth scanning" >&2
    exit 1
fi
sha256sum "$apk" > "$apk.sha256"
