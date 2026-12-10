#!/usr/bin/env python3
"""Synthesize a 42-second cozy 110 BPM lo-fi chiptune background track (docs/demo/bgm.wav)."""

from __future__ import annotations

import math
from pathlib import Path
import struct
import wave

SAMPLE_RATE = 44_100
DURATION_SEC = 42.0
BPM = 110.0
BEAT_SEC = 60.0 / BPM


def triangle_wave(freq: float, t: float) -> float:
    if freq <= 0.0:
        return 0.0
    phase = (t * freq) % 1.0
    return 4.0 * abs(phase - 0.5) - 1.0


def main() -> None:
    out_path = Path("docs/demo/bgm.wav")
    out_path.parent.mkdir(parents=True, exist_ok=True)
    total_samples = int(SAMPLE_RATE * DURATION_SEC)

    # Cozy Cmaj7 -> Am7 -> Fmaj7 -> G6 progression
    chords = [
        [261.63, 329.63, 392.00, 493.88],
        [220.00, 261.63, 329.63, 392.00],
        [174.61, 220.00, 261.63, 329.63],
        [196.00, 246.94, 293.66, 329.63],
    ]
    melody = [523.25, 659.25, 587.33, 523.25, 440.00, 523.25, 493.88, 392.00]

    with wave.open(str(out_path), "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(SAMPLE_RATE)

        frames = bytearray()
        for i in range(total_samples):
            t = i / SAMPLE_RATE
            beat_idx = int(t / BEAT_SEC)
            chord = chords[(beat_idx // 4) % len(chords)]
            pad = sum(math.sin(2.0 * math.pi * f * t) for f in chord) / len(chord)

            mel_freq = melody[beat_idx % len(melody)]
            beat_pos = (t % BEAT_SEC) / BEAT_SEC
            mel_env = math.exp(-4.5 * beat_pos)
            lead = triangle_wave(mel_freq, t) * mel_env * 0.45

            # Gentle fade-in (1.5s) & fade-out (2.5s), leveled at ~-16 dBFS for voiceover headroom
            fade = min(1.0, t / 1.5) * min(1.0, (DURATION_SEC - t) / 2.5)
            sample = (pad * 0.35 + lead * 0.45) * 0.16 * fade
            pcm = max(-32767, min(32767, int(sample * 32767)))
            frames.extend(struct.pack("<h", pcm))

        wf.writeframes(bytes(frames))
    print(f"Wrote {out_path} ({DURATION_SEC:.0f}s)")


if __name__ == "__main__":
    main()
