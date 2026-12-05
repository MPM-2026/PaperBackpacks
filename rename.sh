#!/usr/bin/env bash
# Renames the template's example plugin to your own name and package.
# Run it once, right after creating your repo from the template:
#
#   ./rename.sh CoolPlugin io.github.yourname.coolplugin
#
# Works on macOS, Linux and Git Bash on Windows.
set -euo pipefail

OLD_NAME="ExamplePlugin"
OLD_PKG="com.example.exampleplugin"

if [ $# -ne 2 ]; then
  echo "Usage: ./rename.sh <PluginName> <package>"
  echo "Example: ./rename.sh CoolPlugin io.github.yourname.coolplugin"
  exit 1
fi

NEW_NAME="$1"
NEW_PKG="$2"

if ! [[ "$NEW_NAME" =~ ^[A-Z][A-Za-z0-9]*$ ]]; then
  echo "Plugin name must start with a capital letter and contain only letters and digits (e.g. CoolPlugin)."
  exit 1
fi
if ! [[ "$NEW_PKG" =~ ^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$ ]]; then
  echo "Package must be lowercase and dotted, e.g. io.github.yourname.coolplugin"
  exit 1
fi

cd "$(dirname "$0")"

OLD_DIR="src/main/java/${OLD_PKG//.//}"
NEW_DIR="src/main/java/${NEW_PKG//.//}"

if [ ! -d "$OLD_DIR" ]; then
  echo "Can't find $OLD_DIR. Looks like this repo was already renamed."
  exit 1
fi

# Move the sources through a temp folder, so a new package nested inside the old one also works.
TMP_DIR="$(mktemp -d)"
mv "$OLD_DIR"/* "$TMP_DIR"/
find src/main/java -type d -empty -delete
mkdir -p "$NEW_DIR"
mv "$TMP_DIR"/* "$NEW_DIR"/
rmdir "$TMP_DIR"
mv "$NEW_DIR/$OLD_NAME.java" "$NEW_DIR/$NEW_NAME.java"

# Replace the package and the main class name everywhere they appear.
replace() {
  OLD="$1" NEW="$2" perl -pi -e 's/\Q$ENV{OLD}\E/$ENV{NEW}/g' "${@:3}"
}
JAVA_FILES=$(find "$NEW_DIR" -name '*.java')
# shellcheck disable=SC2086
replace "$OLD_PKG" "$NEW_PKG" $JAVA_FILES src/main/resources/plugin.yml
# shellcheck disable=SC2086
replace "$OLD_NAME" "$NEW_NAME" $JAVA_FILES src/main/resources/plugin.yml settings.gradle.kts dev-server/server.properties

echo "Done: plugin '$NEW_NAME' in package '$NEW_PKG'."
echo "The jar will now be build/libs/$NEW_NAME.jar."
echo "Commit the change, then you can delete rename.sh."
