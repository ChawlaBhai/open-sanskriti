#!/bin/sh
# Draws docs/media again from the running app. Needs libwebp (img2webp, cwebp).
set -e
cd "$(dirname "$0")/.."
rm -rf build/media
./gradlew :app:testDebugUnitTest -Pmedia --tests '*MediaTest*'
mkdir -p docs/media
for s in hero days scroll jaap; do
  img2webp -loop 0 -lossy -q "${Q:-72}" -m 4 -d 50 build/media/$s/*.png -o docs/media/$s.webp
done
for s in calendar library languages widgets gods; do cwebp -quiet -q 84 build/media/still/$s.png -o docs/media/$s.webp; done
cp build/media/still/social.png docs/media/social.png
ls -l docs/media
