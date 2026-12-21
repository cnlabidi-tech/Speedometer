#!/bin/bash
# Builds the browser version of the study app into the folder given as $1 (default: _site)
set -e
cd "$(dirname "$0")/.."
OUT="${1:-_site}"
rm -rf "$OUT"; mkdir -p "$OUT"
cp -r src/main/assets/. "$OUT"/
cp web/web.js "$OUT"/s/web.js
for f in "$OUT"/s/*.html; do
  sed -i 's#</body>#<script src="web.js"></script></body>#' "$f"
done
echo "web version built in $OUT"
