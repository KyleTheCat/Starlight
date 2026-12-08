#!/bin/sh
# Creates the release signing key for Starlight! and prints the GitHub secrets to add.
# Needs `keytool` (JDK 17+; in Termux: pkg install openjdk-21).
set -e

OUT="${1:-starlight-release.keystore}"
ALIAS="${2:-starlight}"

if [ -e "$OUT" ]; then
  echo "$OUT already exists. Refusing to overwrite it."
  exit 1
fi

printf "Choose a keystore password (at least 6 characters): "
stty -echo; read STOREPASS; stty echo; echo
[ "${#STOREPASS}" -ge 6 ] || { echo "Password too short."; exit 1; }

keytool -genkeypair -keystore "$OUT" -alias "$ALIAS" \
  -keyalg RSA -keysize 4096 -validity 36500 \
  -storepass "$STOREPASS" -keypass "$STOREPASS" \
  -dname "CN=KyleTheCat, O=Starlight!"

echo
echo "Created $OUT"
echo
echo "BACK THIS FILE UP somewhere safe (not in the repository)."
echo "If you lose it or its password, nobody can update an installed copy of the app."
echo
echo "Now add these four GitHub secrets (Settings > Secrets and variables > Actions):"
echo "  STORE_PASSWORD   the password you just typed"
echo "  KEY_PASSWORD     the same password"
echo "  KEY_ALIAS        $ALIAS"
echo "  KEYSTORE_BASE64  the long text printed below"
echo
base64 -w0 "$OUT" 2>/dev/null || base64 "$OUT" | tr -d '\n'
echo
