#!/usr/bin/env bash
set -euo pipefail

if ! command -v ffmpeg >/dev/null 2>&1; then
  echo "Error: ffmpeg not found on PATH." >&2
  exit 1
fi

echo "Building 1080p master demo video..."
ffmpeg -y -i docs/demo/tablet_raw.mp4 \
  -loop 1 -t 4.5 -i docs/media/concept-cluster.jpg \
  -loop 1 -t 4.5 -i docs/media/concept-sanctuary.jpg \
  -loop 1 -t 4.5 -i docs/media/concept-seasons.jpg \
  -i docs/demo/bgm.wav \
  -filter_complex "[0:v]scale=1920:1080:force_original_aspect_ratio=decrease,pad=1920:1080:(ow-iw)/2:(oh-ih)/2,setsar=1,fps=30[v0];[1:v]scale=1920:1080:force_original_aspect_ratio=decrease,pad=1920:1080:(ow-iw)/2:(oh-ih)/2,setsar=1,fps=30[v1];[2:v]scale=1920:1080:force_original_aspect_ratio=decrease,pad=1920:1080:(ow-iw)/2:(oh-ih)/2,setsar=1,fps=30[v2];[3:v]scale=1920:1080:force_original_aspect_ratio=decrease,pad=1920:1080:(ow-iw)/2:(oh-ih)/2,setsar=1,fps=30[v3];[v0][v1][v2][v3]concat=n=4:v=1:a=0[v]" \
  -map "[v]" -map 4:a -c:v libx264 -preset medium -crf 20 -pix_fmt yuv420p -c:a aac -b:a 160k -shortest \
  docs/demo/my-little-server-demo-1080p.mp4

echo "Building lightweight 720p GitHub demo video..."
ffmpeg -y -i docs/demo/my-little-server-demo-1080p.mp4 \
  -vf "scale=1280:720" -c:v libx264 -preset medium -crf 26 -pix_fmt yuv420p -c:a aac -b:a 128k \
  docs/demo/my-little-server-demo-720p.mp4

ls -lh docs/demo/my-little-server-demo-*.mp4
