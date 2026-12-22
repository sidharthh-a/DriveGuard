#!/usr/bin/env bash
# Create the DriveGuard release keystore and print the environment variables
# needed by `./gradlew :app:assembleRelease` and the values for the GitHub
# Actions secrets used by .github/workflows/release.yml.
# The keystore and its passwords are secrets: store them in a password manager
# and GitHub Secrets, never in this repository.
#
# Usage:
#   ./scripts/create-release-keystore.sh [output-path]
#   default output: ~/keys/driveguard-release.jks
#
# Then, for the rest of the shell session:
#   export DG_STORE_FILE=~/keys/driveguard-release.jks
#   export DG_STORE_PASSWORD='...'
#   export DG_KEY_ALIAS=driveguard-release
#   export DG_KEY_PASSWORD='...'
#   ./gradlew :app:assembleRelease
set -euo pipefail

OUT="${1:-$HOME/keys/driveguard-release.jks}"
ALIAS="${DG_KEY_ALIAS:-driveguard-release}"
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
  -dname "CN=DriveGuard Release, OU=Mobile, O=DriveGuard, L=Unknown, ST=Unknown, C=US" \
  >/dev/null

chmod 600 "$OUT"

cat <<INFO
Created $OUT (keep it private; back it up — losing it means losing the
ability to sign updates for the same app installation).

Export these in your shell, then build the signed APK:

  export DG_STORE_FILE="$OUT"
  export DG_STORE_PASSWORD='$STORE_PASS'
  export DG_KEY_ALIAS="$ALIAS"
  export DG_KEY_PASSWORD='$KEY_PASS'

  ./gradlew :app:assembleRelease

Add these repository secrets under Settings → Secrets and variables → Actions:

  DG_KEYSTORE_BASE64 = $(base64 -w0 "$OUT" 2>/dev/null || base64 "$OUT" | tr -d '\n')
  DG_STORE_PASSWORD  = $STORE_PASS
  DG_KEY_ALIAS       = $ALIAS
  DG_KEY_PASSWORD    = $KEY_PASS
INFO
