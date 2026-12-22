#!/bin/bash
# Builds the browser version of the security app into the folder given as $1 (default: _site)
set -e
cd "$(dirname "$0")/.."
OUT="${1:-_site}"
rm -rf "$OUT"; mkdir -p "$OUT"
cp -r src/main/assets/. "$OUT"/
cp web/web.js "$OUT"/s/web.js
for f in "$OUT"/s/*.html; do
  sed -i 's#</body>#<script src="web.js"></script></body>#' "$f"
  # load a video only when it is played (a page has 10+ videos), show a still image until then
  perl -pi -e 's#preload="metadata" playsinline src="([^"]+)\.mp4"#preload="none" playsinline poster="$1.jpg" src="$1.mp4"#g' "$f"
done
# browsers keep pages up to 10 minutes; a version tag on the lesson links makes them load the new copy after each update
V=$(git rev-parse --short HEAD 2>/dev/null || date +%s)
sed -i -E "s#(d|r):\"(s/[a-z0-9_]+\.html)\"#\1:\"\2?v=$V\"#g" "$OUT"/index.html
echo "web version built in $OUT"
