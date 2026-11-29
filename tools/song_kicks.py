#!/usr/bin/env python3
"""
Detecta los golpes de bombo de una canción y genera la clase Java con sus tiempos.

Uso:
    python3 tools/song_kicks.py

Lee src/main/resources/totopos/sounds/cover_vuelvo/cover_vuelvo.mp3 (necesita ffmpeg y numpy) y escribe
src/main/java/com/totopos/funworld/song/CoverVuelvo.java (GENERADO: no editar a mano).

Cómo: separa la parte percusiva del espectrograma (HPSS por mediana: lo que es "vertical" en el
espectrograma es percusión, lo "horizontal" son notas sostenidas), se queda con la energía percusiva
de 40-130 Hz (el bombo), busca picos por encima de un umbral adaptativo y les suma el desfase del ataque.
"""
import subprocess
from pathlib import Path

import numpy as np
from numpy.lib.stride_tricks import sliding_window_view

ROOT = Path(__file__).resolve().parent.parent
SONG = ROOT / "src/main/resources/totopos/sounds/cover_vuelvo/cover_vuelvo.mp3"
OUT = ROOT / "src/main/java/com/totopos/funworld/song/CoverVuelvo.java"

SR = 22050
WIN, HOP = 2048, 220
# El bombo entra a los ~58,7 s; antes solo hay guitarra y voz. Al final, tras ~262 s, solo silencio.
SEARCH_FROM, SEARCH_TO = 58.0, 262.0
THRESHOLD = 0.7     # entre la mediana local (0) y el percentil 95 local (1)
MIN_GAP = 0.28      # s entre dos golpes (corcheas a ~83 BPM = 0,36 s)


def decode(path):
    raw = subprocess.run(["ffmpeg", "-v", "error", "-i", str(path), "-ac", "1", "-ar", str(SR),
                          "-f", "f32le", "-"], check=True, capture_output=True).stdout
    return np.frombuffer(raw, np.float32)


def kick_envelope(x):
    n = (len(x) - WIN) // HOP
    frames = np.lib.stride_tricks.as_strided(x, (n, WIN), (x.strides[0] * HOP, x.strides[0]))
    spec = np.abs(np.fft.rfft(frames * np.hanning(WIN), axis=1)).astype(np.float32)
    freqs = np.fft.rfftfreq(WIN, 1 / SR)
    keep = freqs < 4000
    spec, freqs = spec[:, keep], freqs[keep]
    k = 17
    harmonic = np.median(sliding_window_view(np.pad(spec, ((k // 2, k // 2), (0, 0)), mode="edge"), k, axis=0), axis=-1)
    percussive = np.median(sliding_window_view(np.pad(spec, ((0, 0), (k // 2, k // 2)), mode="edge"), k, axis=1), axis=-1)
    mask = percussive ** 2 / (percussive ** 2 + harmonic ** 2 + 1e-12)
    return (spec * mask)[:, (freqs > 40) & (freqs < 130)].sum(1)


def pick_peaks(env, fps):
    a, b = int(SEARCH_FROM * fps), int(SEARCH_TO * fps)
    env = env / np.percentile(env[a:b], 99)
    env = np.convolve(env, [0.25, 0.5, 0.25], "same")
    w = int(1.5 * fps)
    local = sliding_window_view(np.pad(env, (w, w), mode="edge"), 2 * w + 1)
    base, high = np.median(local, axis=1), np.percentile(local, 95, axis=1)
    thr = base + THRESHOLD * (high - base)
    peaks, last = [], -1e9
    for i in range(a, min(b, len(env) - 3)):
        if env[i] > thr[i] and env[i] >= env[i - 3:i + 4].max() and (i - last) / fps > MIN_GAP:
            peaks.append(i)
            last = i
    return np.array(peaks) / fps


# El pico de energía de una ventana de 93 ms llega ~25 ms después del ataque del golpe (medido: mediana
# de la subida de la envolvente de graves alrededor de cada pico).
ATTACK_OFFSET = 0.025


def main():
    x = decode(SONG)
    duration = len(x) / SR
    fps = SR / HOP
    kicks = pick_peaks(kick_envelope(x), fps) + ATTACK_OFFSET
    kicks = np.unique(np.round(kicks, 3))
    lines = []
    for i in range(0, len(kicks), 10):
        lines.append("            " + ", ".join(f"{t:.3f}F" for t in kicks[i:i + 10]) + ",")
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(f"""package com.totopos.funworld.song;

/**
 * GENERADO por tools/song_kicks.py a partir de cover_vuelvo.mp3: no editar a mano.
 * La canción del totopo mic y los instantes (en segundos desde el principio) de cada golpe de bombo.
 */
public final class CoverVuelvo {{
    /** Duración de la canción en ticks (20 por segundo). */
    public static final int LENGTH_TICKS = {int(np.ceil(duration * 20))};

    /** Golpes de bombo, en segundos, ordenados ({len(kicks)} golpes, del {kicks[0]:.2f} s al {kicks[-1]:.2f} s). */
    public static final float[] KICKS = {{
{chr(10).join(lines)}
    }};

    private CoverVuelvo() {{}}
}}
""")
    print(f"{len(kicks)} golpes, primero {kicks[0]:.3f} s, último {kicks[-1]:.3f} s, duración {duration:.2f} s -> {OUT}")


if __name__ == "__main__":
    main()
