#!/bin/bash
# Fabrique les fichiers à joindre à une version GitHub, dans build/release/.
# À lancer sur un Mac : la signature des applications macOS utilise codesign.
set -euo pipefail
cd "$(dirname "$0")/.."

NAME="my-f1-game"
APP="F1 Retro Racer.app"
DIST="lwjgl3/build/construo/dist"
OUT="$PWD/build/release"
WORK="$(mktemp -d)"
trap 'chmod -R u+w "$WORK"; rm -rf "$WORK"' EXIT

./gradlew :lwjgl3:packageMacM1 :lwjgl3:packageMacX64 :lwjgl3:packageWinX64 :lwjgl3:packageLinuxX64 --parallel
mkdir -p "$OUT"

# L'application produite par Construo a une signature invalide, que macOS refuse
# une fois le fichier téléchargé. On la signe de nouveau (signature locale, sans compte Apple).
package_mac() {
  local dir="$WORK/$1"
  mkdir -p "$dir"
  unzip -q "$DIST/$NAME-$1.zip" -d "$dir"
  mv "$dir/$NAME.app" "$dir/$APP"
  chmod -R u+w "$dir/$APP"
  chmod +x "$dir/$APP/Contents/MacOS/$NAME"
  codesign --force --deep --sign - "$dir/$APP"
  codesign --verify --deep --strict "$dir/$APP"
  rm -f "$OUT/$2"
  ditto -c -k --keepParent "$dir/$APP" "$OUT/$2"
}

# Range les fichiers dans un dossier, pour ne pas les éparpiller à l'extraction.
package_folder() {
  local dir="$WORK/$1/F1-Retro-Racer"
  mkdir -p "$dir"
  unzip -q "$DIST/$NAME-$1.zip" -d "$dir"
  chmod -R u+w "$dir"
  [ ! -f "$dir/$NAME" ] || chmod +x "$dir/$NAME"
  rm -f "$OUT/$2"
  (cd "$WORK/$1" && zip -qr "$OUT/$2" F1-Retro-Racer)
}

package_mac macM1 F1-Retro-Racer-mac-apple-silicon.zip
package_mac macX64 F1-Retro-Racer-mac-intel.zip
package_folder winX64 F1-Retro-Racer-windows.zip
package_folder linuxX64 F1-Retro-Racer-linux.zip

ls -lh "$OUT"
