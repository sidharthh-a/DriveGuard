#!/usr/bin/env bash
# Create the Play upload keystore and print the environment variables needed by
# `./gradlew :app:bundleRelease`. The keystore and its passwords are secrets:
# store them in a password manager / CI secret store, never in this repository.
#
# Usage:
#   ./scripts/create-upload-keystore.sh [output-path]
#   default output: ~/keys/driveguard-upload.jks
#
# Then, for the rest of the shell session:
#   export DG_STORE_FILE=~/keys/driveguard-upload.jks
#   export DG_STORE_PASSWORD='...'
#   export DG_KEY_ALIAS=driveguard-upload
#   export DG_KEY_PASSWORD='...'
#   ./gradlew :app:bundleRelease
set -euo pipefail

OUT="${1:-$HOME/keys/driveguard-upload.jks}"
ALIAS="${DG_KEY_ALIAS:-driveguard-upload}"
mkdir -p "$(dirname "$OUT")"

if [[ -e "$OUT" ]]; then
  echo "Refusing to overwrite existing keystore: $OUT" >&2
  exit 1
fi

if ! command -v keytool >/dev/null 2>&1; then
  echo "keytool not found — install a JDK (17+) first." >&2
  exit 1
fi

# Passwords are generated here, never typed into a command line history.
STORE_PASS="$(python3 -c 'import secrets,string; print("".join(secrets.choice(string.ascii_letters+string.digits) for _ in range(24)))')"
KEY_PASS="$STORE_PASS"

keytool -genkeypair \
  -keystore "$OUT" \
  -alias "$ALIAS" \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -storetype PKCS12 \
  -storepass "$STORE_PASS" \
  -keypass "$KEY_PASS" \
  -dname "CN=DriveGuard Upload, OU=Mobile, O=DriveGuard, L=Unknown, ST=Unknown, C=US" \
  >/dev/null

chmod 600 "$OUT"

cat <<INFO
Created $OUT (keep it private; back it up — losing it means losing the
ability to update the app unless Play App Signing is enabled and you use the
upload-key reset flow).

Export these in your shell, then build the signed bundle:

  export DG_STORE_FILE="$OUT"
  export DG_STORE_PASSWORD='$STORE_PASS'
  export DG_KEY_ALIAS="$ALIAS"
  export DG_KEY_PASSWORD='$KEY_PASS'

  ./gradlew :app:bundleRelease

Enroll in Play App Signing so Google holds the app signing key and this
keystore is only the upload key.
INFO
