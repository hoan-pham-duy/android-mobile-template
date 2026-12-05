#!/usr/bin/env bash
# Renames the template's package / applicationId everywhere.
#
#   ./scripts/rename-package.sh com.acme.shop "Acme Shop"
#
# Run it once on a clean checkout, then build and commit.
set -euo pipefail

if [[ $# -lt 1 ]]; then
  echo "usage: $0 <new.package.name> [App Name]" >&2
  exit 1
fi

OLD_PACKAGE="com.example.template"
NEW_PACKAGE="$1"
APP_NAME="${2:-}"

if ! [[ "$NEW_PACKAGE" =~ ^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$ ]]; then
  echo "error: '$NEW_PACKAGE' is not a valid package name" >&2
  exit 1
fi

cd "$(dirname "$0")/.."

OLD_PATH="${OLD_PACKAGE//.//}"
NEW_PATH="${NEW_PACKAGE//.//}"

echo "Moving source directories $OLD_PATH -> $NEW_PATH"
find . -type d -path "*/$OLD_PATH" -not -path "*/build/*" -not -path "./.git/*" | while read -r dir; do
  base="${dir%/$OLD_PATH}"
  mkdir -p "$base/$NEW_PATH"
  # Move contents, then remove the now-empty old package directories.
  cp -R "$dir/." "$base/$NEW_PATH/"
  rm -rf "$dir"
  # Prune empty parents (e.g. com/example) left behind.
  find "$base" -type d -empty -delete 2>/dev/null || true
done

echo "Rewriting references"
grep -rlI --exclude-dir={.git,build,.gradle} "$OLD_PACKAGE" . | while read -r file; do
  perl -pi -e "s/\Q$OLD_PACKAGE\E/$NEW_PACKAGE/g" "$file"
done

if [[ -n "$APP_NAME" ]]; then
  echo "Setting app name to '$APP_NAME'"
  perl -pi -e "s/\"Template Dev\"/\"$APP_NAME Dev\"/; s/\"Template Staging\"/\"$APP_NAME Staging\"/; s/\"Template\"\)/\"$APP_NAME\")/" app/build.gradle.kts
fi

echo "Done. Next: ./gradlew spotlessApply assembleDevDebug"
