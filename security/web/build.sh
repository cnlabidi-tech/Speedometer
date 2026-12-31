#!/bin/bash
# Builds the browser version of the security app into the folder given as $1 (default: _site)
set -e
cd "$(dirname "$0")/.."
OUT="${1:-_site}"
rm -rf "$OUT"; mkdir -p "$OUT"
cp -r src/main/assets/. "$OUT"/
cp web/web.js "$OUT"/s/web.js
# Website only (not in the APK or the zip): all 42 lesson videos joined into one file, s/full/full.mp4, with its page s/full.html
if [ "${GITHUB_JOB:-}" = deploy ]; then
  command -v ffmpeg >/dev/null || { sudo apt-get update -qq; sudo apt-get install -y -qq ffmpeg >/dev/null; }
  mkdir -p "$OUT"/s/full
  ffmpeg -v error -f concat -safe 0 -i web/full/list.txt -i web/full/chapters.txt -map 0:v -map 0:a -map_metadata 1 -map_chapters 1 \
    -c copy -movflags +faststart "$OUT"/s/full/full.mp4 </dev/null
  D=$(ffprobe -v error -show_entries format=duration -of csv=p=0 "$OUT"/s/full/full.mp4)
  [ "${D%.*}" = 3398 ] || { echo "full.mp4 has the wrong length: $D"; exit 1; }
  cp web/full/full.jpg "$OUT"/s/full/full.jpg
  cp web/full/full.html "$OUT"/s/full.html
  sed -i 's#^  <div id="list"></div>#  <a class="review" href="s/full.html">🎬 <b>المادة كاملة في فيديو واحد</b><small>كل فيديوهات الحصص 5 إلى 11 بالترتيب · 57 دقيقة</small></a>\n&#' "$OUT"/index.html
  grep -q 's/full.html' "$OUT"/index.html
fi
for f in "$OUT"/s/*.html; do
  sed -i 's#</body>#<script src="web.js"></script></body>#' "$f"
  # load a video only when it is played (a page has 10+ videos), show a still image until then
  perl -pi -e 's#preload="metadata" playsinline src="([^"]+)\.mp4"#preload="none" playsinline poster="$1.jpg" src="$1.mp4"#g' "$f"
done
# browsers keep pages up to 10 minutes; a version tag on the lesson links makes them load the new copy after each update
V=$(git rev-parse --short HEAD 2>/dev/null || date +%s)
sed -i -E "s#(d|r):\"(s/[a-z0-9_]+\.html)\"#\1:\"\2?v=$V\"#g" "$OUT"/index.html
echo "web version built in $OUT"
