#!/usr/bin/env python3
"""
Convierte modelos de bloque de Blockbench (formato "Java Block/Item") en el modelo JSON de Minecraft y su
textura PNG.

Uso:
    python3 tools/bbmodel_to_block_json.py

Para cada entrada de BLOCKS lee src/main/resources/totopos/modelos/<nombre>.bbmodel y escribe
assets/totopos/models/block/<nombre>.json y assets/totopos/textures/block/<nombre>.png (GENERADOS:
tras editar el modelo en Blockbench, volver a ejecutar este script).
"""
import base64
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MODELS = ROOT / "src/main/resources/totopos/modelos"
ASSETS = ROOT / "src/main/resources/assets/totopos"
BLOCKS = ["totopo_mic"]


def r(v):
    v = round(v, 4)
    return int(v) if v == int(v) else v


def convert(name):
    bb = json.loads((MODELS / f"{name}.bbmodel").read_text())
    texture_id = f"totopos:block/{name}"
    tex = bb["textures"][0]
    uw, uh = tex.get("uv_width", bb["resolution"]["width"]), tex.get("uv_height", bb["resolution"]["height"])
    png = base64.b64decode(tex["source"].split(",", 1)[1])
    (ASSETS / "textures/block").mkdir(parents=True, exist_ok=True)
    (ASSETS / f"textures/block/{name}.png").write_bytes(png)

    elements = []
    for e in bb["elements"]:
        if e.get("export", True) is False or e.get("type", "cube") != "cube":
            continue
        out = {"name": e["name"], "from": [r(v) for v in e["from"]], "to": [r(v) for v in e["to"]]}
        rot = e.get("rotation", [0, 0, 0])
        axes = [(a, v) for a, v in zip("xyz", rot) if v]
        if len(axes) > 1:
            raise SystemExit(f"{name}/{e['name']}: Minecraft solo admite rotación en un eje")
        if axes:
            out["rotation"] = {"angle": r(axes[0][1]), "axis": axes[0][0], "origin": [r(v) for v in e["origin"]]}
        faces = {}
        for side, f in e["faces"].items():
            if f.get("texture") is None:
                continue
            u1, v1, u2, v2 = f["uv"]
            face = {"uv": [r(u1 * 16 / uw), r(v1 * 16 / uh), r(u2 * 16 / uw), r(v2 * 16 / uh)], "texture": "#0"}
            if f.get("rotation"):
                face["rotation"] = f["rotation"]
            faces[side] = face
        out["faces"] = faces
        elements.append(out)

    model = {
        "parent": "minecraft:block/block",
        "textures": {"0": texture_id, "particle": texture_id},
        "elements": elements,
    }
    (ASSETS / "models/block").mkdir(parents=True, exist_ok=True)
    (ASSETS / f"models/block/{name}.json").write_text(json.dumps(model, indent=2) + "\n")
    print(f"{name}: {len(elements)} cubos -> models/block/{name}.json, textures/block/{name}.png")


if __name__ == "__main__":
    for block in BLOCKS:
        convert(block)
