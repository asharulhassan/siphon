#!/usr/bin/env python3
"""Generates every sound effect and music loop for Siphon from scratch (no third-party audio).

Run from the project root:  python3 tools/gen_audio.py
Output: assets/audio/*.wav (mono, 16-bit, 22.05 kHz).
"""
import math
import os
import random
import struct
import wave

RATE = 22050
OUT = "assets/audio"


def save(name, samples):
    """Writes a list of floats in [-1, 1] to assets/audio/<name>.wav."""
    os.makedirs(OUT, exist_ok=True)
    with wave.open(f"{OUT}/{name}.wav", "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, s)) * 30000)) for s in samples))


def tone(freq, dur, vol=0.5, shape="sine", slide=0.0, attack=0.005, release=0.08):
    """Returns one enveloped note; slide is a frequency change in Hz per second."""
    n = int(dur * RATE)
    out = []
    phase = 0.0
    for i in range(n):
        t = i / RATE
        f = max(20.0, freq + slide * t)
        phase += 2 * math.pi * f / RATE
        if shape == "sine":
            s = math.sin(phase)
        elif shape == "square":
            s = 1.0 if math.sin(phase) > 0 else -1.0
            s *= 0.5
        elif shape == "saw":
            s = ((phase / (2 * math.pi)) % 1.0) * 2 - 1
            s *= 0.6
        else:
            s = random.uniform(-1, 1)
        env = min(1.0, t / attack) * min(1.0, max(0.0, (dur - t) / release))
        out.append(s * vol * env)
    return out


def mix(*tracks):
    """Sums several sample lists of possibly different lengths."""
    n = max(len(t) for t in tracks)
    return [sum(t[i] for t in tracks if i < len(t)) for i in range(n)]


def seq(notes):
    """Concatenates note sample lists."""
    out = []
    for n in notes:
        out += n
    return out


def at(track, start, total):
    """Places a sample list at a start time (seconds) inside a silent buffer."""
    buf = [0.0] * int(total * RATE)
    off = int(start * RATE)
    for i, s in enumerate(track):
        if off + i < len(buf):
            buf[off + i] += s
    return buf


def hz(note):
    """MIDI note number to frequency."""
    return 440.0 * 2 ** ((note - 69) / 12)


def sfx():
    """Builds all short sound effects."""
    random.seed(1)
    save("burst", tone(300, 0.14, 0.45, slide=900, release=0.1))
    save("dash", [s * 0.5 for s in tone(0, 0.18, 0.6, "noise", release=0.15)])
    save("hit", mix(tone(220, 0.25, 0.6, "saw", slide=-600), tone(0, 0.12, 0.4, "noise")))
    save("lifelost", seq([tone(hz(n), 0.16, 0.5, "square") for n in (67, 63, 58, 51)]))
    save("pickup", seq([tone(hz(n), 0.07, 0.4) for n in (76, 83)]))
    save("key", seq([tone(hz(n), 0.09, 0.45) for n in (72, 76, 79, 84)]))
    save("bounce", tone(250, 0.2, 0.5, slide=600))
    save("click", tone(660, 0.05, 0.4, "square"))
    save("locked", tone(110, 0.2, 0.5, "square"))
    save("complete", seq([tone(hz(n), 0.14, 0.5, "square") for n in (60, 64, 67, 72)]
                         + [tone(hz(76), 0.5, 0.5, "square", release=0.3)]))
    save("gameover", seq([tone(hz(n), 0.3, 0.5, "saw", release=0.2) for n in (60, 58, 55, 48)]))
    save("victory", seq([tone(hz(n), 0.16, 0.5, "square") for n in (60, 64, 67, 72, 67, 72, 76)]
                        + [tone(hz(79), 0.8, 0.5, "square", release=0.5)]))
    save("break", mix(tone(0, 0.3, 0.6, "noise", release=0.25), tone(120, 0.3, 0.4, slide=-80)))


def music(name, bpm, root, scale, bars, melody_seed, wave_shape="sine", bass_vol=0.3):
    """Composes a looping track: a bass note per beat plus a pentatonic arpeggio on top."""
    random.seed(melody_seed)
    beat = 60.0 / bpm
    total = bars * 4 * beat
    tracks = []
    degree = 0
    for bar in range(bars):
        chord = [0, 2, 4, 3][bar % 4]
        bass = root - 12 + scale[chord % len(scale)]
        for b in range(4):
            tracks.append(at(tone(hz(bass), beat * 0.95, bass_vol, "sine", release=0.2), (bar * 4 + b) * beat, total))
        for e in range(8):
            if random.random() < 0.75:
                degree = (degree + random.choice([-2, -1, 1, 2, 3])) % (len(scale) * 2)
                octave = 12 if degree >= len(scale) else 0
                note = root + octave + scale[degree % len(scale)]
                tracks.append(at(tone(hz(note), beat * 0.9, 0.16, wave_shape, release=0.25),
                                 (bar * 4 + e / 2) * beat, total))
    save(name, mix(*tracks))


def main():
    """Generates every file."""
    sfx()
    pent = [0, 2, 4, 7, 9]
    minor = [0, 3, 5, 7, 10]
    music("music_menu", 66, 57, minor, 8, 11, "sine", 0.3)
    music("music_level1", 104, 52, minor, 8, 21, "square", 0.3)
    music("music_level2", 116, 55, [0, 3, 5, 6, 10], 8, 31, "saw", 0.28)
    music("music_level3", 100, 50, [0, 2, 3, 7, 8], 8, 41, "sine", 0.35)
    music("music_victory", 90, 64, pent, 4, 51)


main()
